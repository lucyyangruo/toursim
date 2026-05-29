# B2B 商家入驻与权限体系改造交付文档

**交付日期**：2026-05-29  
**状态**：已完成后台核心改造，测试编译通过；父 POM 仍配置 Surefire 跳过测试执行

---

## 一、交付范围

本次按 `TODO事项/b2b-merchant-onboarding-permission-plan.md` 实施后台改造：

- B2B 供应商/门店入驻主流程改为登录用户提交申请。
- 审核通过后不再生成 `supplier_yyyyMMddNNNN` / `store_yyyyMMddNNNN` 新账号。
- 新增 B2B 主体账号绑定关系 `cm_b2b_merchant_user`。
- 审核通过后激活主体和 OWNER 绑定，并给当前 `sys_user` 增加 `b2b_supplier` 或 `b2b_store` 角色。
- 扩展供应商/门店资质字段和拆分状态字段。
- 通过 `cm_b2b_merchant_user` 对供应商/门店本人侧关键接口做主体隔离。
- 门店下单改为同时校验 `reviewStatus=1`、`operationStatus=1`。

---

## 二、数据模型

### 供应商 `cm_b2b_supplier`

新增字段：

- `auth_type`
- `logo_id`
- `store_type`：供应商店铺类别，`1=普通`、`2=自营`、`3=文旅优选`
- `main_category`
- `category_ids`
- `bank_account`
- `bank_name`
- `bank_no`
- `description`
- `store_photos`
- `map_address`
- `coordinate`
- `review_status`
- `operation_status`
- `supply_source_id`
- `credit_limit`

### 门店 `cm_b2b_store`

新增字段：

- `auth_type`
- `logo_id`
- `store_type`：门店店铺类别，暂与供应商一致，`1=普通`、`2=自营`、`3=文旅优选`
- `main_category`
- `category_ids`
- `bank_account`
- `bank_name`
- `bank_no`
- `description`
- `store_photos`
- `map_address`
- `coordinate`
- `review_status`
- `operation_status`
- `supply_source_id`

说明：门店 `store_type` 本期暂与供应商保持一致，不默认复用 `cm-cloud-shop` 的店铺类别；后续如门店需要独立分类，再单独调整。
说明：供应商/门店主体表字段已按当前要求对齐，除名称字段分别为 `supplier_name` / `store_name` 外，其余资质、状态、扩展字段保持一致。

### 账号绑定 `cm_b2b_merchant_user`

新增表用于主体与系统用户关系：

- `merchant_type`：`SUPPLIER` / `STORE`
- `merchant_id`
- `user_id`
- `username`
- `phone`
- `member_role`：本期创建 `OWNER`
- `bind_status`：`0=待审核绑定`、`1=已绑定`、`2=已解绑`
- `bind_time`

---

## 三、接口与服务行为

### 申请入驻

涉及：

- `CmB2bSupplierServiceImpl.apply`
- `CmB2bStoreServiceImpl.apply`
- `CmB2bSupplierController.applySupplier`
- `CmB2bStoreController.apply`

新行为：

1. 从当前登录用户读取 `LoginUser`。
2. 校验同一用户不存在同类型 OWNER 的待审/已绑定申请。
3. 校验供应商/门店 `storeType` 只允许 `1=普通`、`2=自营`、`3=文旅优选`。
4. 保存主体资料，写入 `reviewStatus=0`、`operationStatus=0`。
5. 写入 `cm_b2b_merchant_user`，`memberRole=OWNER`、`bindStatus=0`。

### 审核入驻

涉及：

- `CmB2bSupplierServiceImpl.review`
- `CmB2bStoreServiceImpl.review`

新行为：

1. 审核通过：主体 `reviewStatus=1`、`operationStatus=1`。
2. 激活 OWNER 绑定：`bindStatus=1`、写入 `bindTime`。
3. 调用 System API：`addUserRole(userId, roleCode)`。
4. 供应商绑定 `b2b_supplier`，门店绑定 `b2b_store`。
5. 审核拒绝：主体 `reviewStatus=2`、`operationStatus=0`，OWNER 绑定置为 `bindStatus=2`。
6. 不再调用 `sysBaseAPI.addUser`，不返回 `initialPassword`。

### System 角色绑定

涉及：

- `ISysBaseAPI.addUserRole`
- `SysBaseAPIFallback.addUserRole`
- `SystemApiController.addUserRole`
- `SysBaseApiImpl.addUserRole`

约束：

- 仅允许绑定 `b2b_supplier`、`b2b_store`。
- 校验用户存在。
- 校验角色编码存在。
- 已绑定时幂等成功。
- 绑定后清理 `SYS_USERS_CACHE` 中对应用户缓存。

---

## 四、主要文件

新增：

- `cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/merchant/entity/CmB2bMerchantUser.java`
- `cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/merchant/mapper/CmB2bMerchantUserMapper.java`
- `cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/merchant/service/ICmB2bMerchantUserService.java`
- `cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/merchant/service/impl/CmB2bMerchantUserServiceImpl.java`
- `cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/common/service/B2bMerchantAccessService.java`
- `cm-server-cloud/cm-cloud-b2b/src/main/resources/mapper/merchant/CmB2bMerchantUserMapper.xml`
- `cm-server-cloud/cm-cloud-b2b/src/test/java/org/jeecg/b2b/supplier/CmB2bSupplierOnboardingTest.java`
- `cm-server-cloud/cm-cloud-b2b/src/test/java/org/jeecg/b2b/store/CmB2bStoreOnboardingTest.java`

修改：

- B2B 供应商/门店实体、VO、Mapper XML、Service、Controller
- `cm-server-cloud/cm-cloud-b2b/src/main/resources/db/b2b_init.sql`
- `cm-module-system/cm-system-api/cm-system-cloud-api/src/main/java/org/jeecg/common/system/api/ISysBaseAPI.java`
- `cm-module-system/cm-system-api/cm-system-cloud-api/src/main/java/org/jeecg/common/system/api/fallback/SysBaseAPIFallback.java`
- `cm-module-system/cm-system-biz/src/main/java/org/jeecg/modules/api/controller/SystemApiController.java`
- `cm-module-system/cm-system-biz/src/main/java/org/jeecg/modules/system/service/impl/SysBaseApiImpl.java`
- `docs-项目背景项目计划/交付文档/TODO事项/b2b-design-todos.md`

---

## 五、验证结果

### RED 阶段

新增测试后首次编译失败，符合预期：

```text
程序包 org.jeecg.b2b.merchant.entity 不存在
程序包 org.jeecg.b2b.merchant.service 不存在
```

### 编译验证

```bash
mvn -pl cm-server-cloud/cm-cloud-b2b -am -DskipTests=false test-compile
```

结果：

```text
BUILD SUCCESS
Compiling 126 source files
Compiling 5 test sources
```

```bash
mvn -pl cm-module-system/cm-system-biz -am -DskipTests compile
```

结果：

```text
BUILD SUCCESS
Compiling 335 source files
```

### 测试执行说明

项目父 POM 中 `maven-surefire-plugin` 明确配置：

```xml
<skipTests>true</skipTests>
```

因此 `mvn test` 阶段输出 `Tests are skipped.`。本次已完成测试源码编译验证，但未能通过 Maven Surefire 实际执行测试方法。

---

## 六、后续事项

- 门店 `storeType` 本期已按供应商同口径更新；后续如需独立枚举，已补入 `b2b-design-todos.md` 跟踪。
- 公开入驻流程本期未实现，仍按 `b2b-public-onboarding-plan.md` 作为独立计划推进。
- 现有运行库已按新增字段和 `cm_b2b_merchant_user` 表执行迁移；`b2b_init.sql` 已更新新建库初始化结构。

---

## 七、运行库迁移执行记录

执行库：`cm_tourism_business`

执行时间：`2026-05-29 11:17:04`

执行结果：

- `cm_b2b_supplier`：补充 `auth_type`、`logo_id`、`store_type`、`main_category`、`category_ids`、`bank_account`、`bank_name`、`bank_no`、`description`、`store_photos`、`map_address`、`coordinate`、`review_status`、`operation_status`、`supply_source_id`、`credit_limit`。
- `cm_b2b_store`：补充 `auth_type`、`logo_id`、`store_type`、`main_category`、`category_ids`、`bank_account`、`bank_name`、`bank_no`、`description`、`store_photos`、`map_address`、`coordinate`、`review_status`、`operation_status`、`supply_source_id`、`credit_limit`。
- `cm_b2b_supplier.store_type` 注释更新为：`供应商店铺类别 1=普通 2=自营 3=文旅优选`。
- `cm_b2b_store.store_type` 注释更新为：`门店店铺类别 1=普通 2=自营 3=文旅优选`。
- `cm_b2b_merchant_user` 已创建或确认存在。
- 旧 `status` 回填：供应商 `review_status` 6 行、`operation_status` 5 行；门店 `review_status` 2 行、`operation_status` 1 行。
- 二次对齐：`cm_b2b_store` 补充 `category_ids`、`supply_source_id`；`cm_b2b_supplier` 补充 `credit_limit`。最终两张表均为 35 列，差异仅为 `supplier_name` / `store_name`。
