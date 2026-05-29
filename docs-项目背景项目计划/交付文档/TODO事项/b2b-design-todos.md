# B2B 模块设计待改进事项

> 记录日期：2026-05-25  
> 背景：V1 阶段为简化实现，以下条目在业务复杂度提升后需要重新设计。

---

## TODO-001：集采触发时支持调整采购数量

**当前实现**

`CmB2bCollectiveOrderServiceImpl.trigger()` 在触发集采时，直接将所有符合条件的门店订单明细的数量汇总后写入集采单，不修改 `cm_b2b_supplier_stock`。`locked_qty` 在门店下单时（`create()`）已经设置，集采触发仅做聚合，不再调整库存。

**问题**

1. 供应商通常有最小起批量（MOQ）。若汇总数量未达到供应商 MOQ，集采单写的数量不符合实际采购条件，需要人工干预。
2. 平台运营有时需要在集采触发时向上取整（比如凑整箱/整托），或者拆分为多个批次，当前没有任何调整入口。
3. 若平台修改了集采数量（比如增加），对应的 `locked_qty` 也需要同步增减，但目前两者之间没有联动。

**改进方向**

- 在 `trigger()` 或新增 `adjustCollective()` 接口中，允许平台输入最终采购数量（不低于汇总数量）。
- 若最终数量 > 汇总数量（平台主动多采），需调用 `lockStock()` 补锁差额，或从平台备货池中扣减。
- 将 MOQ 校验加入集采触发前置检查，未达 MOQ 时告警但不阻断（保持 V1 软约束风格）。

**涉及文件**

- `b2b/collective/service/impl/CmB2bCollectiveOrderServiceImpl.java`
- `b2b/stock/service/impl/CmB2bStockServiceImpl.java`（新增批量调整方法）

---

## TODO-002：支持门店可见多供应商 + 自选供应商下单

**当前实现**

`cm_b2b_platform_catalog` 表有 `preferredQuoteId`（单值字段），平台为每个目录商品指定唯一优选供应商报价。门店只能看到平台的统一刊价，无法感知是哪家供应商，更无法选择。

**问题**

1. 业务上希望允许门店在平台上看到同类商品的多家供应商报价，自行选择（如按价格、交期、品牌等）。
2. 当前 `lockStock`（门店下单时）取的是 `catalog.preferredQuoteId` 对应的供应商，若门店能自选供应商，锁库存的目标供应商需要来自门店的选择，而不是 catalog 的默认值。
3. 集采触发的 `trigger()` 按 `catalogId` 分组后再解析 `preferredQuoteId` 确定供应商，若同一个 catalogId 下有多家供应商被不同门店选中，需要按 `catalogId + supplierId` 双维度分组生成集采单。

**改进方向**

### 方案 A：Catalog 保持不变，在订单层记录供应商选择

- `cm_b2b_platform_catalog` 不存 `preferredQuoteId`，改为只定义商品基础属性（名称、分类、单位、图片等）
- 新增 `cm_b2b_catalog_quote_rel` 关联表，记录一个 catalog 下有哪些生效报价（多对多）：
  ```
  catalog_id | quote_id | supplier_id | display_price | sort_order | is_recommended
  ```
- 门店侧接口返回该 catalog 下所有可选报价列表（供应商名称、价格、交期，不暴露 supplierId 原始 ID）
- `StoreOrderCreateVO.OrderItemVO` 增加 `quoteId` 字段，门店下单时指定选哪家
- `lockStock` 改为从 `orderItem.quoteId` 解析供应商，不再依赖 `catalog.preferredQuoteId`

### 方案 B：保留 preferredQuoteId 作为默认值，叠加门店可选

- `catalog.preferredQuoteId` 保留，作为"平台推荐"
- 允许门店下单时覆盖，传入 `quoteId` 参数
- 若 `quoteId` 为空则 fallback 到 `preferredQuoteId`
- 改动量最小，向后兼容

### 集采触发的改动（两方案共同需要）

`trigger()` 的分组逻辑从：
```java
// 当前：按 catalogId 分组
Map<String, List<...>> byCatalog = filtered.stream()
    .collect(Collectors.groupingBy(item -> item.getCatalogId()));
```
改为：
```java
// 改后：按 catalogId + supplierId（或 quoteId）双维度分组
Map<String, List<...>> byKey = filtered.stream()
    .collect(Collectors.groupingBy(item ->
        item.getCatalogId() + ":" + item.getChosenSupplierId()));
```

**涉及文件**

- `b2b/catalog/entity/CmB2bPlatformCatalog.java`（修改或移除 `preferredQuoteId`）
- `b2b/catalog/service/impl/CmB2bPlatformCatalogServiceImpl.java`（listForStore 返回多报价）
- `b2b/store/vo/StoreOrderCreateVO.java`（OrderItemVO 增加 `quoteId`）
- `b2b/store/service/impl/CmB2bStoreOrderServiceImpl.java`（lockStock 使用 quoteId）
- `b2b/collective/service/impl/CmB2bCollectiveOrderServiceImpl.java`（trigger 双维度分组）
- 新增：`b2b/catalog/entity/CmB2bCatalogQuoteRel.java`（如选方案 A）

---

## TODO-003：供应商库存申报审核机制（可选增强）

**当前实现**

`POST /b2b/stock/replenish` 供应商申报补货后直接累加 `available_qty`，无审核环节。

**问题**

若供应商虚报库存（申报 10000 件但实际只有 100 件），平台无从感知，会导致集采后供应商无法按量交货。

**改进方向**

- 补货申报写入待审状态（`status=0`），平台确认后才增加 `available_qty`
- 或引入"预约库存"字段（`declared_qty`），与 `available_qty` 分离，平台核实后合并
- 对接供应商 ERP / WMS 自动核验（长期方向）

**涉及文件**

- `b2b/stock/controller/CmB2bStockController.java`
- `b2b/stock/service/impl/CmB2bStockServiceImpl.java`
- `b2b/stock/entity/CmB2bSupplierStock.java`（增加 `declaredQty` 字段）

---

## TODO-004：门店下单时库存不足应硬性阻断（软约束改硬约束）

**当前实现**

`CmB2bStoreOrderServiceImpl.create()` 调用 `lockStock()` 时用 `try-catch` 吞掉了异常：

```java
// 第156行（当前代码）
try {
    stockService.lockStock(quote.getSupplierId(), quote.getProductId(),
            itemVO.getQuantity(), order.getId());
} catch (JeecgBootException e) {
    // 库存不足时仍允许下单但记录警告（V1简化）
    log.warn("锁库存失败（库存不足），商品：{}，orderId：{}，msg：{}",
            catalog.getProductName(), order.getId(), e.getMessage());
}
```

`lockStock()` 内部在以下两种情况会抛出 `JeecgBootException`：
1. `cm_b2b_supplier_stock` 中不存在该供应商商品的库存记录（供应商未申报过库存）
2. `available_qty < qty`（当前可售量不足）

但由于异常被捕获后仅打 warn 日志，**订单照样创建成功**，实际库存没有被锁定。

**问题**

- 门店看到的订单状态是"已创建/待支付"，但对应的供应商库存实际上没有占位
- 若多个门店同时下单超过可售量，所有订单均能创建成功，导致集采时供应商实际无法履单
- 运营只能靠日志排查，无法在下单环节提前感知库存问题

**改进方案**

去掉 `try-catch`，让 `lockStock` 的异常直接向上传播，由 `@Transactional` 回滚整个下单事务：

```java
// 改后
if (catalog.getPreferredQuoteId() == null) {
    throw new JeecgBootException("商品【" + catalog.getProductName() + "】暂无可用供应商，无法下单");
}
CmB2bSupplierQuote quote = quoteMapper.selectById(catalog.getPreferredQuoteId());
if (quote == null) {
    throw new JeecgBootException("商品【" + catalog.getProductName() + "】报价单不存在，无法下单");
}
// 不捕获异常，库存不足时直接抛出，事务回滚，订单不创建
stockService.lockStock(quote.getSupplierId(), quote.getProductId(),
        itemVO.getQuantity(), order.getId());
```

同时建议在调用 `lockStock` 之前做前置检查，提前给出友好错误信息：

```java
int available = stockService.getAvailableQty(quote.getSupplierId(), quote.getProductId());
if (available < itemVO.getQuantity()) {
    throw new JeecgBootException("商品【" + catalog.getProductName()
            + "】库存不足，当前可售：" + available + "，需要：" + itemVO.getQuantity());
}
```

**业务影响**

- 修改后门店下单时若库存不足，接口返回错误，前端需展示"库存不足，无法下单"提示
- 平台上架前应确保供应商已申报足够库存，否则门店无法下单

**涉及文件**

- `b2b/store/service/impl/CmB2bStoreOrderServiceImpl.java`（`create()` 方法，第155-170行）

---

## TODO-005：B2B 登录鉴权启用后补充公开接口白名单

**当前实现**

`cm-cloud-b2b` V1 阶段为简化联调，Controller 中仅用注释标注"预期权限"，尚未启用完整的 Token 校验、权限注解和公开接口白名单。

供应商入驻申请、门店入驻申请、支付回调等接口从业务上需要允许未登录用户或第三方系统访问，但目前没有统一的公开接口标识。

> 2026-05-27 更新：已在 Gateway 增加 `/b2b/**` Token 前置校验，已在 B2B Controller 增加 `@RequiresPermissions` / `@IgnoreAuth` 标注。本 TODO 仍保留，用于后续补充 system 菜单权限初始化、角色绑定、本人数据隔离和支付回调验签。

**问题**

后续如果在 `cm-cloud-b2b` 启用 Shiro/JWT 或在 Gateway 增加 Token 校验，未提前声明白名单会导致以下接口被误拦截：

1. 供应商未登录前无法提交入驻申请。
2. 门店未登录前无法提交入驻申请。
3. 第三方支付平台回调无法进入 B2B 支付回调接口。
4. 前端联调时公开接口与需登录接口边界不清晰，容易出现 401/403 排查困难。

**改进方向**

- 在 B2B 鉴权方案中明确公开接口清单：
  - `POST /b2b/supplier/apply`
  - `POST /b2b/store/apply`
  - `POST /b2b/payment/callback/tonglian`
  - `POST /b2b/payment/callback/wechat`
  - `POST /b2b/payment/callback/alipay`
- 若采用服务内 Shiro/JWT 校验，在公开接口方法上增加 `@IgnoreAuth`。
- 若采用 Gateway 统一认证，在 Gateway 白名单中同步维护上述路径。
- 公开接口仍需保留业务级防护，例如参数校验、手机号/企业信息重复申请校验、支付回调签名验签、频率限制。
- 在接口文档中补充"公开接口无需 `X-Access-Token`，其余接口必须携带 `X-Access-Token`"的说明。

**涉及文件**

- `b2b/supplier/controller/CmB2bSupplierController.java`
- `b2b/store/controller/CmB2bStoreController.java`
- `b2b/payment/controller/CmB2bPaymentController.java`
- `cm-cloud-gateway` 鉴权过滤器或白名单配置（如启用 Gateway Token 校验）
- `docs-项目背景项目计划/b2b-api-contract.md`

---

## TODO-006：B2B 操作日志从 SLF4J 升级为数据库审计

**当前实现**

`cm-cloud-b2b` 当前提供了 `B2bBaseCommonService` 作为 `BaseCommonService` 的轻量实现，用于满足 `AutoLogAspect` 注入依赖。该实现只将操作日志输出到 SLF4J：

```java
log.info("[AutoLog] content={} type={} operateType={}", logContent, logType, operateType);
```

因此日志会进入应用日志文件，但不会写入 `sys_log` 等数据库审计表。

**问题**

1. 平台运营无法在后台统一查询 B2B 操作记录。
2. 关键业务动作缺少可检索的审计链路，例如入驻审核、报价审核、商品上下架、人工确认收款、集采触发、发货、结算打款。
3. 如果后续启用 `@AutoLog`，仅写 SLF4J 不能满足生产审计、追责和问题排查要求。
4. 现有 `BaseCommonServiceImpl` 直写数据库的实现依赖 `cm-boot-base-core` 完整构建产物，当前 B2B 本地适配方案未启用该落库能力。

**改进方向**

- 优先方案：恢复可用的 `BaseCommonServiceImpl`，让 `@AutoLog` 直接写入 `sys_log`。
- 备选方案：在 `cm-system-cloud-api` 中补充日志写入 Feign 接口，由 B2B 调用 system 统一落库。
- 关键写接口补充 `@AutoLog`，至少覆盖：
  - 供应商/门店审核与状态变更
  - 商品目录新增、编辑、上下架
  - 供应商商品、仓库、报价新增/编辑/审核/撤回
  - 门店下单、取消、确认收货
  - 支付人工确认
  - 集采触发、供应商确认、发货、异常标记
  - 结算打款
- 日志内容应包含当前登录用户、业务单据 ID、关键状态变更、来源 IP 和操作结果。

**涉及文件**

- `b2b/config/B2bBaseCommonService.java`
- `cm-boot-base-core/src/main/java/org/jeecg/modules/base/service/impl/BaseCommonServiceImpl.java`
- `cm-module-system/cm-system-api/cm-system-cloud-api/src/main/java/org/jeecg/common/system/api/ISysBaseAPI.java`（如采用 Feign 方案）
- B2B 各 Controller 写操作方法（补充 `@AutoLog`）

---

## TODO-007：门店 `storeType` 暂与供应商保持一致

**当前实现**

本期 B2B 入驻权限改造中，供应商和门店的 `storeType` 暂统一按以下枚举实施：

- `1=普通`
- `2=自营`
- `3=文旅优选`

门店 `storeType` 不默认采用 `cm-cloud-shop` 的 `store_type` 字典内容。历史 B2B 文档中曾写过 `1=普通门店、2=连锁门店`，该口径已废弃；如后续产品确认门店要独立分类，再另行设计。

**问题**

1. 当前供应商和门店临时共用一套 B2B 入驻分类，满足本期页面选项和后端校验。
2. 该口径不是 `cm-cloud-shop` 的“普通/自营/平台”，不要直接复用商城字典。
3. 后续若门店侧需要按采购主体、连锁总部、单体门店、景区门店等维度分类，需要新增门店独立枚举并迁移存量数据。

**改进方向**

- 当前建议新增 B2B 独立字典，供应商/门店可先共用 `b2b_store_type` 或拆分为 `b2b_supplier_store_type`、`b2b_store_type`。
- 如果后续门店类别独立，同步修改 `cm_b2b_store.store_type` 注释、`StoreApplyVO` 校验、接口文档和前端选项。
- 若门店类别影响下单、结算或可见目录，需要在对应业务查询中补充过滤条件。

**涉及文件**

- `b2b/store/entity/CmB2bStore.java`
- `b2b/store/vo/StoreApplyVO.java`
- `cm-cloud-b2b/src/main/resources/db/b2b_init.sql`
- `docs-项目背景项目计划/b2b-api-contract.md`

---

## 补充确认：B2B 入驻绑定、联系人和状态口径

**当前确认**

- `coordinate` 表示地图坐标，不是联系人名称；建议保存经纬度字符串，例如 `lng,lat`。
- 供应商/门店主体表字段已按当前要求对齐，除名称字段分别为 `supplier_name` / `store_name` 外，`store_type`、`category_ids`、`supply_source_id`、`credit_limit` 等资质和扩展字段保持一致。
- 联系人名称保存到主体表的 `contactPerson` / `contact_person`，供应商写 `cm_b2b_supplier`，门店写 `cm_b2b_store`。
- `cm_b2b_merchant_user` 是主体与系统用户的绑定关系表，保存 `userId`、`username`、`phone`、`memberRole`、`bindStatus` 等信息；其中 `phone` 可来自当前登录用户手机号或申请表的 `contactPhone`。
- 本期审核通过时只激活一个 `OWNER` 绑定，并给该 `OWNER` 对应的 `sys_user` 授予 `b2b_supplier` 或 `b2b_store` 角色；不会给多个用户批量赋角色。
- `ADMIN`、`STAFF` 等多成员邀请、角色分配属于后续扩展，当前不与 `coordinate` 关联。
- `reviewStatus` 表示入驻审核状态：`0=待审核`、`1=审核通过`、`2=审核拒绝`。
- `operationStatus` 表示业务启停状态：`0=待启用`、`1=启用`、`2=停用`。入驻审核阶段会随审核结果初始化或联动，审核通过后平台可单独通过该字段控制主体是否允许业务操作。
- “校验同一用户不存在同类型 OWNER 的待审/已绑定申请”表示同一个用户在同一商户类型下不能重复拥有待审核或已绑定的 `OWNER` 申请，例如不能同时有两个供应商 OWNER 待审/已绑定；该规则不限制同一用户同时作为供应商 OWNER 和门店 OWNER，也不限制后续 `ADMIN`、`STAFF` 成员关系。

**后续待确认**

- 是否允许同一用户同时拥有供应商 OWNER 和门店 OWNER。
- 公开入驻场景中，联系人手机号与最终认领账号手机号是否必须一致。
- 停用主体时是否同步冻结 `cm_b2b_merchant_user` 绑定，或仅由 `operationStatus` 拦截业务操作。

**涉及文件**

- `b2b/merchant/entity/CmB2bMerchantUser.java`
- `b2b/merchant/service/ICmB2bMerchantUserService.java`
- `b2b/supplier/entity/CmB2bSupplier.java`
- `b2b/store/entity/CmB2bStore.java`
- `docs-项目背景项目计划/交付文档/TODO事项/b2b-public-onboarding-plan.md`

---

## TODO-008：公开入驻流程另行实现

**状态：已完成后端核心流程（2026-05-29）**

**当前实现**

本期已将 B2B 供应商/门店入驻主流程调整为“登录用户提交申请”。`POST /b2b/supplier/apply`、`POST /b2b/store/apply` 需要当前用户身份，用于写入 `cm_b2b_merchant_user` 的负责人绑定关系。

已补充公开入驻后端核心接口：

- `POST /b2b/public/onboarding/apply`
- `POST /b2b/public/onboarding/send-claim-code`
- `POST /b2b/onboarding/claim`

**问题**

公开入口无法直接绑定 `sys_user`，当前实现先落主体和待认领 OWNER 绑定；审核通过后保持 `operationStatus=0`，等待手机号对应登录用户认领。防刷、图形验证码、短信网关真实发送仍需要接入具体基础能力。

**改进方向**

- 接入正式短信发送能力，目前后端生成并缓存认领码，真实发送需对接短信服务。
- 增加图形验证码、频控、同手机号/企业名称重复申请校验。
- 与登录用户申请主流程共享资质字段，但不要绕过 `cm_b2b_merchant_user` 绑定模型。

**涉及文件**

- `docs-项目背景项目计划/交付文档/TODO事项/b2b-public-onboarding-plan.md`
- `cm-server-cloud/cm-cloud-b2b/src/main/java/org/jeecg/b2b/onboarding/`
