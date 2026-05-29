# Phase 3 交付文档 — 门店管理 + 门店订单

**交付日期**: 2026-05-24  
**状态**: ✅ 编译通过（81 个源文件）| ⚠️ API 验证进行中（已完成 Step 1–7）  
**构建命令**: `mvn clean package -pl cm-cloud-b2b -am -DskipTests -P dev`

---

## 交付范围

### Phase 3A：门店管理模块

#### 3A-1 实体类

| 文件 | 表 | 说明 |
|------|----|------|
| `store/entity/CmB2bStore.java` | `cm_b2b_store` | 门店主表 |
| `store/entity/CmB2bStoreProduct.java` | `cm_b2b_store_product` | 门店已入库商品（收货后自动创建） |
| `store/entity/CmB2bStoreStock.java` | `cm_b2b_store_stock` | 门店库存 |

**CmB2bStore 字段说明**：

| 字段 | 类型 | 说明 |
|------|------|------|
| `storeName` | String | 门店名称 |
| `storeType` | Integer | 门店店铺类别：1=普通，2=自营，3=文旅优选 |
| `contactPerson/Phone/Email` | String | 联系人信息 |
| `province/city/address` | String | 地址信息 |
| `businessLicense` | String | 营业执照号 |
| `status` | Integer | 0=待审 1=通过 2=拒绝 3=停用 |
| `reviewRemark/reviewer/reviewTime` | - | 审核信息 |
| `loginAccount` | String | 审核通过后自动生成（格式：`store_yyyyMMddNNNN`） |
| `creditLimit` | BigDecimal | 授信额度（预留） |
| `delFlag` | Integer | `@TableLogic` 逻辑删除 |

#### 3A-2 Mapper

| 文件 | 自定义方法 |
|------|-----------|
| `store/mapper/CmB2bStoreMapper.java` | 无（继承 BaseMapper） |
| `store/mapper/CmB2bStoreProductMapper.java` | `selectByStoreIdAndCatalogId(storeId, catalogId)` |
| `store/mapper/CmB2bStoreStockMapper.java` | `selectByStoreProduct(storeId, productId)` |

#### 3A-3 Mapper XML

| 文件 | 关键 SQL |
|------|---------|
| `resources/mapper/store/CmB2bStoreMapper.xml` | BaseResultMap |
| `resources/mapper/store/CmB2bStoreProductMapper.xml` | `selectByStoreIdAndCatalogId`（含 `del_flag=0` 过滤，`LIMIT 1`） |
| `resources/mapper/store/CmB2bStoreStockMapper.xml` | `selectByStoreProduct` |

#### 3A-4 Service / Impl

| 接口 | 方法 | 说明 |
|------|------|------|
| `ICmB2bStoreService` | `apply(StoreApplyVO)` | 创建门店，status=0，返回 id+status |
| | `review(StoreReviewVO)` | 仅审核 status=0 的门店；通过时生成 loginAccount（`store_yyyyMMddNNNN`）和初始密码 `Cm@123456` |
| | `changeStatus(id, status, remark)` | 仅允许 1（通过）或 3（停用） |
| `ICmB2bStoreProductService` | 无自定义方法 | 继承 IService |
| `ICmB2bStoreStockService` | `getByStoreProduct(storeId, productId)` | 查库存 |
| | `addInbound(storeId, productId, catalogId, qty)` | 入库：创建或更新库存记录，更新 `lastInTime` |

#### 3A-5 Controller

| 路径前缀 | 端点 | 说明 |
|---------|------|------|
| `/b2b/store` | `POST /apply` | 门店申请 |
| | `GET /list` | 门店列表（管理员） |
| | `PUT /review` | 审核门店 |
| | `PUT /status` | 修改门店状态 |
| | `GET /stock/list` | 门店库存列表 |
| | `GET /product/list` | 门店已入库商品列表 |

#### 3A-6 VO 类

| 文件 | 字段 |
|------|------|
| `store/vo/StoreApplyVO.java` | storeName, storeType, contactPerson, contactPhone, contactEmail, province, city, address, businessLicense |
| `store/vo/StoreReviewVO.java` | id, status, reviewRemark, reviewer |

---

### Phase 3B：门店订单模块

#### 3B-1 实体类

| 文件 | 表 | 说明 |
|------|----|------|
| `store/entity/CmB2bStoreOrder.java` | `cm_b2b_store_order` | 门店订单主表 |
| `store/entity/CmB2bStoreOrderItem.java` | `cm_b2b_store_order_item` | 订单明细 |
| `payment/entity/CmB2bPayment.java` | `cm_b2b_payment` | 支付记录 |
| `collective/entity/CmB2bDelivery.java` | `cm_b2b_delivery` | 发货记录（Phase 5 完整实现，此处为存根） |

**CmB2bStoreOrder 订单状态**：

| 值 | 含义 |
|----|------|
| 0 | 待支付 |
| 1 | 已支付，待集采匹配 |
| 2 | 集采中 |
| 3 | 发货中 |
| 4 | 全部收货 |
| 5 | 部分收货（结案） |
| 6 | 已取消 |
| 7 | 已退款 |
| 8 | 已结算 |

**CmB2bStoreOrderItem 关键字段**：

| 字段 | 说明 |
|------|------|
| `catalogId` | 关联平台目录 ID |
| `catalogPrice` | 下单时的目录价（快照） |
| `actualPrice` | 实际成交价（`PriceTierCalculator` 按数量计算） |
| `subtotal` | `actualPrice × quantity` |
| `collectiveItemId` | 关联集采明细 ID（下单时为 null，匹配集采后写入） |
| `receivedQty` | 累计收货数量（`confirmReceive` 时更新） |

#### 3B-2 Mapper

| 文件 | 自定义方法 |
|------|-----------|
| `store/mapper/CmB2bStoreOrderMapper.java` | 无（继承 BaseMapper） |
| `store/mapper/CmB2bStoreOrderItemMapper.java` | `selectByOrderId(orderId)` |
| | `selectByCollectiveItemIdAndStoreId(collectiveItemId, storeId)` |
| `payment/mapper/CmB2bPaymentMapper.java` | 无 |
| `collective/mapper/CmB2bDeliveryMapper.java` | 无 |

**selectByCollectiveItemIdAndStoreId SQL**（JOIN 查询）：

```sql
SELECT soi.* FROM cm_b2b_store_order_item soi
JOIN cm_b2b_store_order so ON soi.store_order_id = so.id
WHERE soi.collective_item_id = #{collectiveItemId}
  AND so.store_id = #{storeId}
  AND so.del_flag = 0
```

#### 3B-3 Service / Impl

**ICmB2bStoreOrderService 接口方法**：

| 方法 | 说明 |
|------|------|
| `create(StoreOrderCreateVO)` | 门店下单核心逻辑 |
| `cancel(id, cancelReason)` | 取消订单（仅 status=0） |
| `confirmReceive(ConfirmReceiveVO)` | 确认收货 |
| `detail(id)` | 订单详情 |
| `listByStore(storeId, orderStatus, page)` | 门店订单列表 |

**create() 业务流程**：

```
1. 校验门店 status=1（已通过审核）
2. 批量获取目录阶梯价（catalogTierMapper.selectByCatalogIds）
3. 循环处理每个 item：
   a. 校验 catalog 状态=1（已上架）
   b. 校验 quantity >= catalog.minOrderQty
   c. PriceTierCalculator.calcPrice(tiers, catalog.basePrice, quantity) → actualPrice
   d. subtotal = actualPrice × quantity
4. 生成 orderNo（OrderNoGenerator.genOrderNo() → "B2B" + yyyyMMdd + 6位序列）
5. 保存 StoreOrder（expiredTime = now + B2bConstants.ORDER_EXPIRE_HOURS * 3600000）
6. 保存 StoreOrderItem 列表
7. 锁定供应商库存（按 catalog.preferredQuoteId → quote.supplierId/productId）
   - 使用 Redisson 分布式锁：B2bConstants.STOCK_LOCK_KEY_PREFIX + supplierId + ":" + productId
   - 锁定失败只 WARN，不抛异常（允许下单，集采阶段再确认库存）
8. 创建 Payment 记录（status=0 待支付）
9. 返回 StoreOrderDetailVO
```

**cancel() 业务流程**：

```
1. 校验 order.status == 0（待支付）
2. 查询 orderItems → 逐个解锁供应商库存（stockService.unlockStock）
3. 更新 order：status=6, cancelReason, cancelTime
```

**confirmReceive() 业务流程**：

```
1. 根据 deliveryId 获取 CmB2bDelivery（校验 status=1 已发货）
2. 更新 delivery：receivedQty, receiveRemark, status=2, receivedTime
3. 通过 selectByCollectiveItemIdAndStoreId 找到对应 orderItem
4. 更新 orderItem.receivedQty += delivery.receivedQty
5. 自动创建门店商品（storeProductMapper.selectByStoreIdAndCatalogId 查重）
6. 调用 storeStockService.addInbound 更新门店库存
7. 检查订单所有 item 是否全部收货：
   - 全部：order.status = 4（全部收货）
   - 部分：order.status = 5（部分收货结案）
// TODO Phase 6: settlementService.genSettlement(orderId)
```

#### 3B-4 Controller

| 路径前缀 | 端点 | 说明 |
|---------|------|------|
| `/b2b/store/order` | `POST /create` | 门店下单 |
| | `GET /list` | 门店订单列表（门店视角） |
| | `GET /detail/{id}` | 订单详情 |
| | `PUT /cancel/{id}` | 取消订单（仅待支付） |
| | `PUT /confirm-receive` | 确认收货 |
| | `GET /admin/list` | 管理员订单列表 |

#### 3B-5 VO 类

| 文件 | 说明 |
|------|------|
| `store/vo/StoreOrderCreateVO.java` | 下单请求：storeId, deliveryAddress(内嵌), remark, items(catalogId+quantity) |
| `store/vo/StoreOrderDetailVO.java` | 订单详情响应：含 items 列表和 paymentInfo |
| `store/vo/ConfirmReceiveVO.java` | 确认收货：deliveryId, receivedQty, receiveRemark |

---

## 数据库脚本

**脚本位置**：`cm-cloud-b2b/src/main/resources/db/b2b_init.sql`

- 包含全部 22 张表的 `CREATE TABLE IF NOT EXISTS` 语句
- 含 `INSERT IGNORE INTO cm_b2b_collective_trigger_config` 初始配置数据
- **执行方式**：见 `phase3-verification-notes.md` 第二节

**执行结果**（2026-05-24，已在生产 DB 执行成功）：

```
数据库: 183.201.222.122:13306/cm_tourism_business
状态: 22 张表全部创建成功
```

---

## 已修复的问题

### 问题 1：`@AutoLog` 导致 Shiro 异常

**现象**：所有带 `@AutoLog` 注解的接口返回 500，  
`UnavailableSecurityManagerException: No SecurityManager accessible`

**原因**：cm-cloud-b2b 排除了 Shiro 自动配置，`AutoLogAspect` 调用 `SecurityUtils.getSubject()` 失败。

**修复**：移除全部 B2B controller 中的 `@AutoLog` 注解及 import（共 8 个文件）。  
详见 `phase3-verification-notes.md` 第三节。

### 问题 2：数据库表不存在（连错了数据库）

**现象**：服务报 `Table 'cm_tourism_business.cm_b2b_supplier' doesn't exist`，
但 pymysql 连接 `183.201.231.23:8086` 显示所有表已存在。

**原因**：DDL 执行在 Nacos 服务器的 MySQL（`:8086`），而应用连接的是独立的业务数据库（`183.201.222.122:13306`）。

**修复**：重新连接正确的业务数据库执行 DDL 脚本，22 张表全部创建成功。

---

## 编译信息

```
[INFO] BUILD SUCCESS
[INFO] Total time: 约 2m 20s
[INFO] Sources compiled: 81 source files
[INFO] JAR: cm-cloud-b2b/target/cm-cloud-b2b-3.7.0.jar (约 140MB)
```

**构建环境**：

```bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home
mvn clean package -pl cm-cloud-b2b -am -DskipTests -P dev
```

---

## API 验证进度（截至 2026-05-24）

| 步骤 | 端点 | 状态 | 备注 |
|------|------|------|------|
| 1 | `POST /b2b/supplier/apply` | ✅ | 返回 id + 待审核 |
| 2 | `PUT /b2b/supplier/review` | ✅ | 生成 loginAccount + 初始密码 |
| 3 | `POST /b2b/supplier/product/add` | ✅ | 添加成功 |
| 4 | `POST /b2b/supplier/quote/submit` | ✅ | 两阶梯报价提交成功 |
| 5 | `PUT /b2b/supplier/quote/review` | ✅ | 报价审核通过 |
| 6 | `POST /b2b/catalog/add` | ✅ | 目录商品添加成功 |
| 7 | `PUT /b2b/catalog/shelf/{id}` | ✅ | 商品上架 |
| 8 | `POST /b2b/store/apply` | 🔄 进行中 | 会话中断，待续 |
| 9 | `PUT /b2b/store/review` | ⏳ 待执行 | |
| 10 | `POST /b2b/store/order/create` | ⏳ 待执行 | |
| 11 | `PUT /b2b/store/order/cancel/{id}` | ⏳ 待执行 | 验证库存解锁 |
| 12 | `PUT /b2b/store/order/confirm-receive` | ⏳ 待执行 | 验证门店入库 |

---

## 业务流

### 流程1：门店准入流（Phase 3A）

```
门店申请 → 平台审核 → 审核通过/拒绝 → （通过后）门店获得账号
```

| 步骤 | 操作方 | 动作 | 结果 |
|------|--------|------|------|
| 1 | 门店 | `POST /b2b/store/apply` 提交申请 | `cm_b2b_store` 写入，`status=0`（待审） |
| 2 | 平台管理员 | `PUT /b2b/store/review` 审核（通过/拒绝） | status → 1（通过）或 2（拒绝） |
| 3 | 系统 | 审核通过时自动生成账号 | `loginAccount = store_yyyyMMddNNNN`，初始密码 `Cm@123456` |
| 4 | 管理员 | `PUT /b2b/store/status` 停用 | status → 3（停用） |

---

### 流程2：门店订单完整生命周期（Phase 3B）

```
门店下单 → 待支付 → [支付 Phase4] → 集采匹配 [Phase5] → 发货 → 确认收货 → [结算 Phase6]
                ↘ 取消（仅待支付可取消）
```

| 步骤 | 操作方 | 动作 | 订单状态变化 |
|------|--------|------|-------------|
| 1 | 门店 | `POST /b2b/store/order/create` 下单 | → `status=0`（待支付） |
| 1a | 系统 | 按数量阶梯计算 `actualPrice`，锁定供应商库存 `locked_qty +` | — |
| 1b | 系统 | 创建 `cm_b2b_payment` 记录（status=0 待支付） | — |
| 2a | 门店 | `PUT /cancel/{id}` 取消（仅 status=0 可取消） | → `status=6`（已取消），同步解锁 `locked_qty -` |
| 2b | 门店/系统 | 完成支付（Phase 4 实现） | → `status=1`（待集采） |
| 3 | 系统 | 集采匹配（Phase 5 实现） | → `status=2`（集采中） |
| 4 | 供应商 | 发货（Phase 5 实现） | → `status=3`（发货中），写 `cm_b2b_delivery` |
| 5 | 门店 | `PUT /confirm-receive` 确认收货 | → `status=4`（全收）或 `status=5`（部分收货） |
| 5a | 系统 | 自动更新门店库存，创建 `cm_b2b_store_product` | — |
| 6 | 系统 | 结算（Phase 6 实现，TODO 占位） | → `status=8`（已结算） |

---

## 数据流

### 数据流1：下单时的数据写入链

```
[请求] StoreOrderCreateVO
  │
  ├─ 读: cm_b2b_store                  (校验 status=1)
  ├─ 读: cm_b2b_platform_catalog        (校验 status=1，取 basePrice/minOrderQty)
  ├─ 读: cm_b2b_platform_catalog_tier   (PriceTierCalculator 计算 actualPrice)
  │
  ├─ 写: cm_b2b_store_order             ← 订单主记录
  ├─ 写: cm_b2b_store_order_item × N    ← 每个商品一条明细（含价格快照）
  │
  ├─ 读: cm_b2b_supplier_quote          (取 supplierId/productId 用于锁库存)
  ├─ 写: cm_b2b_supplier_stock          ← locked_qty += quantity（Redisson 分布式锁保护）
  │
  └─ 写: cm_b2b_payment                 ← 支付记录（status=0 待支付）
```

### 数据流2：取消订单时的数据变更链

```
[请求] PUT /cancel/{orderId}
  │
  ├─ 读: cm_b2b_store_order             (校验 status=0)
  ├─ 读: cm_b2b_store_order_item        (取所有明细)
  │    └─ 遍历每个 item:
  │        ├─ 读: cm_b2b_supplier_quote  (取 supplierId/productId)
  │        └─ 写: cm_b2b_supplier_stock  ← locked_qty -= item.quantity（解锁）
  │
  └─ 写: cm_b2b_store_order             ← status=6, cancelReason, cancelTime
```

### 数据流3：确认收货时的数据写入链

```
[请求] ConfirmReceiveVO (deliveryId, receivedQty)
  │
  ├─ 读: cm_b2b_delivery                (校验 status=1 已发货)
  ├─ 写: cm_b2b_delivery                ← status=2, receivedQty, receivedTime
  │
  ├─ 读: cm_b2b_store_order_item        (JOIN cm_b2b_store_order，按 collectiveItemId+storeId 匹配)
  ├─ 写: cm_b2b_store_order_item        ← receivedQty += delivery.receivedQty
  │
  ├─ 读: cm_b2b_store_product           (按 storeId+catalogId 查重)
  ├─ 写: cm_b2b_store_product           ← 首次收货时自动创建
  ├─ 写: cm_b2b_store_stock             ← availableQty += receivedQty, lastInTime 更新
  │
  └─ 写: cm_b2b_store_order             ← status=4（全收）或 status=5（部分收货）
       └─ [TODO Phase 6] settlementService.genSettlement(orderId)
```

### 数据流4：跨模块依赖关系总览

```
Phase 1（供应商）            Phase 2（目录）              Phase 3（门店订单）
─────────────────────────────────────────────────────────────────────────────
cm_b2b_supplier          cm_b2b_supplier_quote ──────→ cm_b2b_store_order_item
cm_b2b_supplier_product  cm_b2b_platform_catalog         (preferredQuoteId 引用)
cm_b2b_supplier_stock ◄─────────────────────────────── create()  locked_qty +
  (locked_qty)                                           cancel()  locked_qty -

                         cm_b2b_platform_catalog_tier
                           (PriceTierCalculator)    ───→ actualPrice 写入 order_item

                                                    ───→ cm_b2b_store_stock
                                                          (收货后门店库存)
                                                    ───→ cm_b2b_store_product
                                                          (收货后自动创建)
```

---

## 关键设计决策

| 决策点 | 方案 | 原因 |
|--------|------|------|
| 价格快照 | 下单时将 `catalogPrice` 和 `actualPrice` 写入 order_item | 防止目录价后续变动影响历史订单 |
| 库存锁定 | 下单时锁 `supplier_stock.locked_qty`，失败只 WARN 不抛异常 | 供应商库存允许超卖，集采阶段再最终确认 |
| 分布式锁 | Redisson，key = `B2B:STOCK:<supplierId>:<productId>` | 防止并发下单时 locked_qty 脏写 |
| collectiveItemId | 下单时为 null，Phase 5 集采匹配后回写 | 解耦订单与集采，订单先行创建 |
| 门店商品自动创建 | 首次收货时自动 insert `cm_b2b_store_product` | 无需门店手动维护商品档案 |
| 订单过期时间 | `expiredTime = now + ORDER_EXPIRE_HOURS × 3600000` | 待支付超时取消由 Phase 4 定时任务处理 |

---

## 依赖关系与后续 Phase

| Phase | 依赖本 Phase 的内容 | 说明 |
|-------|-------------------|------|
| Phase 4（支付） | `CmB2bPayment` 实体 | 已在本 Phase 创建，支付服务实现在 Phase 4 |
| Phase 5（集采+发货） | `CmB2bDelivery` 实体、`confirmReceive` | delivery 实体已存根，完整发货流程在 Phase 5 |
| Phase 6（结算） | `confirmReceive` 中的 `// TODO Phase 6` 标记 | `settlementService.genSettlement` 占位 |

---

## 文件清单（Phase 3 新增）

### 实体（6个）
```
b2b/store/entity/CmB2bStore.java
b2b/store/entity/CmB2bStoreProduct.java
b2b/store/entity/CmB2bStoreStock.java
b2b/store/entity/CmB2bStoreOrder.java
b2b/store/entity/CmB2bStoreOrderItem.java
b2b/payment/entity/CmB2bPayment.java
b2b/collective/entity/CmB2bDelivery.java  ← Phase 5 存根
```

### Mapper（6个）
```
b2b/store/mapper/CmB2bStoreMapper.java
b2b/store/mapper/CmB2bStoreProductMapper.java
b2b/store/mapper/CmB2bStoreStockMapper.java
b2b/store/mapper/CmB2bStoreOrderMapper.java
b2b/store/mapper/CmB2bStoreOrderItemMapper.java
b2b/payment/mapper/CmB2bPaymentMapper.java
b2b/collective/mapper/CmB2bDeliveryMapper.java
```

### Mapper XML（7个）
```
resources/mapper/store/CmB2bStoreMapper.xml
resources/mapper/store/CmB2bStoreProductMapper.xml
resources/mapper/store/CmB2bStoreStockMapper.xml
resources/mapper/store/CmB2bStoreOrderMapper.xml
resources/mapper/store/CmB2bStoreOrderItemMapper.xml
resources/mapper/payment/CmB2bPaymentMapper.xml
resources/mapper/collective/CmB2bDeliveryMapper.xml
```

### Service / Impl（8个）
```
b2b/store/service/ICmB2bStoreService.java
b2b/store/service/impl/CmB2bStoreServiceImpl.java
b2b/store/service/ICmB2bStoreProductService.java
b2b/store/service/impl/CmB2bStoreProductServiceImpl.java
b2b/store/service/ICmB2bStoreStockService.java
b2b/store/service/impl/CmB2bStoreStockServiceImpl.java
b2b/store/service/ICmB2bStoreOrderService.java
b2b/store/service/impl/CmB2bStoreOrderServiceImpl.java
```

### Controller（2个）
```
b2b/store/controller/CmB2bStoreController.java
b2b/store/controller/CmB2bStoreOrderController.java
```

### VO（5个）
```
b2b/store/vo/StoreApplyVO.java
b2b/store/vo/StoreReviewVO.java
b2b/store/vo/StoreOrderCreateVO.java
b2b/store/vo/StoreOrderDetailVO.java
b2b/store/vo/ConfirmReceiveVO.java
```

### 数据库脚本（1个）
```
resources/db/b2b_init.sql  ← 22张表 + 初始数据，513行
```
