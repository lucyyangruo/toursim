# B2B 权限角色数据库执行计划

> 编写日期：2026-05-27  
> 适用范围：B2B 登录鉴权、菜单权限、默认角色、角色权限、用户角色绑定初始化  
> 执行库：`cm_tourism_system`  
> 关联业务库：`cm_tourism_business`

## 1. 背景

B2B 服务登录链路调整为：

1. 用户先通过 `system` 服务登录，获取 token。
2. 前端携带 token 访问 Gateway。
3. Gateway 对 `/b2b/**` 请求进行 token 校验。
4. 请求转发到 `cm-cloud-b2b`。
5. B2B Controller 通过 `@RequiresPermissions` 声明接口权限码。

目前代码侧已补充权限码入口，但数据库中尚未初始化 B2B 菜单、权限码、默认角色、角色权限关系，也未给已有供应商/门店账号补充默认角色绑定。

因此需要在 `cm_tourism_system` 执行权限体系初始化 SQL。

## 2. 当前执行情况

| 项目 | 当前状态 | 说明 |
| --- | --- | --- |
| Gateway `/b2b/**` 路由 | 已补充 | 已在 Gateway 路由配置中增加 `cm-cloud-b2b` 路由 |
| Gateway token 校验 | 已补充 | `GlobalAccessTokenFilter` 已对 `/b2b/**` 做 Redis token 校验 |
| B2B 公开接口放行 | 已标注 | 入驻申请、支付回调已标注 `@IgnoreAuth` |
| B2B Controller 权限码 | 已标注 | Controller 已补 `@RequiresPermissions("b2b:...")` |
| 门店审核创建 system 用户 | 已补充 | 门店审核通过后调用 `sysBaseAPI.addUser` 创建账号 |
| 供应商/门店默认角色传入 | 未完成 | 当前 `selectedroles` 仍为空，需要后续代码补充默认角色 ID |
| B2B 菜单权限初始化 | 未执行 | `sys_permission` 中未发现 `b2b:%` 权限码 |
| B2B 默认角色初始化 | 未执行 | `sys_role` 中未发现 B2B 供应商/门店/管理员默认角色 |
| B2B 角色权限绑定 | 未执行 | `sys_role_permission` 无 B2B 权限绑定 |
| 已有账号角色补绑 | 未执行 | `sys_user_role` 需要按供应商/门店登录账号补绑定 |
| B2B 服务 Shiro/AOP 实际拦截 | 未完成 | 当前仍需重新启用 Shiro/AOP 或补充等价权限拦截 |
| 操作日志落库 | 未完成 | 当前 B2B 操作日志仍为 SLF4J，落库事项已记录到 TODO |

## 3. 涉及数据库表

### 3.1 system 权限体系表

| 表名 | 用途 |
| --- | --- |
| `sys_permission` | 菜单、按钮权限、接口权限码 |
| `sys_role` | 角色定义 |
| `sys_role_permission` | 角色和菜单/权限码绑定 |
| `sys_user_role` | 用户和角色绑定 |

### 3.2 B2B 业务账号来源表

| 表名 | 用途 |
| --- | --- |
| `cm_tourism_business.cm_b2b_supplier` | 供应商入驻主体，`login_account` 对应 `sys_user.username` |
| `cm_tourism_business.cm_b2b_store` | 门店入驻主体，`login_account` 对应 `sys_user.username` |

## 4. 执行前检查 SQL

```sql
USE cm_tourism_system;

-- 检查 B2B 权限码是否已存在
SELECT id, parent_id, name, perms, menu_type
FROM sys_permission
WHERE perms LIKE 'b2b:%'
   OR url LIKE '/b2b/%'
   OR name LIKE '%B2B%'
   OR name LIKE '%集采%';

-- 检查 B2B 默认角色是否已存在
SELECT id, role_name, role_code
FROM sys_role
WHERE role_code IN ('b2b_admin', 'b2b_supplier', 'b2b_store')
   OR role_name LIKE '%B2B%'
   OR role_name LIKE '%供应商%'
   OR role_name LIKE '%门店%'
   OR role_name LIKE '%集采%';

-- 检查 B2B 角色权限绑定是否已存在
SELECT r.role_code, r.role_name, p.name, p.perms
FROM sys_role_permission rp
JOIN sys_role r ON r.id = rp.role_id
JOIN sys_permission p ON p.id = rp.permission_id
WHERE p.perms LIKE 'b2b:%'
ORDER BY r.role_code, p.perms;
```

## 5. 初始化 SQL

### 5.1 初始化 B2B 菜单

```sql
USE cm_tourism_system;

INSERT INTO sys_permission
(id, parent_id, name, perms, perms_type, icon, component, component_name, url, redirect,
 sort_no, menu_type, is_leaf, is_route, keep_alive, description, create_by, create_time,
 del_flag, rule_flag, hidden, hide_tab, status, always_show, of_module, internal_or_external)
SELECT * FROM (
  SELECT 'b2b_root', NULL, 'B2B集采', NULL, '1', 'shopping', 'layouts/RouteView', 'b2b', '/b2b', NULL, 80, 0, 0, 1, 1, 'B2B集采根菜单', 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0 UNION ALL
  SELECT 'b2b_supplier', 'b2b_root', '供应商管理', NULL, '1', NULL, NULL, NULL, '/b2b/supplier', NULL, 1, 1, 0, 1, 1, NULL, 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0 UNION ALL
  SELECT 'b2b_store', 'b2b_root', '门店管理', NULL, '1', NULL, NULL, NULL, '/b2b/store', NULL, 2, 1, 0, 1, 1, NULL, 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0 UNION ALL
  SELECT 'b2b_catalog', 'b2b_root', '平台目录', NULL, '1', NULL, NULL, NULL, '/b2b/catalog', NULL, 3, 1, 0, 1, 1, NULL, 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0 UNION ALL
  SELECT 'b2b_order', 'b2b_root', '订单集采', NULL, '1', NULL, NULL, NULL, '/b2b/order', NULL, 4, 1, 0, 1, 1, NULL, 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0 UNION ALL
  SELECT 'b2b_stock', 'b2b_root', '库存管理', NULL, '1', NULL, NULL, NULL, '/b2b/stock', NULL, 5, 1, 0, 1, 1, NULL, 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0 UNION ALL
  SELECT 'b2b_payment', 'b2b_root', '支付管理', NULL, '1', NULL, NULL, NULL, '/b2b/payment', NULL, 6, 1, 0, 1, 1, NULL, 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0 UNION ALL
  SELECT 'b2b_settlement', 'b2b_root', '结算管理', NULL, '1', NULL, NULL, NULL, '/b2b/settlement', NULL, 7, 1, 0, 1, 1, NULL, 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0
) t
WHERE NOT EXISTS (SELECT 1 FROM sys_permission p WHERE p.id = t.id);
```

### 5.2 初始化 B2B 按钮/接口权限码

```sql
CREATE TEMPORARY TABLE tmp_b2b_perm (
  parent_id VARCHAR(64),
  name VARCHAR(100),
  perms VARCHAR(100),
  sort_no DECIMAL(10,2)
);

INSERT INTO tmp_b2b_perm(parent_id, name, perms, sort_no) VALUES
('b2b_supplier','供应商列表','b2b:supplier:list',1),
('b2b_supplier','供应商详情','b2b:supplier:detail',2),
('b2b_supplier','供应商审核','b2b:supplier:review',3),
('b2b_supplier','供应商更新','b2b:supplier:update',4),
('b2b_supplier','供应商状态','b2b:supplier:status',5),
('b2b_supplier','商品新增','b2b:supplierProduct:add',6),
('b2b_supplier','商品编辑','b2b:supplierProduct:edit',7),
('b2b_supplier','商品列表','b2b:supplierProduct:list',8),
('b2b_supplier','商品删除','b2b:supplierProduct:delete',9),
('b2b_supplier','仓库新增','b2b:supplierWarehouse:add',10),
('b2b_supplier','仓库编辑','b2b:supplierWarehouse:edit',11),
('b2b_supplier','仓库列表','b2b:supplierWarehouse:list',12),
('b2b_supplier','仓库删除','b2b:supplierWarehouse:delete',13),
('b2b_supplier','报价提交','b2b:supplierQuote:submit',14),
('b2b_supplier','报价列表','b2b:supplierQuote:list',15),
('b2b_supplier','报价审核','b2b:supplierQuote:review',16),
('b2b_supplier','报价撤回','b2b:supplierQuote:withdraw',17),

('b2b_store','门店列表','b2b:store:list',1),
('b2b_store','门店审核','b2b:store:review',2),
('b2b_store','门店状态','b2b:store:status',3),
('b2b_store','门店库存','b2b:store:stock:list',4),
('b2b_store','门店商品','b2b:store:product:list',5),

('b2b_order','门店下单','b2b:storeOrder:create',1),
('b2b_order','门店订单列表','b2b:storeOrder:list',2),
('b2b_order','门店订单详情','b2b:storeOrder:detail',3),
('b2b_order','门店取消订单','b2b:storeOrder:cancel',4),
('b2b_order','门店确认收货','b2b:storeOrder:confirmReceive',5),
('b2b_order','平台订单列表','b2b:storeOrder:adminList',6),

('b2b_catalog','目录新增','b2b:catalog:add',1),
('b2b_catalog','目录编辑','b2b:catalog:edit',2),
('b2b_catalog','目录上下架','b2b:catalog:shelf',3),
('b2b_catalog','目录列表','b2b:catalog:list',4),
('b2b_catalog','目录详情','b2b:catalog:detail',5),
('b2b_catalog','平台目录管理','b2b:catalog:adminList',6),

('b2b_stock','补货','b2b:stock:replenish',1),
('b2b_stock','供应商库存','b2b:stock:supplierList',2),
('b2b_stock','库存预警','b2b:stock:alertQty',3),
('b2b_stock','库存日志','b2b:stock:log',4),

('b2b_order','待集采订单','b2b:collective:pendingOrders',20),
('b2b_order','触发集采','b2b:collective:trigger',21),
('b2b_order','集采列表','b2b:collective:list',22),
('b2b_order','集采详情','b2b:collective:detail',23),
('b2b_order','供应商确认','b2b:collective:supplierConfirm',24),
('b2b_order','集采发货','b2b:collective:ship',25),
('b2b_order','集采配置','b2b:collective:config',26),

('b2b_order','配送列表','b2b:delivery:list',30),
('b2b_order','配送详情','b2b:delivery:detail',31),
('b2b_order','配送异常','b2b:delivery:exception',32),

('b2b_payment','创建支付','b2b:payment:create',1),
('b2b_payment','人工确认支付','b2b:payment:manualConfirm',2),
('b2b_payment','支付查询','b2b:payment:query',3),
('b2b_payment','待支付列表','b2b:payment:pendingList',4),

('b2b_settlement','门店结算列表','b2b:settlement:storeList',1),
('b2b_settlement','供应商结算列表','b2b:settlement:supplierList',2),
('b2b_settlement','供应商打款','b2b:settlement:supplierPay',3),
('b2b_settlement','分润列表','b2b:settlement:profitList',4),
('b2b_settlement','分润汇总','b2b:settlement:profitSummary',5);

INSERT INTO sys_permission
(id, parent_id, name, perms, perms_type, sort_no, menu_type, is_leaf, is_route, keep_alive,
 description, create_by, create_time, del_flag, rule_flag, hidden, hide_tab, status,
 always_show, internal_or_external)
SELECT
  MD5(CONCAT('b2b-perm:', t.perms)),
  t.parent_id,
  t.name,
  t.perms,
  '1',
  t.sort_no,
  2,
  1,
  0,
  0,
  t.name,
  'admin',
  NOW(),
  0,
  0,
  1,
  0,
  '1',
  0,
  0
FROM tmp_b2b_perm t
WHERE NOT EXISTS (
  SELECT 1 FROM sys_permission p WHERE p.perms = t.perms
);
```

### 5.3 初始化默认角色

```sql
INSERT INTO sys_role(id, role_name, role_code, description, create_by, create_time)
SELECT 'b2b_role_admin', 'B2B平台管理员', 'b2b_admin', 'B2B全部权限', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_code = 'b2b_admin');

INSERT INTO sys_role(id, role_name, role_code, description, create_by, create_time)
SELECT 'b2b_role_supplier', 'B2B供应商', 'b2b_supplier', '供应商默认角色', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_code = 'b2b_supplier');

INSERT INTO sys_role(id, role_name, role_code, description, create_by, create_time)
SELECT 'b2b_role_store', 'B2B门店', 'b2b_store', '门店默认角色', 'admin', NOW()
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_code = 'b2b_store');
```

### 5.4 初始化角色权限关系

```sql
-- 平台管理员：全部 B2B 权限
INSERT INTO sys_role_permission(id, role_id, permission_id, operate_date)
SELECT MD5(CONCAT('b2b-admin:', p.id)), r.id, p.id, NOW()
FROM sys_role r
JOIN sys_permission p ON p.perms LIKE 'b2b:%'
WHERE r.role_code = 'b2b_admin'
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_permission rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

-- 供应商默认角色
INSERT INTO sys_role_permission(id, role_id, permission_id, operate_date)
SELECT MD5(CONCAT('b2b-supplier:', p.id)), r.id, p.id, NOW()
FROM sys_role r
JOIN sys_permission p ON p.perms IN (
  'b2b:supplier:detail',
  'b2b:supplier:update',
  'b2b:supplierProduct:add',
  'b2b:supplierProduct:edit',
  'b2b:supplierProduct:list',
  'b2b:supplierProduct:delete',
  'b2b:supplierWarehouse:add',
  'b2b:supplierWarehouse:edit',
  'b2b:supplierWarehouse:list',
  'b2b:supplierWarehouse:delete',
  'b2b:supplierQuote:submit',
  'b2b:supplierQuote:list',
  'b2b:supplierQuote:withdraw',
  'b2b:stock:supplierList',
  'b2b:stock:log',
  'b2b:collective:list',
  'b2b:collective:detail',
  'b2b:collective:supplierConfirm',
  'b2b:collective:ship',
  'b2b:delivery:list',
  'b2b:delivery:detail',
  'b2b:delivery:exception',
  'b2b:settlement:supplierList'
)
WHERE r.role_code = 'b2b_supplier'
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_permission rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

-- 门店默认角色
INSERT INTO sys_role_permission(id, role_id, permission_id, operate_date)
SELECT MD5(CONCAT('b2b-store:', p.id)), r.id, p.id, NOW()
FROM sys_role r
JOIN sys_permission p ON p.perms IN (
  'b2b:catalog:list',
  'b2b:catalog:detail',
  'b2b:store:stock:list',
  'b2b:store:product:list',
  'b2b:storeOrder:create',
  'b2b:storeOrder:list',
  'b2b:storeOrder:detail',
  'b2b:storeOrder:cancel',
  'b2b:storeOrder:confirmReceive',
  'b2b:payment:create',
  'b2b:payment:query',
  'b2b:settlement:storeList'
)
WHERE r.role_code = 'b2b_store'
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_permission rp
    WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );
```

### 5.5 给已有供应商/门店账号补角色绑定

```sql
-- 给已有供应商账号绑定 B2B供应商角色
INSERT INTO cm_tourism_system.sys_user_role(id, user_id, role_id)
SELECT MD5(CONCAT('b2b-user-role:', u.id, ':', r.id)), u.id, r.id
FROM cm_tourism_system.sys_user u
JOIN cm_tourism_business.cm_b2b_supplier s ON s.login_account = u.username
JOIN cm_tourism_system.sys_role r ON r.role_code = 'b2b_supplier'
WHERE NOT EXISTS (
  SELECT 1 FROM cm_tourism_system.sys_user_role ur
  WHERE ur.user_id = u.id AND ur.role_id = r.id
);

-- 给已有门店账号绑定 B2B门店角色
INSERT INTO cm_tourism_system.sys_user_role(id, user_id, role_id)
SELECT MD5(CONCAT('b2b-user-role:', u.id, ':', r.id)), u.id, r.id
FROM cm_tourism_system.sys_user u
JOIN cm_tourism_business.cm_b2b_store s ON s.login_account = u.username
JOIN cm_tourism_system.sys_role r ON r.role_code = 'b2b_store'
WHERE NOT EXISTS (
  SELECT 1 FROM cm_tourism_system.sys_user_role ur
  WHERE ur.user_id = u.id AND ur.role_id = r.id
);
```

## 6. 执行后验证 SQL

```sql
USE cm_tourism_system;

-- B2B 权限码数量
SELECT COUNT(*) AS b2b_permission_count
FROM sys_permission
WHERE perms LIKE 'b2b:%';

-- B2B 默认角色
SELECT id, role_name, role_code
FROM sys_role
WHERE role_code IN ('b2b_admin', 'b2b_supplier', 'b2b_store');

-- 各角色绑定权限数量
SELECT r.role_code, r.role_name, COUNT(*) AS permission_count
FROM sys_role r
LEFT JOIN sys_role_permission rp ON rp.role_id = r.id
LEFT JOIN sys_permission p ON p.id = rp.permission_id AND p.perms LIKE 'b2b:%'
WHERE r.role_code IN ('b2b_admin', 'b2b_supplier', 'b2b_store')
GROUP BY r.id, r.role_code, r.role_name;

-- 已有供应商账号角色绑定数量
SELECT COUNT(*) AS supplier_user_role_count
FROM cm_tourism_system.sys_user u
JOIN cm_tourism_business.cm_b2b_supplier s ON s.login_account = u.username
JOIN cm_tourism_system.sys_user_role ur ON ur.user_id = u.id
JOIN cm_tourism_system.sys_role r ON r.id = ur.role_id
WHERE r.role_code = 'b2b_supplier';

-- 已有门店账号角色绑定数量
SELECT COUNT(*) AS store_user_role_count
FROM cm_tourism_system.sys_user u
JOIN cm_tourism_business.cm_b2b_store s ON s.login_account = u.username
JOIN cm_tourism_system.sys_user_role ur ON ur.user_id = u.id
JOIN cm_tourism_system.sys_role r ON r.id = ur.role_id
WHERE r.role_code = 'b2b_store';
```

## 7. 回滚 SQL

仅在本次初始化数据确认需要撤销时执行。执行前建议先备份相关表。

```sql
USE cm_tourism_system;

-- 删除已有账号的 B2B 默认角色绑定
DELETE ur
FROM sys_user_role ur
JOIN sys_role r ON r.id = ur.role_id
WHERE r.role_code IN ('b2b_supplier', 'b2b_store', 'b2b_admin');

-- 删除 B2B 角色权限绑定
DELETE rp
FROM sys_role_permission rp
JOIN sys_role r ON r.id = rp.role_id
WHERE r.role_code IN ('b2b_supplier', 'b2b_store', 'b2b_admin');

-- 删除 B2B 默认角色
DELETE FROM sys_role
WHERE role_code IN ('b2b_supplier', 'b2b_store', 'b2b_admin');

-- 删除 B2B 菜单和权限码
DELETE FROM sys_permission
WHERE id IN (
  'b2b_root',
  'b2b_supplier',
  'b2b_store',
  'b2b_catalog',
  'b2b_order',
  'b2b_stock',
  'b2b_payment',
  'b2b_settlement'
)
OR perms LIKE 'b2b:%';
```

## 8. 后续代码配合事项

### 8.1 供应商/门店审核创建账号时绑定默认角色

`sysBaseAPI.addUser` 的 `selectedroles` 参数需要传 `sys_role.id`，不是 `role_code`。

后续代码应调整为：

| 场景 | 角色 ID |
| --- | --- |
| 供应商审核通过创建账号 | `b2b_role_supplier` |
| 门店审核通过创建账号 | `b2b_role_store` |

当前 B2B 服务中这两个位置仍为：

```java
userJson.put("selectedroles", "");
```

需要改为对应默认角色 ID，保证新创建账号自动具备 B2B 登录后的基础权限。

### 8.2 B2B 服务权限拦截

Controller 已有 `@RequiresPermissions`，但服务侧仍需要重新启用 Shiro/AOP 或补充等价权限拦截，否则注解不会真正生效。

建议顺序：

1. 先完成 system 库菜单、权限、角色初始化。
2. 再补供应商/门店账号创建时的默认角色绑定。
3. 再重新启用 B2B 服务 Shiro/AOP 权限拦截。
4. 最后进行登录、Gateway 转发、B2B 接口权限验证联调。

## 9. 执行记录

| 时间 | 操作 | 结果 | 备注 |
| --- | --- | --- | --- |
| 2026-05-27 | 查询 system 库 B2B 权限码 | 未发现 `b2b:%` 权限码 | 需要执行初始化 |
| 2026-05-27 | 查询 system 库 B2B 默认角色 | 未发现 `b2b_admin`、`b2b_supplier`、`b2b_store` | 需要执行初始化 |
| 2026-05-27 | 查询 system 库 B2B 角色权限绑定 | 未发现 B2B 角色权限关系 | 需要执行初始化 |
| 2026-05-27 | 编写数据库执行计划文档 | 已完成 | 本文档 |

