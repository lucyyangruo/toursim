# B2B 商家入驻与权限体系改造计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将 B2B 入驻从“审核通过后生成新账号”调整为“登录用户提交入驻申请，审核通过后激活主体并给当前用户增加 B2B 角色”，并补齐 B2B 商家资质字段。

**Architecture:** 用户注册、登录继续归属 `cm-cloud-system`。B2B 供应商/门店入驻归属 `cm-cloud-b2b`，资质资料落在 `cm_b2b_supplier` / `cm_b2b_store` 或 B2B 附属资质表；主体审核状态、业务启停状态、账号绑定状态分开维护。登录用户申请时写 B2B 主体表并同步写 `cm_b2b_merchant_user` 绑定关系，审核通过后调用 System 权限能力给当前 `sys_user` 绑定 `b2b_supplier` 或 `b2b_store` 角色。当前阶段不新建通用主体资质表；未来可抽象共享主体档案供 B2B/B2C 复用。

**Tech Stack:** Spring Boot, JeecgBoot, MyBatis-Plus, Shiro 权限注解, MySQL, Nacos 配置。

---

## 一、现状确认

### 1. 原 Shop 入驻逻辑

`cm-cloud-shop` 的商户入驻是 B2C/线上商城商户入驻：

- 前台入口：`cm-cloud-shop/src/main/java/org/jeecg/shop/api/ShopSupplierApi.java`
  - `POST /shopSupplierApi/addShopSupplier`
  - 调用 `ICmShopSupplierService.addShopSupplierApp(CmShopSupplierParam)`
- 写入逻辑：`cm-cloud-shop/src/main/java/org/jeecg/shop/service/impl/CmShopSupplierServiceImpl.java`
  - 读取当前登录用户 `SecurityUtils.getSubject().getPrincipal()`
  - `cm_shop_supplier.id = sys_user.id`
  - `cm_shop_supplier.username = sys_user.username`
  - `cm_shop_supplier.status = "1"`，表示待审核
- 审核入口：`cm-cloud-shop/src/main/java/org/jeecg/shop/controller/CmShopSupplierController.java`
  - `POST /shop/cmShopSupplier/supplierSh`
  - 审核通过时 `status = "0"`
  - 调用 `sysBaseAPI.updateUserRoleToSupplier(supplier.getId(), supplier.getSupplierType())`
- 角色映射：`cm-module-system/cm-system-biz/src/main/java/org/jeecg/modules/system/service/impl/SysBaseApiImpl.java`
  - 按 `supplierType` 绑定商城商户、餐饮商户、生活服务商户、旅游商户等 B2C 角色

### 2. 当前 B2B 入驻逻辑

`cm-cloud-b2b` 已有独立入驻表和接口，但账号逻辑需要调整：

- 供应商：
  - `POST /b2b/supplier/apply`
  - `PUT /b2b/supplier/review`
  - 表：`cm_b2b_supplier`
  - 当前审核通过后生成 `supplier_yyyyMMddNNNN` 账号，并调用 `sysBaseAPI.addUser`
- 门店：
  - `POST /b2b/store/apply`
  - `PUT /b2b/store/review`
  - 表：`cm_b2b_store`
  - 当前审核通过后生成 `store_yyyyMMddNNNN` 账号，并调用 `sysBaseAPI.addUser`

### 3. 店铺类别取值确认

代码与远程库存在两套口径，需要实施时统一：

1. B2B 供应商店铺类别（已确认产品口径）
   - `cm_b2b_supplier.store_type`
   - `SupplierApplyVO.storeType`
   - 取值固定为：
     - `1=普通`
     - `2=自营`
     - `3=文旅优选`
   - 该口径是 B2B 供应商侧自身业务分类，不直接等同于 `cm-cloud-shop` 的店铺类别。

2. B2B 门店店铺类别（本期暂与供应商一致）
   - `cm_b2b_store.store_type`
   - `StoreApplyVO.storeType`
   - 取值暂按供应商一致：
     - `1=普通`
     - `2=自营`
     - `3=文旅优选`
   - 该口径是 B2B 本期入驻分类，不直接等同于 `cm-cloud-shop` 的店铺类别；如后续门店需要独立分类，再单独设计和迁移。

3. Shop/System 字典
   - 远程库 `cm_tourism_system.sys_dict` 中字典 `store_type`
   - 有效项：
     - `1=普通`
     - `2=自营`
   - 禁用项：
     - `3=平台`

4. 代码注解不一致点
   - `CmShopSupplier.storeType` 注解写的是 `@Dict(dicCode = "shop_type")`
   - 远程库未查到 `shop_type` 字典项，实际可用的是 `store_type`
   - `CmSupplierVo.storeType` 使用的是 `@Dict(dicCode = "store_type")`

**结论：**

- 供应商 `storeType` 本期按 `1=普通`、`2=自营`、`3=文旅优选` 实施，可新增独立字典如 `b2b_supplier_store_type`。
- 门店 `storeType` 本期暂与供应商一致：`1=普通`、`2=自营`、`3=文旅优选`。
- 后续如产品确认门店要采用独立枚举，再统一修改 `cm_b2b_store.store_type` 注释、接口文档、前端选项和存量数据映射。


---

## 二、本期不做与未来优化

### 本期不新建通用主体资质表

当前阶段，用户申请 B2B 服务时，资质信息仍落在 B2B 业务表或 B2B 附属资质表中，不抽象全局主体表。

### 未来优化：共享主体资质档案

后续建议新增共享主体资质表，放在 System 或独立主体/认证服务中。原因是企业名称、营业执照、法人/联系人、身份证件、银行账户、地图地址等资料不是 B2B 专属，也不是 B2C 专属。

未来结构可演进为：

```text
sys_user
  └─ cm_subject_profile / cm_certification_profile
       ├─ 认证类型
       ├─ 名称、logo、联系人、电话、地址
       ├─ 营业执照、许可证、身份证、门牌照
       ├─ 银行账号、开户行、开户行号
       └─ 地图地址、坐标、店铺照片

cm_b2b_supplier / cm_b2b_store
  └─ user_id + subject_id + B2B 审核状态 + B2B 专属字段

cm_shop_supplier
  └─ user_id + subject_id + B2C 审核状态 + B2C 专属字段
```

本期仅在文档中记录该方向，避免当前实施扩大范围。

---

## 三、B2B 入驻表单字段

本期 B2B 入驻需要支持以下资质字段：

| 字段 | 建议字段名 | 类型建议 | 说明 |
|------|------------|----------|------|
| 认证类型 | `authType` | String | `PERSONAL=个人`，`MERCHANT=商户`，`SUPPLIER=供应商` |
| 名称 | `name` / `supplierName` / `storeName` | String | 供应商为企业/供应商名称，门店为门店名称 |
| logo（照片） | `logoId` / `logoUrl` | String | 文件 ID 或 URL，需与项目文件上传返回格式一致 |
| 营业执照（照片） | `businessLicense` | String | 当前 B2B 已有 |
| 主营类别 | `mainCategory` / `categoryIds` | String | 生鲜类、粮油类、快消类、其他；可用逗号支持多选 |
| 店铺类别 | `storeType` | Integer/String | 供应商/门店暂统一：`1=普通`、`2=自营`、`3=文旅优选`；不默认复用 `cm-cloud-shop` |
| 联系人 | `contactPerson` | String | 当前 B2B 已有 |
| 联系电话 | `contactPhone` | String | 当前 B2B 已有 |
| 联系地址 | `address` | String | 当前 B2B 已有 |
| 银行账号 | `bankAccount` | String | 结算打款使用 |
| 开户行 | `bankName` | String | 结算打款使用 |
| 开户行号 | `bankNo` | String | 结算打款使用 |
| 简介 | `description` | String | 入驻主体介绍 |
| 店铺照片 | `storePhotos` | String/Text | 多张照片，建议 JSON 数组字符串或逗号分隔文件 ID |
| 地图地址 | `mapAddress` | String | 地图选点展示地址 |
| 坐标 | `coordinate` | String | 建议同步保存经纬度，例如 `lng,lat` |

---

## 四、推荐落库方案

### 状态拆分原则

本期状态设计遵循：**审核管主体，绑定管账号，启停管业务可用性。**

- 主体审核状态放在 `cm_b2b_supplier` / `cm_b2b_store`：
  - `review_status`: `0=待审核`，`1=审核通过`，`2=审核拒绝`
  - `operation_status`: `0=待启用/不可用`，`1=启用`，`2=停用`
- 账号绑定状态放在 `cm_b2b_merchant_user`：
  - `bind_status`: `0=待审核绑定`，`1=已绑定`，`2=已解绑`
  - `member_role`: `OWNER=负责人`，`ADMIN=管理员`，`STAFF=员工`

登录用户申请入驻时：

```text
cm_b2b_supplier / cm_b2b_store:
  review_status = 0
  operation_status = 0

cm_b2b_merchant_user:
  user_id = 当前登录用户ID
  phone = 当前用户手机号或表单联系电话
  member_role = OWNER
  bind_status = 0
```

审核通过时：

```text
cm_b2b_supplier / cm_b2b_store:
  review_status = 1
  operation_status = 1

cm_b2b_merchant_user:
  bind_status = 1
  bind_time = 当前时间

sys_user_role:
  增加 b2b_supplier 或 b2b_store 角色
```

审核拒绝时：

```text
cm_b2b_supplier / cm_b2b_store:
  review_status = 2
  operation_status = 0

cm_b2b_merchant_user:
  bind_status = 2
```

### 方案 A：扩展 B2B 主表 + 新增账号绑定表（本期推荐）

适合当前字段量可控、实施速度优先的情况。

需要扩展：

- `cm_b2b_supplier`
- `cm_b2b_store`
- 新增 `cm_b2b_merchant_user`

新增公共字段：

```sql
ALTER TABLE cm_b2b_supplier
  ADD COLUMN auth_type VARCHAR(20) NULL COMMENT '认证类型 PERSONAL/MERCHANT/SUPPLIER',
  ADD COLUMN logo_id VARCHAR(255) NULL COMMENT 'logo文件ID或URL',
  ADD COLUMN store_type VARCHAR(20) NULL COMMENT '供应商店铺类别 1=普通 2=自营 3=文旅优选',
  ADD COLUMN main_category VARCHAR(100) NULL COMMENT '主营类别',
  ADD COLUMN bank_account VARCHAR(100) NULL COMMENT '银行账号',
  ADD COLUMN bank_name VARCHAR(100) NULL COMMENT '开户行',
  ADD COLUMN bank_no VARCHAR(100) NULL COMMENT '开户行号',
  ADD COLUMN description VARCHAR(1000) NULL COMMENT '简介',
  ADD COLUMN store_photos TEXT NULL COMMENT '店铺照片，多张',
  ADD COLUMN map_address VARCHAR(255) NULL COMMENT '地图地址',
  ADD COLUMN coordinate VARCHAR(100) NULL COMMENT '地图坐标',
  ADD COLUMN review_status TINYINT NULL DEFAULT 0 COMMENT '审核状态 0=待审核 1=审核通过 2=审核拒绝',
  ADD COLUMN operation_status TINYINT NULL DEFAULT 0 COMMENT '业务状态 0=待启用 1=启用 2=停用';

ALTER TABLE cm_b2b_store
  ADD COLUMN auth_type VARCHAR(20) NULL COMMENT '认证类型 PERSONAL/MERCHANT/SUPPLIER',
  ADD COLUMN logo_id VARCHAR(255) NULL COMMENT 'logo文件ID或URL',
  ADD COLUMN main_category VARCHAR(100) NULL COMMENT '主营类别',
  ADD COLUMN bank_account VARCHAR(100) NULL COMMENT '银行账号',
  ADD COLUMN bank_name VARCHAR(100) NULL COMMENT '开户行',
  ADD COLUMN bank_no VARCHAR(100) NULL COMMENT '开户行号',
  ADD COLUMN description VARCHAR(1000) NULL COMMENT '简介',
  ADD COLUMN store_photos TEXT NULL COMMENT '店铺照片，多张',
  ADD COLUMN map_address VARCHAR(255) NULL COMMENT '地图地址',
  ADD COLUMN coordinate VARCHAR(100) NULL COMMENT '地图坐标',
  ADD COLUMN review_status TINYINT NULL DEFAULT 0 COMMENT '审核状态 0=待审核 1=审核通过 2=审核拒绝',
  ADD COLUMN operation_status TINYINT NULL DEFAULT 0 COMMENT '业务状态 0=待启用 1=启用 2=停用';

CREATE TABLE IF NOT EXISTS cm_b2b_merchant_user (
  id VARCHAR(36) NOT NULL COMMENT '主键',
  merchant_type VARCHAR(20) NOT NULL COMMENT '主体类型 SUPPLIER/STORE',
  merchant_id VARCHAR(36) NOT NULL COMMENT '主体ID',
  user_id VARCHAR(36) NOT NULL COMMENT '系统用户ID',
  username VARCHAR(100) NULL COMMENT '系统账号',
  phone VARCHAR(30) NOT NULL COMMENT '绑定手机号',
  member_role VARCHAR(20) NOT NULL DEFAULT 'OWNER' COMMENT '成员角色 OWNER/ADMIN/STAFF',
  bind_status TINYINT NOT NULL DEFAULT 0 COMMENT '绑定状态 0=待审核绑定 1=已绑定 2=已解绑',
  bind_time DATETIME NULL COMMENT '绑定生效时间',
  create_by VARCHAR(50) NULL,
  create_time DATETIME NULL,
  update_by VARCHAR(50) NULL,
  update_time DATETIME NULL,
  del_flag TINYINT NOT NULL DEFAULT 0 COMMENT '删除标志 0=正常 1=删除',
  PRIMARY KEY (id),
  KEY idx_b2b_merchant_user_merchant (merchant_type, merchant_id),
  KEY idx_b2b_merchant_user_user (user_id),
  KEY idx_b2b_merchant_user_phone (phone)
) COMMENT='B2B主体账号绑定关系';
```

说明：

- `cm_b2b_supplier.supplier_name` 保留作为业务主名称。
- `cm_b2b_store.store_name` 保留作为业务主名称。
- 主体与账号不再设计成简单一对一。`cm_b2b_merchant_user` 支持一个主体多个账号、一个账号管理多个主体。
- 本期登录用户申请时，先只创建 `OWNER` 绑定；`ADMIN/STAFF` 邀请可作为后续功能。
- `login_account` 可保留兼容旧数据，但新流程不再依赖它生成账号。
- 旧 `status` 字段可保留兼容，新增代码以 `reviewStatus`、`operationStatus` 为准；完成迁移后再评估是否废弃 `status`。
- `store_photos` 本期可用 JSON 字符串保存，后续如图片管理复杂再拆附件表。

### 方案 B：新增 B2B 资质附属表

适合后续需要多版本审核、历史快照、复审记录时使用。本期不优先。

可新增：

- `cm_b2b_merchant_qualification`

主表只保留核心状态和用户关系，资质字段放附属表。

---

## 五、权限体系改造

### 当前问题

当前 B2B 审核通过后创建新账号：

- 供应商审核通过生成 `supplier_yyyyMMddNNNN`
- 门店审核通过生成 `store_yyyyMMddNNNN`
- 通过 `sysBaseAPI.addUser(userJson)` 创建账号并绑定角色

这会导致同一自然人/企业负责人可能拥有多个登录账号，不利于统一登录、找回密码、审计和后续开通 B2C 服务。

### 目标模型

用户先在 `cm-cloud-system` 注册/登录。申请 B2B 身份时，B2B 保存主体资料，并在 `cm_b2b_merchant_user` 中保存当前用户和主体的待审核绑定关系；审核通过时，将绑定关系置为已绑定，并给当前用户增加 B2B 角色。

```text
sys_user
  ├─ sys_user_role: b2b_supplier
  ├─ sys_user_role: b2b_store
  └─ sys_user_role: supplier/cy_supplier/shfw_supplier/ly_supplier（如另行开通 B2C）

cm_b2b_merchant_user
  ├─ SUPPLIER + merchant_id + user_id + OWNER
  └─ STORE + merchant_id + user_id + OWNER
```

### 需要补充的 System 能力

优先复用已有能力；如果没有通用接口，需要在 System 增加一个通用角色绑定接口：

```java
void addUserRole(String userId, String roleCode);
```

或在 B2B 侧新增专用 Feign 包装：

```java
void updateUserRoleToB2b(String userId, String roleCode);
```

约束：

- `roleCode` 只允许 `b2b_supplier`、`b2b_store`
- 绑定前检查 `sys_user` 是否存在
- 绑定前检查 `sys_role.role_code` 是否存在
- 已绑定时幂等返回成功
- 绑定成功后清理用户权限缓存

### 权限菜单

现有初始化 SQL 已定义：

- `b2b_admin`
- `b2b_supplier`
- `b2b_store`

需要检查并补齐：

- `b2b:supplier:apply` 或公开申请白名单策略
- `b2b:store:apply` 或公开申请白名单策略
- 管理端审核权限：`b2b:supplier:review`、`b2b:store:review`
- 本人资料查看/修改权限：`b2b:supplier:detail`、`b2b:supplier:update`
- 门店本人资料查看/修改权限：建议补 `b2b:store:detail`、`b2b:store:update`

---

## 六、实施任务

### Task 1：确认 B2B 入驻字段和字典

**Files:**

- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/resources/db/b2b_init.sql`
- Modify: `code/tourism/docs-项目背景项目计划/b2b-api-contract.md`
- Modify: `code/tourism/docs-项目背景项目计划/交付文档/重新实施/b2b_permission_role_user_init.sql`

- [ ] 供应商/门店 `storeType` 暂统一按 `1=普通`、`2=自营`、`3=文旅优选` 实施，建议新增 B2B 独立字典初始化。
- [ ] 后续若产品确认门店类别，再统一修改 B2B 表注释、接口文档、前端展示文案。
- [ ] 主营类别按本期口径初始化为：`生鲜类`、`粮油类`、`快消类`、`其他`。

### Task 2：扩展 B2B 供应商入驻模型

**Files:**

- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/supplier/entity/CmB2bSupplier.java`
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/supplier/vo/SupplierApplyVO.java`
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/resources/mapper/supplier/CmB2bSupplierMapper.xml`
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/resources/db/b2b_init.sql`

- [ ] 增加 `authType`、`logoId`、`storeType`、`mainCategory`、`bankAccount`、`bankName`、`bankNo`、`description`、`storePhotos`、`mapAddress`、`coordinate`；其中供应商 `storeType` 取值为 `1=普通`、`2=自营`、`3=文旅优选`。
- [ ] 增加 `reviewStatus`、`operationStatus` 字段，分别对应 `review_status`、`operation_status`。
- [ ] 保留旧 `status` 兼容读取，新增流程以 `reviewStatus` 和 `operationStatus` 为准。
- [ ] `SupplierApplyVO` 增加字段校验：名称、认证类型、联系人、联系电话、联系地址必填；供应商/商户认证时营业执照必填。
- [ ] Mapper XML 补充新增字段映射。
- [ ] DDL 补充新增字段。

### Task 3：扩展 B2B 门店入驻模型

**Files:**

- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/store/entity/CmB2bStore.java`
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/store/vo/StoreApplyVO.java`
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/resources/mapper/store/CmB2bStoreMapper.xml`
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/resources/db/b2b_init.sql`

- [ ] 增加 `authType`、`logoId`、`mainCategory`、`bankAccount`、`bankName`、`bankNo`、`description`、`storePhotos`、`mapAddress`、`coordinate`。
- [ ] 增加 `reviewStatus`、`operationStatus` 字段，分别对应 `review_status`、`operation_status`。
- [ ] 保留旧 `status` 兼容读取，新增流程以 `reviewStatus` 和 `operationStatus` 为准。
- [ ] `StoreApplyVO` 增加字段校验：名称、认证类型、联系人、联系电话、联系地址必填；门店 `storeType` 暂与供应商一致，取值为 `1=普通`、`2=自营`、`3=文旅优选`；商户/供应商认证时营业执照必填。
- [ ] Mapper XML 补充新增字段映射。
- [ ] DDL 补充新增字段。

### Task 4：新增 B2B 主体账号绑定关系

**Files:**

- Create: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/merchant/entity/CmB2bMerchantUser.java`
- Create: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/merchant/mapper/CmB2bMerchantUserMapper.java`
- Create: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/resources/mapper/merchant/CmB2bMerchantUserMapper.xml`
- Create: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/merchant/service/ICmB2bMerchantUserService.java`
- Create: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/merchant/service/impl/CmB2bMerchantUserServiceImpl.java`
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/resources/db/b2b_init.sql`

- [ ] 新增 `cm_b2b_merchant_user` 表和实体。
- [ ] 新增 `createPendingOwner(merchantType, merchantId, loginUser, phone)` 方法。
- [ ] 新增 `activateOwner(merchantType, merchantId)` 方法，将 `bindStatus` 更新为 `1` 并写入 `bindTime`。
- [ ] 新增 `revokeByMerchant(merchantType, merchantId)` 方法，用于审核拒绝或解绑。
- [ ] 增加唯一性校验：同一个 `merchantType + merchantId + userId + memberRole=OWNER + delFlag=0` 不重复创建。

### Task 5：调整申请逻辑为登录用户申请

**Files:**

- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/supplier/controller/CmB2bSupplierController.java`
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/supplier/service/impl/CmB2bSupplierServiceImpl.java`
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/store/controller/CmB2bStoreController.java`
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/store/service/impl/CmB2bStoreServiceImpl.java`

- [ ] 取消 B2B 入驻申请接口上的公开申请主流程；默认要求用户已登录。
- [ ] 从 `SecurityUtils.getSubject().getPrincipal()` 读取当前 `LoginUser`。
- [ ] 写入主体资料时设置 `reviewStatus=0`、`operationStatus=0`。
- [ ] 同步写入 `cm_b2b_merchant_user`：`memberRole=OWNER`、`bindStatus=0`。
- [ ] 新增重复申请校验：同一 `userId` 已存在同类主体的 `OWNER` 绑定，且主体 `reviewStatus in (0,1)`、`operationStatus in (0,1)` 时不允许再次申请。
- [ ] 本计划仅实现登录用户申请。公开二维码/公开表单申请见同目录 `b2b-public-onboarding-plan.md`。

### Task 6：调整审核逻辑为激活主体、绑定账号、加角色

**Files:**

- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/supplier/service/impl/CmB2bSupplierServiceImpl.java`
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/store/service/impl/CmB2bStoreServiceImpl.java`
- Modify: `code/tourism/cm-module-system/cm-system-api/cm-system-cloud-api/src/main/java/org/jeecg/common/system/api/ISysBaseAPI.java`
- Modify: `code/tourism/cm-module-system/cm-system-biz/src/main/java/org/jeecg/modules/system/service/impl/SysBaseApiImpl.java`
- Modify: `code/tourism/cm-module-system/cm-system-biz/src/main/java/org/jeecg/modules/api/controller/SystemApiController.java`

- [ ] 审核通过时不再生成 `supplier_yyyyMMddNNNN` 或 `store_yyyyMMddNNNN`。
- [ ] 审核通过时将主体 `reviewStatus=1`、`operationStatus=1`。
- [ ] 审核通过时查询 `cm_b2b_merchant_user` 中的 `OWNER` 绑定，取 `userId`。
- [ ] 审核通过时将 `OWNER` 绑定 `bindStatus=1`。
- [ ] 供应商审核通过绑定 `b2b_supplier` 角色。
- [ ] 门店审核通过绑定 `b2b_store` 角色。
- [ ] 绑定角色接口需要幂等，重复绑定不报错。
- [ ] 审核拒绝更新 `reviewStatus=2`、`operationStatus=0`、`reviewRemark`、`reviewer`、`reviewTime`，并将待审核绑定置为 `bindStatus=2`。
- [ ] 停用只更新 `operationStatus=2`，暂不自动移除角色；本人接口必须校验主体 `operationStatus=1` 才允许业务操作。

### Task 7：补充本人数据隔离

**Files:**

- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/supplier/controller/CmB2bSupplierController.java`
- Modify: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/store/controller/CmB2bStoreController.java`
- Modify: B2B 供应商商品、仓库、报价、门店订单相关 Service

- [ ] B2B 供应商本人接口通过 `cm_b2b_merchant_user` 校验 `merchantType=SUPPLIER`、`userId=当前用户ID`、`bindStatus=1`。
- [ ] B2B 门店本人接口通过 `cm_b2b_merchant_user` 校验 `merchantType=STORE`、`userId=当前用户ID`、`bindStatus=1`。
- [ ] 本人业务操作必须校验主体 `reviewStatus=1`、`operationStatus=1`。
- [ ] 管理员接口保留全量查询，继续使用 `b2b_admin` 权限。
- [ ] 商品、仓库、报价提交时，校验 `supplierId` 属于当前用户。
- [ ] 门店下单、库存、商品档案查询时，校验 `storeId` 属于当前用户。

### Task 8：接口文档和交付文档更新

**Files:**

- Modify: `code/tourism/docs-项目背景项目计划/b2b-api-contract.md`
- Modify: `code/tourism/docs-项目背景项目计划/交付文档/phase1-supplier-delivery.md`
- Modify: `code/tourism/docs-项目背景项目计划/交付文档/phase3-store-order-delivery.md`
- Modify: `code/tourism/docs-项目背景项目计划/交付文档/TODO事项/b2b-design-todos.md`

- [ ] 更新 `POST /b2b/supplier/apply` 请求参数。
- [ ] 更新 `POST /b2b/store/apply` 请求参数。
- [ ] 更新审核返回：不再返回 `initialPassword`，可返回 `roleCode` 和 `userId`。
- [ ] 明确“用户注册/登录在 System，B2B 身份申请在 B2B”。
- [ ] 明确“审核管主体，绑定管账号，启停管业务可用性”。
- [ ] 明确本期只实现登录用户申请入驻，公开入驻为独立计划。
- [ ] 明确未来共享主体资质表是优化项，不纳入本期实施。

### Task 9：验证

**Files:**

- Test: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/test/java/org/jeecg/b2b/supplier/*`
- Test: `code/tourism/cm-server-cloud/cm-cloud-b2b/src/test/java/org/jeecg/b2b/store/*`

- [ ] 新增供应商入驻申请单元测试：登录用户申请后写入资质字段、`reviewStatus=0`、`operationStatus=0`，并创建 `OWNER` 待审核绑定。
- [ ] 新增供应商审核测试：审核通过后激活主体、激活 `OWNER` 绑定、调用 System 角色绑定接口，不调用 `addUser`。
- [ ] 新增门店入驻申请单元测试：登录用户申请后写入资质字段、`reviewStatus=0`、`operationStatus=0`，并创建 `OWNER` 待审核绑定。
- [ ] 新增门店审核测试：审核通过后激活主体、激活 `OWNER` 绑定、调用 System 角色绑定接口，不调用 `addUser`。
- [ ] 新增重复申请测试：同一用户已有待审/通过/停用身份时不允许重复申请。
- [ ] 运行 `mvn test -pl cm-cloud-b2b -am -P dev`。
- [ ] 运行 `mvn package -pl cm-cloud-b2b -am -DskipTests -P dev`。

---

## 七、验收标准

- 登录用户可提交 B2B 供应商入驻申请，数据写入 `cm_b2b_supplier`，包含完整资质字段、`reviewStatus=0`、`operationStatus=0`，并写入 `cm_b2b_merchant_user` 待审核绑定。
- 登录用户可提交 B2B 门店入驻申请，数据写入 `cm_b2b_store`，包含完整资质字段、`reviewStatus=0`、`operationStatus=0`，并写入 `cm_b2b_merchant_user` 待审核绑定。
- 管理员审核通过供应商后，该用户获得 `b2b_supplier` 角色，不生成新账号密码。
- 管理员审核通过门店后，该用户获得 `b2b_store` 角色，不生成新账号密码。
- B2B 本人侧接口通过 `cm_b2b_merchant_user` 按当前用户隔离数据。
- B2C 线上商城入驻仍走 `cm-cloud-shop` 与 `cm_shop_supplier`，不与 B2B 入驻表混写。
- 未来共享主体资质表仅记录为优化项，本期不实施。
