USE cm_tourism_system;

START TRANSACTION;

-- 1. B2B menu nodes.
INSERT INTO sys_permission
(id, parent_id, name, perms, perms_type, icon, component, component_name, url, redirect,
 sort_no, menu_type, is_leaf, is_route, keep_alive, description, create_by, create_time,
 del_flag, rule_flag, hidden, hide_tab, status, always_show, of_module, internal_or_external)
SELECT * FROM (
  SELECT 'b2b_root' AS id, NULL AS parent_id, 'B2B集采' AS name, NULL AS perms, '1' AS perms_type, 'shopping' AS icon, 'layouts/RouteView' AS component, 'b2b' AS component_name, '/b2b' AS url, NULL AS redirect, 80 AS sort_no, 0 AS menu_type, 0 AS is_leaf, 1 AS is_route, 1 AS keep_alive, 'B2B集采根菜单' AS description, 'admin' AS create_by, NOW() AS create_time, 0 AS del_flag, 0 AS rule_flag, 0 AS hidden, 0 AS hide_tab, '1' AS status, 0 AS always_show, NULL AS of_module, 0 AS internal_or_external UNION ALL
  SELECT 'b2b_supplier', 'b2b_root', '供应商管理', NULL, '1', NULL, NULL, NULL, '/b2b/supplier', NULL, 1, 1, 0, 1, 1, NULL, 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0 UNION ALL
  SELECT 'b2b_store', 'b2b_root', '门店管理', NULL, '1', NULL, NULL, NULL, '/b2b/store', NULL, 2, 1, 0, 1, 1, NULL, 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0 UNION ALL
  SELECT 'b2b_catalog', 'b2b_root', '平台目录', NULL, '1', NULL, NULL, NULL, '/b2b/catalog', NULL, 3, 1, 0, 1, 1, NULL, 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0 UNION ALL
  SELECT 'b2b_order', 'b2b_root', '订单集采', NULL, '1', NULL, NULL, NULL, '/b2b/order', NULL, 4, 1, 0, 1, 1, NULL, 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0 UNION ALL
  SELECT 'b2b_stock', 'b2b_root', '库存管理', NULL, '1', NULL, NULL, NULL, '/b2b/stock', NULL, 5, 1, 0, 1, 1, NULL, 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0 UNION ALL
  SELECT 'b2b_payment', 'b2b_root', '支付管理', NULL, '1', NULL, NULL, NULL, '/b2b/payment', NULL, 6, 1, 0, 1, 1, NULL, 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0 UNION ALL
  SELECT 'b2b_settlement', 'b2b_root', '结算管理', NULL, '1', NULL, NULL, NULL, '/b2b/settlement', NULL, 7, 1, 0, 1, 1, NULL, 'admin', NOW(), 0, 0, 0, 0, '1', 0, NULL, 0
) t
WHERE NOT EXISTS (SELECT 1 FROM sys_permission p WHERE p.id = t.id);

-- 2. B2B button/API permission codes.
CREATE TEMPORARY TABLE tmp_b2b_perm (
  parent_id VARCHAR(32),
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
('b2b_store','门店详情','b2b:store:detail',6),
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
WHERE NOT EXISTS (SELECT 1 FROM sys_permission p WHERE p.perms = t.perms);

-- 3. B2B default roles.
INSERT INTO sys_role(id, role_name, role_code, description, create_by, create_time, tenant_id)
SELECT 'b2b_role_admin', 'B2B平台管理员', 'b2b_admin', 'B2B全部权限', 'admin', NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_code = 'b2b_admin');

INSERT INTO sys_role(id, role_name, role_code, description, create_by, create_time, tenant_id)
SELECT 'b2b_role_supplier', 'B2B供应商', 'b2b_supplier', '供应商默认角色', 'admin', NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_code = 'b2b_supplier');

INSERT INTO sys_role(id, role_name, role_code, description, create_by, create_time, tenant_id)
SELECT 'b2b_role_store', 'B2B门店', 'b2b_store', '门店默认角色', 'admin', NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE role_code = 'b2b_store');

-- 4. Bind roles to menus and API permission codes.
CREATE TEMPORARY TABLE tmp_b2b_role_perm (
  role_code VARCHAR(100),
  permission_id VARCHAR(32)
);

INSERT INTO tmp_b2b_role_perm(role_code, permission_id)
SELECT 'b2b_admin', p.id
FROM sys_permission p
WHERE p.id IN ('b2b_root','b2b_supplier','b2b_store','b2b_catalog','b2b_order','b2b_stock','b2b_payment','b2b_settlement')
   OR p.perms LIKE 'b2b:%';

INSERT INTO tmp_b2b_role_perm(role_code, permission_id)
SELECT 'b2b_supplier', p.id
FROM sys_permission p
WHERE p.id IN ('b2b_root','b2b_supplier','b2b_order','b2b_stock','b2b_settlement')
   OR p.perms IN (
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
  );

INSERT INTO tmp_b2b_role_perm(role_code, permission_id)
SELECT 'b2b_store', p.id
FROM sys_permission p
WHERE p.id IN ('b2b_root','b2b_store','b2b_catalog','b2b_order','b2b_payment','b2b_settlement')
   OR p.perms IN (
    'b2b:catalog:list',
    'b2b:catalog:detail',
    'b2b:store:stock:list',
    'b2b:store:product:list',
    'b2b:store:detail',
    'b2b:storeOrder:create',
    'b2b:storeOrder:list',
    'b2b:storeOrder:detail',
    'b2b:storeOrder:cancel',
    'b2b:storeOrder:confirmReceive',
    'b2b:payment:create',
    'b2b:payment:query',
    'b2b:settlement:storeList'
  );

INSERT INTO sys_role_permission(id, role_id, permission_id, operate_date)
SELECT
  MD5(CONCAT('b2b-role-perm:', r.id, ':', trp.permission_id)),
  r.id,
  trp.permission_id,
  NOW()
FROM tmp_b2b_role_perm trp
JOIN sys_role r ON r.role_code = trp.role_code
WHERE NOT EXISTS (
  SELECT 1
  FROM sys_role_permission rp
  WHERE rp.role_id = r.id
    AND rp.permission_id = trp.permission_id
);

-- 5. Create missing system users for approved B2B accounts that already have login_account.
-- Initial password for these historical accounts is Cm@123456, encoded with Jeecg PasswordUtil.
CREATE TEMPORARY TABLE tmp_b2b_user_password (
  username VARCHAR(100),
  salt VARCHAR(45),
  password_hash VARCHAR(255)
);

INSERT INTO tmp_b2b_user_password(username, salt, password_hash) VALUES
('supplier_202605260003', 'B2b2026!', '8cef184178395e3a24a9de9fbd867f0db0ad815f87bf5e63'),
('supplier_202605240003', 'B2b2026!', '8cef184178395e3a24a9de9fbd867f0d6d9eb9cf3955fa4b'),
('supplier_202605250001', 'B2b2026!', '8cef184178395e3a24a9de9fbd867f0dd3c6006e22291ae4'),
('supplier_202605240002', 'B2b2026!', '8cef184178395e3a24a9de9fbd867f0da1d5172d8435c0c5'),
('supplier_202605240001', 'B2b2026!', '8cef184178395e3a24a9de9fbd867f0d33baf8a6bfb255b0'),
('store_202605260001', 'B2b2026!', '7459d4b798559d73164c9b7b60d0d8a8b369e9f87851bb44');

CREATE TEMPORARY TABLE tmp_b2b_user_seed (
  username VARCHAR(100),
  realname VARCHAR(100),
  role_code VARCHAR(100)
);

INSERT INTO tmp_b2b_user_seed(username, realname, role_code)
SELECT s.login_account, COALESCE(NULLIF(s.supplier_name, ''), s.login_account), 'b2b_supplier'
FROM cm_tourism_business.cm_b2b_supplier s
WHERE s.status = 1
  AND s.login_account IS NOT NULL
  AND s.login_account <> '';

INSERT INTO tmp_b2b_user_seed(username, realname, role_code)
SELECT st.login_account, COALESCE(NULLIF(st.store_name, ''), st.login_account), 'b2b_store'
FROM cm_tourism_business.cm_b2b_store st
WHERE st.status = 1
  AND st.login_account IS NOT NULL
  AND st.login_account <> '';

INSERT INTO sys_user
(id, username, realname, password, salt, status, del_flag, activiti_sync, user_identity, create_by, create_time)
SELECT
  MD5(CONCAT('b2b-user:', us.username)),
  us.username,
  us.realname,
  up.password_hash,
  up.salt,
  1,
  0,
  1,
  2,
  'admin',
  NOW()
FROM tmp_b2b_user_seed us
JOIN tmp_b2b_user_password up ON up.username = us.username
WHERE NOT EXISTS (SELECT 1 FROM sys_user u WHERE u.username = us.username);

-- 6. Bind B2B system users to their default roles.
INSERT INTO sys_user_role(id, user_id, role_id, tenant_id)
SELECT
  MD5(CONCAT('b2b-user-role:', u.id, ':', r.id)),
  u.id,
  r.id,
  0
FROM tmp_b2b_user_seed us
JOIN sys_user u ON u.username = us.username
JOIN sys_role r ON r.role_code = us.role_code
WHERE NOT EXISTS (
  SELECT 1
  FROM sys_user_role ur
  WHERE ur.user_id = u.id
    AND ur.role_id = r.id
);

COMMIT;

-- Verification.
SELECT COUNT(*) AS b2b_permission_count
FROM sys_permission
WHERE id IN ('b2b_root','b2b_supplier','b2b_store','b2b_catalog','b2b_order','b2b_stock','b2b_payment','b2b_settlement')
   OR perms LIKE 'b2b:%';

SELECT id, role_name, role_code
FROM sys_role
WHERE role_code IN ('b2b_admin', 'b2b_supplier', 'b2b_store');

SELECT r.role_code, r.role_name, COUNT(*) AS permission_count
FROM sys_role r
LEFT JOIN sys_role_permission rp ON rp.role_id = r.id
LEFT JOIN sys_permission p ON p.id = rp.permission_id
WHERE r.role_code IN ('b2b_admin', 'b2b_supplier', 'b2b_store')
  AND (p.id IN ('b2b_root','b2b_supplier','b2b_store','b2b_catalog','b2b_order','b2b_stock','b2b_payment','b2b_settlement') OR p.perms LIKE 'b2b:%')
GROUP BY r.id, r.role_code, r.role_name;

SELECT u.username, u.realname, r.role_code
FROM tmp_b2b_user_seed us
JOIN sys_user u ON u.username = us.username
LEFT JOIN sys_user_role ur ON ur.user_id = u.id
LEFT JOIN sys_role r ON r.id = ur.role_id AND r.role_code = us.role_code
ORDER BY u.username;
