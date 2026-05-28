# Phase 5 交付文档 — 集采管理 + 发货收货

**交付日期**: 2026-05-25  
**状态**: ✅ 编译通过（109 个源文件）| ⏳ API 验证待执行  
**构建命令**: `export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home && mvn compile -pl cm-cloud-b2b -am -DskipTests`

---

## 交付范围

### 新增文件（18个）

#### 实体类（3个）

| 文件 | 表 |
|------|-----|
| `collective/entity/CmB2bCollectiveOrder.java` | `cm_b2b_collective_order` |
| `collective/entity/CmB2bCollectiveOrderItem.java` | `cm_b2b_collective_order_item` |
| `collective/entity/CmB2bCollectiveTriggerConfig.java` | `cm_b2b_collective_trigger_config` |

#### Mapper（3个接口 + 3个XML）

| 文件 | 自定义方法 |
|------|-----------|
| `CmB2bCollectiveOrderMapper.java` + `.xml` | `getPendingOrders`（聚合查询）、`selectActiveBySupplierAndCatalog`（幂等检查）|
| `CmB2bCollectiveOrderItemMapper.java` + `.xml` | `selectByCollectiveOrderId`、`selectByCollectiveOrderIds` |
| `CmB2bCollectiveTriggerConfigMapper.java` + `.xml` | BaseMapper 只 |

#### VO（5个）

| 文件 | 用途 |
|------|------|
| `collective/vo/PendingOrderGroupVO.java` | 待集采订单按商品聚合结果 |
| `collective/vo/TriggerVO.java` | 手动触发集采请求体 |
| `collective/vo/CollectiveDetailVO.java` | 集采单详情（含内部类 ItemVO、StoreBreakdownVO）|
| `collective/vo/SupplierConfirmVO.java` | 供应商接单请求体 |
| `collective/vo/ShipVO.java` | 录入发货请求体 |

#### Service（2个接口 + 2个实现）

| 文件 | 关键方法 |
|------|---------|
| `ICmB2bCollectiveOrderService.java` | getPendingOrders / trigger / hasActiveCollective / checkAndAutoTrigger / supplierConfirm / detail |
| `CmB2bCollectiveOrderServiceImpl.java` | 完整实现（见下方核心逻辑） |
| `ICmB2bDeliveryService.java` | ship / listByCollective / listByStore / detail / markException |
| `CmB2bDeliveryServiceImpl.java` | 完整实现 |

#### Controller（2个）

| 文件 | 路径 | 端点数 |
|------|------|--------|
| `CmB2bCollectiveOrderController.java` | `/b2b/collective` | 8 |
| `CmB2bDeliveryController.java` | `/b2b/delivery` | 3 |

#### Job（1个）

| 文件 | 描述 |
|------|------|
| `collective/job/CollectiveTriggerJob.java` | `@Scheduled(cron = "0 0 * * * ?")` 每小时整点检查触发 |

---

## 已修改文件（1个）

### ManualB2bPaymentServiceImpl.java（Phase 4 回调点补全）

补充了 `checkAndAutoTrigger` 调用：

```java
// manualConfirm 中：确认收款后，对每个 catalogId 检查集采触发条件
List<CmB2bStoreOrderItem> orderItems = storeOrderItemMapper.selectByOrderId(payment.getStoreOrderId());
orderItems.stream()
    .map(CmB2bStoreOrderItem::getCatalogId)
    .filter(...)
    .distinct()
    .forEach(catalogId -> collectiveOrderService.checkAndAutoTrigger(catalogId));
```

返回中 `collectiveTriggerChecked` 从 `false` 改为 `true`。

---

## Controller 端点

### CmB2bCollectiveOrderController `/b2b/collective`

| 方法 | 路径 | 说明 | 预期权限 |
|------|------|------|---------|
| GET | `/pending-orders` | 待集采订单聚合列表（按商品） | 管理员 |
| POST | `/trigger` | 手动触发集采 | 管理员 |
| GET | `/list` | 集采单分页列表 | 管理员 |
| GET | `/detail/{id}` | 集采单详情（?isAdmin=true 含门店明细）| 管理员/供应商 |
| PUT | `/supplier/confirm/{id}` | 供应商接单 | 供应商 |
| POST | `/delivery/ship` | 录入发货 | 供应商 |
| GET | `/config` | 查询触发配置 | 管理员 |
| PUT | `/config` | 更新触发配置 | 管理员 |

### CmB2bDeliveryController `/b2b/delivery`

| 方法 | 路径 | 说明 | 预期权限 |
|------|------|------|---------|
| GET | `/list` | 发货单列表（支持 collectiveOrderId/storeId/supplierId 过滤）| 管理员/供应商/门店 |
| GET | `/detail/{id}` | 发货单详情 | 管理员/供应商/门店 |
| PUT | `/exception/{id}` | 标记发货异常 | 管理员 |

---

## 核心业务逻辑

### trigger（集采触发）

```
BY_CATALOG 模式：查所有 catalog_id 匹配、未关联集采的 store_order_item
BY_ORDERS 模式：查指定 order_id 列表的 store_order_item

过滤：父订单 orderStatus=1（已支付待集采）

按 catalogId 分组，每组：
1. 获取 quoteId（vo.supplierQuoteId 优先，否则 catalog.preferredQuoteId）
2. 验证 quote.status=1（未生效则 log.warn 跳过此组）
3. 幂等检查：hasActiveCollective(supplierId, catalogId) → 已有则跳过
4. 汇总 totalQty，计算阶梯价 PriceTierCalculator.calcPrice(quoteTiers, ...)
5. 保存 CmB2bCollectiveOrder（status=0）
6. 保存 CmB2bCollectiveOrderItem（含 quoteId 快照）
7. 回填所有相关 store_order_item.collective_item_id
8. 批量更新 store_order.orderStatus=2（集采中）
```

### supplierConfirm（供应商接单）

```
1. 校验 collective_order.status=0
2. 更新 status=1，confirmTime，expectedDeliveryDate
3. 查 collective_order_item → 查各 store_order_item（按 collectiveItemId）
4. 按 storeOrderId 分组 → 得到 storeId + deliveryQty
5. 为每个门店创建 cm_b2b_delivery（status=0 待发货）
```

### ship（录入发货）

```
1. 校验 delivery.status=0
2. 更新 status=1，logisticsCompany，trackingNo，shippedTime
3. 调 stockService.deductStock（从锁定量扣减）
4. 更新 collective_order_item.delivered_qty += deliveryQty
5. 检查所有 item deliveredQty >= totalQty → status=3（完成），否则 status=2（发货中）
```

### checkAndAutoTrigger（自动触发检查）

```
1. 查 is_active=1 的触发配置（取第一条）
2. 查该 catalogId 所有 collectiveItemId=null 且父订单 status=1 的 item
3. 计算 totalQty 和最早支付时间
4. qty >= qtyThreshold → QTY_THRESHOLD 触发
   (now - earliest) >= timeThreshold_hours * 3600000 → TIME_THRESHOLD 触发
5. 调 trigger()，并回填正确 triggerType 到生成的集采单
```

---

## 编译信息

```
[INFO] Compiling 109 source files
[INFO] BUILD SUCCESS
```

**Phase 4 → Phase 5 新增**: 91 → 109 源文件（+18）

---

## API 验证命令（Step 16~21，接续 Phase 4 验证）

### Step 16：查询待集采订单

```bash
curl "http://localhost:7015/b2b/collective/pending-orders"
# 应看到下单的商品聚合信息，totalQty=20，storeCount=1
```

### Step 17：手动触发集采

```bash
curl -X POST "http://localhost:7015/b2b/collective/trigger" \
  -H "Content-Type: application/json" \
  -d '{"triggerMode":"BY_CATALOG","catalogId":"<CATALOG_ID>","remark":"手动触发测试"}'
# 返回生成的集采单列表，order_status=0
# 验证: SELECT order_status FROM cm_b2b_store_order WHERE id=? → 应为 2（集采中）
# 验证: SELECT collective_item_id FROM cm_b2b_store_order_item WHERE ... → 应不为 NULL
```

### Step 18：供应商接单

```bash
curl -X PUT "http://localhost:7015/b2b/collective/supplier/confirm/<COLLECTIVE_ID>" \
  -H "Content-Type: application/json" \
  -d '{"expectedDeliveryDate":"2026-06-01","remark":"明日发货"}'
# 验证: SELECT status FROM cm_b2b_collective_order WHERE id=? → 应为 1（已接单）
# 验证: SELECT COUNT(*) FROM cm_b2b_delivery WHERE collective_order_id=? → 应为 1（每门店一条）
```

### Step 19：录入发货

```bash
# 先查 delivery ID
# SELECT id FROM cm_b2b_delivery WHERE collective_order_id=?

curl -X POST "http://localhost:7015/b2b/collective/delivery/ship" \
  -H "Content-Type: application/json" \
  -d '{"deliveryId":"<DELIVERY_ID>","logisticsCompany":"顺丰","trackingNo":"SF1234567890","remark":"已发货"}'
# 验证: SELECT status FROM cm_b2b_delivery WHERE id=? → 应为 1（已发货）
```

### Step 20：验证库存扣减

```bash
curl "http://localhost:7015/b2b/stock/supplier/list?supplierId=<SUPPLIER_ID>"
# locked_qty 应减少 20（发货后从锁定量扣除）
```

### Step 21：门店确认收货

```bash
curl -X PUT "http://localhost:7015/b2b/store/order/confirm-receive" \
  -H "Content-Type: application/json" \
  -d '{"deliveryId":"<DELIVERY_ID>","receivedQty":20,"receiveRemark":"完好收货"}'
# 验证: SELECT order_status FROM cm_b2b_store_order WHERE id=? → 应为 5（已完成）
# 验证: SELECT * FROM cm_b2b_store_stock WHERE store_id=? → available_qty 应+20
```

---

## 已知注意点

| 事项 | 说明 |
|------|------|
| storeName 在 storeBreakdown | 暂用 storeId 代替，Phase 6 后可 Feign 调 system 服务获取店名 |
| checkAndAutoTrigger 事务 | 内部调用 trigger()，两者均有 @Transactional，Spring 默认同代理内调用不新开事务 |
| 定时任务调度 | @EnableScheduling 已在 B2bCloudApplication 注册，Job 自动启用 |

---

## 业务流（Business Flows）

### 流程 1：集采触发（三种入口）

```
入口 A：人工触发
  管理员 POST /b2b/collective/trigger
      └─→ trigger(TriggerVO)

入口 B：支付后自动触发
  管理员 PUT /b2b/payment/manual/confirm
      └─→ 订单状态改为 1（已支付待集采）
      └─→ 取出订单的所有 catalogId
      └─→ 每个 catalogId → checkAndAutoTrigger(catalogId)
              └─→ 判断是否达到阈值
              └─→ 达到 → trigger(TriggerVO)

入口 C：定时任务（每小时整点）
  CollectiveTriggerJob.execute()
      └─→ 查所有 collective_item_id=NULL 的待集采 item
      └─→ 提取 distinct catalogId
      └─→ 每个 catalogId → checkAndAutoTrigger(catalogId)
```

---

### 流程 2：trigger() 核心主流程

```
输入：TriggerVO(triggerMode, catalogId 或 orderIds)

Step 1 - 收集候选 item：
  BY_CATALOG → 查 store_order_item WHERE catalog_id=? AND collective_item_id IS NULL
  BY_ORDERS  → 查 store_order_item WHERE store_order_id IN(?) AND collective_item_id IS NULL
  过滤：父订单 order_status=1（已支付待集采）

Step 2 - 按 catalogId 分组

Step 3 - 每组独立处理（单组失败不影响其他组）：
  a. 获取 quoteId：优先 vo.supplierQuoteId，否则 catalog.preferredQuoteId
  b. 校验 quote.status=1（生效中），否则 log.warn 跳过
  c. 幂等检查：selectActiveBySupplierAndCatalog() → 已有未完成集采单则跳过
  d. totalQty = Σ item.quantity
  e. 用 PriceTierCalculator 按阶梯计算供应商单价
  f. 生成 CmB2bCollectiveOrder（status=0，触发类型）
  g. 生成 CmB2bCollectiveOrderItem（含 quoteId/unitPrice/totalQty 快照）

Step 4 - 回写状态：
  store_order_item.collective_item_id ← coItem.id
  store_order.order_status ← 2（集采中）
```

---

### 流程 3：供应商接单 → 自动生成发货单

```
供应商 PUT /b2b/collective/supplier/confirm/{id}

Step 1 - 校验：collective_order.status=0（待接单）
Step 2 - 更新集采单：status=1，confirmTime，expectedDeliveryDate
Step 3 - 生成发货单（按门店拆单）：
  查 collective_order_item
    └─→ 查关联 store_order_item（WHERE collective_item_id=?）
    └─→ 按 store_order_id 分组
    └─→ 查 store_order.store_id
    └─→ 每个门店创建一条 CmB2bDelivery（status=0 待发货，deliveryQty=该门店的量）
```

---

### 流程 4：录入发货 → 库存扣减

```
供应商 POST /b2b/collective/delivery/ship

Step 1 - 校验：delivery.status=0（待发货）
Step 2 - 更新发货单：status=1，logisticsCompany，trackingNo，shippedTime
Step 3 - 库存扣减：
  查 collective_order_item（通过 delivery.collectiveItemId）
  stockService.deductStock(supplierId, productId, deliveryQty, deliveryId)
  → locked_qty -= deliveryQty（已锁定的量正式扣除）
Step 4 - 更新集采明细：collective_order_item.delivered_qty += deliveryQty
Step 5 - 判断集采单状态：
  全部 item.deliveredQty >= totalQty → collective_order.status=3（已完成）
  否则 → status=2（发货中）
```

---

### 流程 5：门店确认收货（Phase 3 实现，Phase 5 的发货单触发）

```
门店 PUT /b2b/store/order/confirm-receive

Step 1 - 校验：delivery.status=1（已发货）
Step 2 - 更新发货单：status=2，receivedQty，receivedTime
Step 3 - 更新 store_order_item.received_qty += receivedQty
Step 4 - 写入/更新 cm_b2b_store_stock（门店库存 +receivedQty）
Step 5 - 检查订单是否全部收货：
  全部 → store_order.status=5（已完成）
  否则 → store_order.status=4（部分收货）
Step 6（Phase 6 补全）→ genSettlement()
```

---

## 数据流（Data Flows）

### 表间状态流转

```
【支付确认后】
cm_b2b_store_order.order_status:              0 → 1

【trigger()】
cm_b2b_store_order.order_status:              1 → 2
cm_b2b_store_order_item.collective_item_id:   NULL → coItem.id
cm_b2b_collective_order:                      新建 status=0
cm_b2b_collective_order_item:                 新建（快照价格/数量）

【supplierConfirm()】
cm_b2b_collective_order.status:               0 → 1
cm_b2b_delivery:                              新建（每门店一条，status=0）

【ship()】
cm_b2b_delivery.status:                       0 → 1
cm_b2b_supplier_stock.locked_qty:             -deliveryQty（DEDUCT）
cm_b2b_collective_order_item.delivered_qty:   +deliveryQty
cm_b2b_collective_order.status:               → 2 或 → 3

【confirmReceive()】
cm_b2b_delivery.status:                       1 → 2
cm_b2b_store_order_item.received_qty:         +receivedQty
cm_b2b_store_stock.available_qty:             +receivedQty（门店进货）
cm_b2b_store_order.status:                    → 4 或 → 5
```

### 供应商库存字段全生命周期

```
操作                    available_qty   locked_qty    说明
下单（lockStock）           -qty           +qty       Phase 3：占用可用库存
取消（unlockStock）          +qty           -qty       Phase 3：释放锁定
发货（deductStock）          不变            -qty       Phase 5：锁定量正式核销
收货写门店库存               ——              ——         写 cm_b2b_store_stock，不涉及 supplier_stock
```

### 核心跨表 FK：collective_item_id

```
cm_b2b_store_order_item.collective_item_id
         ↑ 下单时 NULL，trigger() 后回填
         |
cm_b2b_collective_order_item.id
         |
         ├─→ cm_b2b_delivery.collective_item_id
         |        └─→ confirmReceive 通过此找到对应门店订单
         |             （selectByCollectiveItemIdAndStoreId）
         |
         └─→ ship() 通过此找 supplierId/productId 执行库存扣减
```

> `collective_item_id` 是 Phase 5 全部跨表关联的"主轴"，在 trigger() 写入前所有查询都靠 catalogId，写入后改靠此 FK 定位。

### 触发配置表字段说明

| 字段 | 作用 |
|------|------|
| `qty_threshold` | 累计待集采数量 ≥ 此值时触发（QTY_THRESHOLD）|
| `time_threshold_hours` | 距首笔订单支付时间超过 N 小时时触发（TIME_THRESHOLD）|
| `is_active` | 1=启用；Job 和 checkAndAutoTrigger 均检查此字段 |

---

## 幂等与容错设计

| 场景 | 设计 |
|------|------|
| 同一 catalog 重复触发 | `selectActiveBySupplierAndCatalog()` 检查 status IN(0,1,2)，已有则跳过 |
| 报价过期 / 无报价 | `log.warn` 跳过当前 catalogId，不阻断其他组 |
| 库存扣减失败（发货） | try-catch + `log.warn`，不回滚发货记录（同 lockStock 设计一致）|
| 定时任务单组失败 | 每个 catalogId 独立 try-catch，一个失败不影响其他 |
| 支付回调触发异常 | `forEach` 内 try-catch，checkAndAutoTrigger 失败不回滚收款确认 |
