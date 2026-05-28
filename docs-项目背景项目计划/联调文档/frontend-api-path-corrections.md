# 前端 API 路径修正记录

**记录日期**：2026-05-25  
**背景**：前后端联调阶段发现前端 API 文件中的路径与后端实际路由不一致，本次统一对齐。

---

## 一、修正原则

1. **去掉 `/admin/` 中间层**：前端原路径形如 `/b2b/admin/supplier-apply/list`，后端实际路由无此层级，均以 `/b2b/<resource>/` 开头。
2. **列表查询改 GET**：前端大量使用 `POST + data`，后端实际为 `GET + params`（QueryString 分页过滤）。
3. **状态变更改 PUT**：审核、确认、取消等操作后端使用 `PUT`，前端原用 `POST`。
4. **路径参数改模板字符串**：后端使用 `@PathVariable`（如 `/detail/{id}`），前端改用模板字符串而非 query 传 id。
5. **无后端对应的接口保留 mock**：部分功能（汇总看板、热门目录、企业资料等）后端尚未实现，函数保留但强制走 mock，并加注释说明原因。

---

## 二、后端实际路由速查

| Controller | 前缀 | 主要端点 |
|---|---|---|
| `CmB2bSupplierController` | `/b2b/supplier` | `/list` `/review` |
| `CmB2bStoreController` | `/b2b/store` | `/list` `/review` `/stock/list` `/product/list` |
| `CmB2bSupplierQuoteController` | `/b2b/supplier/quote` | `/list` `/submit` `/review` `/withdraw/{id}` |
| `CmB2bSupplierProductController` | `/b2b/supplier/product` | `/list` `/add` `/edit` `/{id}` |
| `CmB2bSupplierWarehouseController` | `/b2b/supplier/warehouse` | `/list` `/add` `/edit` `/{id}` |
| `CmB2bPlatformCatalogController` | `/b2b/catalog` | `/list` `/admin/list` `/detail/{id}` `/add` `/edit` `/shelf/{id}` |
| `CmB2bCollectiveOrderController` | `/b2b/collective` | `/pending-orders` `/trigger` `/list` `/detail/{id}` `/supplier/confirm/{id}` `/delivery/ship` `/config` |
| `CmB2bDeliveryController` | `/b2b/delivery` | `/list` `/detail/{id}` `/exception/{id}` |
| `CmB2bStockController` | `/b2b/stock` | `/supplier/list` `/replenish` `/alert-qty` `/log` |
| `CmB2bStoreOrderController` | `/b2b/store/order` | `/list` `/create` `/detail/{id}` `/cancel/{id}` `/confirm-receive` `/admin/list` |
| `CmB2bSettlementController` | `/b2b` | `/settlement/store/list` `/settlement/supplier/list` `/settlement/supplier/pay/{id}` `/profit/list` `/profit/summary` |
| `CmB2bPaymentController` | `/b2b/payment` | `/create` `/manual/confirm` `/query/{orderNo}` `/pending/list` |

---

## 三、逐文件修改明细

### `api/admin/index.ts`

| 函数 | 原路径 / 方法 | 修正后路径 / 方法 |
|---|---|---|
| `listSupplierApplyApi` | POST `/b2b/admin/supplier-apply/list` | GET `/b2b/supplier/list` |
| `getSupplierApplyApi` | GET `/b2b/admin/supplier-apply/{id}` | GET `/b2b/supplier/{id}` |
| `approveSupplierApplyApi` | POST `/b2b/admin/supplier-apply/approve` | PUT `/b2b/supplier/review` `{status:1}` |
| `rejectSupplierApplyApi` | POST `/b2b/admin/supplier-apply/reject` | PUT `/b2b/supplier/review` `{status:2, reviewRemark}` |
| `listStoreApplyApi` | POST `/b2b/admin/store-apply/list` | GET `/b2b/store/list` |
| `getStoreApplyApi` | — | 保留 mock（无独立详情接口） |
| `approveStoreApplyApi` | POST `/b2b/admin/store-apply/approve` | PUT `/b2b/store/review` `{status:1}` |
| `rejectStoreApplyApi` | POST `/b2b/admin/store-apply/reject` | PUT `/b2b/store/review` `{status:2, reviewRemark}` |
| `listQuotesApi` | POST `/b2b/admin/quotes/list` | GET `/b2b/supplier/quote/list` |
| `approveQuoteApi` | POST `/b2b/admin/quotes/approve` | PUT `/b2b/supplier/quote/review` `{status:1}` |
| `batchApproveQuotesApi` | — | 保留 mock（无批量接口） |
| `rejectQuoteApi` | POST `/b2b/admin/quotes/reject` | PUT `/b2b/supplier/quote/review` `{status:2, reviewRemark}` |
| `listCatalogsApi` | POST `/b2b/admin/catalog/list` | GET `/b2b/catalog/admin/list` |
| `updateCatalogApi` | POST `/b2b/admin/catalog/update` | PUT `/b2b/catalog/edit` |
| `toggleShelfApi` | POST `/b2b/admin/catalog/toggle-shelf` | PUT `/b2b/catalog/shelf/{id}` |

---

### `api/admin/fulfillment.ts`

| 函数 | 原路径 / 方法 | 修正后路径 / 方法 |
|---|---|---|
| `listPendingCollectiveApi` | GET `/b2b/admin/collective/pending` | GET `/b2b/collective/pending-orders` |
| `triggerCollectiveApi` | POST `/b2b/admin/collective/trigger` | POST `/b2b/collective/trigger` |
| `listCollectiveOrdersApi` | POST `/b2b/admin/collective/orders` | GET `/b2b/collective/list` |
| `getCollectiveOrderApi` | GET `/b2b/admin/collective/orders/detail?id=` | GET `/b2b/collective/detail/{id}` |
| `getCollectiveConfigApi` | GET `/b2b/admin/collective/config` | GET `/b2b/collective/config` |
| `updateCollectiveConfigApi` | POST `/b2b/admin/collective/config/update` | PUT `/b2b/collective/config` |
| `listDeliveriesApi` | POST `/b2b/admin/deliveries/list` | GET `/b2b/delivery/list` |
| `handleDeliveryExceptionApi` | POST `/b2b/admin/deliveries/handle-exception` | PUT `/b2b/delivery/exception/{id}` |
| `listStoreSettlementsApi` | POST `/b2b/admin/settlements/stores` | GET `/b2b/settlement/store/list` |
| `listSupplierSettlementsApi` | POST `/b2b/admin/settlements/suppliers` | GET `/b2b/settlement/supplier/list` |
| `paySettlementApi` | POST `/b2b/admin/settlements/pay` | PUT `/b2b/settlement/supplier/pay/{id}` |
| `listProfitsApi` | POST `/b2b/admin/profits/list` | GET `/b2b/profit/list` |
| `getProfitSummaryApi` | GET `/b2b/admin/profits/summary` | GET `/b2b/profit/summary` |

---

### `api/admin/operations.ts`

| 函数 | 原路径 / 方法 | 修正后路径 / 方法 |
|---|---|---|
| `listStocksApi` | POST `/b2b/admin/stocks/list` | GET `/b2b/stock/supplier/list` |
| `updateStockThresholdApi` | POST `/b2b/admin/stocks/update-threshold` | PUT `/b2b/stock/alert-qty` `{id, alertQty}` |
| `listStoreOrdersApi` | POST `/b2b/admin/store-orders/list` | GET `/b2b/store/order/admin/list` |
| `getStoreOrderApi` | GET `/b2b/admin/store-orders/detail?id=` | GET `/b2b/store/order/detail/{id}` |
| `cancelStoreOrderApi` | POST `/b2b/admin/store-orders/cancel` | PUT `/b2b/store/order/cancel/{id}` `{reason}` |
| `listPaymentsApi` | POST `/b2b/admin/payments/list` | GET `/b2b/payment/pending/list` |
| `confirmPaymentApi` | POST `/b2b/admin/payments/confirm` | PUT `/b2b/payment/manual/confirm` |
| `rejectPaymentApi` | — | 保留 mock（无拒付接口） |

---

### `api/supplier/quote.ts`

| 函数 | 原路径 / 方法 | 修正后路径 / 方法 |
|---|---|---|
| `listSupplierProductsApi` | POST `/b2b/supplier/products/list` | GET `/b2b/supplier/product/list` |
| `saveSupplierProductApi` | POST `/b2b/supplier/products/save` | 有 id → PUT `/b2b/supplier/product/edit`；无 id → POST `/b2b/supplier/product/add` |
| `toggleSupplierProductShelfApi` | — | 保留 mock（无上下架接口） |
| `listSupplierQuotesApi` | POST `/b2b/supplier/quotes/list` | GET `/b2b/supplier/quote/list` |
| `createSupplierQuoteApi` | POST `/b2b/supplier/quotes/create` | POST `/b2b/supplier/quote/submit` |
| `updateSupplierQuoteApi` | — | 保留 mock（需撤回后重提） |
| `offSupplierQuoteApi` | POST `/b2b/supplier/quotes/off` | PUT `/b2b/supplier/quote/withdraw/{id}` |
| `resubmitSupplierQuoteApi` | — | 保留 mock（无独立重提接口） |

---

### `api/supplier/order.ts`

| 函数 | 原路径 / 方法 | 修正后路径 / 方法 |
|---|---|---|
| `listSupplierOrdersApi` | POST `/b2b/supplier/orders/list` | GET `/b2b/collective/list` |
| `getSupplierOrderApi` | GET `/b2b/supplier/orders/detail?id=` | GET `/b2b/collective/detail/{id}` |
| `confirmSupplierOrderApi` | POST `/b2b/supplier/orders/confirm` | PUT `/b2b/collective/supplier/confirm/{id}` |
| `rejectSupplierOrderApi` | — | 保留 mock（无拒绝集采单接口） |
| `shipSupplierOrderApi` | POST `/b2b/supplier/orders/ship` | POST `/b2b/collective/delivery/ship` |
| `getSupplierOrderSummaryApi` | — | 保留 mock（无汇总接口） |

---

### `api/supplier/inventory.ts`

| 函数 | 原路径 / 方法 | 修正后路径 / 方法 |
|---|---|---|
| `listSupplierStocksApi` | POST `/b2b/supplier/stocks/list` | GET `/b2b/stock/supplier/list` |
| `updateSupplierStockQtyApi` | POST `/b2b/supplier/stocks/update-qty` | POST `/b2b/stock/replenish` |
| `updateSupplierStockThresholdApi` | POST `/b2b/supplier/stocks/update-threshold` | PUT `/b2b/stock/alert-qty` `{id, alertQty}` |
| `getSupplierStockSummaryApi` | — | 保留 mock（无汇总接口） |
| `listSupplierSettlementsApi` | POST `/b2b/supplier/settlements/list` | GET `/b2b/settlement/supplier/list` |
| `confirmSupplierSettlementApi` | — | 保留 mock（结算确认为管理员操作） |
| `getSupplierSettlementSummaryApi` | — | 保留 mock（无汇总接口） |
| `getSupplierProfileApi` | — | 保留 mock（无企业资料接口） |
| `updateSupplierProfileApi` | — | 保留 mock（无企业资料接口） |

---

### `api/supplier/shipment.ts`

| 函数 | 原路径 / 方法 | 修正后路径 / 方法 |
|---|---|---|
| `listShipmentsApi` | POST `/b2b/supplier/shipments/list` | GET `/b2b/delivery/list` |
| `shipApi` | POST `/b2b/supplier/shipments/ship` | POST `/b2b/collective/delivery/ship` |
| `updateTrackingApi` | — | 保留 mock（无单独更新物流接口） |
| `getShipmentSummaryApi` | — | 保留 mock（无发货汇总接口） |

---

### `api/store/order.ts`

| 函数 | 原路径 / 方法 | 修正后路径 / 方法 |
|---|---|---|
| `listStoreOrdersApi` | POST `/b2b/store/orders/list` | GET `/b2b/store/order/list` |
| `getStoreOrderApi` | GET `/b2b/store/orders/get?id=` | GET `/b2b/store/order/detail/{id}` |
| `createStoreOrderApi` | POST `/b2b/store/orders/create` | POST `/b2b/store/order/create` |
| `cancelStoreOrderApi` | POST `/b2b/store/orders/cancel` | PUT `/b2b/store/order/cancel/{id}` `{reason}` |
| `confirmReceiveApi` | POST `/b2b/store/orders/confirm-receive` | PUT `/b2b/store/order/confirm-receive` |
| `getStoreWorkbenchSummaryApi` | — | 保留 mock（无工作台汇总接口） |

---

### `api/store/catalog.ts`

| 函数 | 原路径 / 方法 | 修正后路径 / 方法 |
|---|---|---|
| `listStoreCatalogApi` | POST `/b2b/store/catalog/list` | GET `/b2b/catalog/list` |
| `getStoreCatalogItemApi` | GET `/b2b/store/catalog/get?id=` | GET `/b2b/catalog/detail/{id}` |
| `listHotCatalogApi` | — | 保留 mock（无热门目录接口） |
| `reduceCatalogStockApi` | — | 保留 mock（库存由集采单触发，无直扣接口） |

---

### `api/store/payment.ts`

| 函数 | 原路径 / 方法 | 修正后路径 / 方法 |
|---|---|---|
| `listStorePaymentsApi` | — | 保留 mock（无门店维度支付列表接口） |
| `getPaymentByOrderApi` | GET `/b2b/store/payments/get-by-order?orderId=` | GET `/b2b/payment/query/{orderNo}` |
| `submitPaymentApi` | POST `/b2b/store/payments/submit` | POST `/b2b/payment/create` |

---

## 四、保留 mock 的功能清单

以下功能后端暂未实现，函数强制走 mock，联调时无需调用后端：

| 功能 | 文件 | 说明 |
|---|---|---|
| 供应商详情获取 | `admin/index.ts` | 无独立详情接口 |
| 报价批量审核 | `admin/index.ts` | 无批量接口 |
| 拒付操作 | `admin/operations.ts` | 无拒付接口 |
| 商品上下架 | `supplier/quote.ts` | 无上下架独立接口 |
| 报价更新/重提 | `supplier/quote.ts` | 需撤回后重新 submit |
| 拒绝集采单 | `supplier/order.ts` | 无对应接口 |
| 供应商订单/库存/结算汇总 | `supplier/order.ts` / `inventory.ts` | 看板数据无接口 |
| 供应商企业资料 | `supplier/inventory.ts` | 无资料管理接口 |
| 结算供应商确认 | `supplier/inventory.ts` | 结算确认为管理员操作 |
| 更新物流信息 | `supplier/shipment.ts` | 无单独更新物流接口 |
| 发货汇总 | `supplier/shipment.ts` | 无发货汇总接口 |
| 工作台汇总 | `store/order.ts` | 无工作台汇总接口 |
| 热门目录 | `store/catalog.ts` | 无热门目录接口 |
| 直接扣库存 | `store/catalog.ts` | 库存由集采单触发 |
| 门店支付列表 | `store/payment.ts` | 无门店维度支付列表接口 |
