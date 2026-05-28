# 后端待实现接口清单

**记录日期**：2026-05-25  
**说明**：以下接口前端已有调用函数，但后端尚未实现，当前强制走 mock。  
按模块分组，每条包含建议的 HTTP 方法、路径、入参、出参，供后续开发参考。

---

## 一、管理端（Admin）

### 1. 供应商申请详情

| 项 | 内容 |
|---|---|
| **接口** | `GET /b2b/supplier/{id}` |
| **说明** | 根据 id 查询单条供应商申请详情（审核时展开查看） |
| **入参** | 路径参数 `id: String` |
| **出参** | `Result<CmB2bSupplier>` |
| **前端调用** | `api/admin/index.ts` → `getSupplierApplyApi(id)` |
| **Controller** | 建议加在 `CmB2bSupplierController` |

---

### 2. 报价批量审核

| 项 | 内容 |
|---|---|
| **接口** | `PUT /b2b/supplier/quote/batch-review` |
| **说明** | 批量通过多条报价，避免逐条调用 `/review` |
| **入参** | `{ ids: String[], status: Integer, reviewRemark: String }` |
| **出参** | `Result<String>` |
| **前端调用** | `api/admin/index.ts` → `batchApproveQuotesApi(ids)` |
| **Controller** | 建议加在 `CmB2bSupplierQuoteController` |

---

### 3. 拒付操作

| 项 | 内容 |
|---|---|
| **接口** | `PUT /b2b/payment/manual/reject` |
| **说明** | 管理员手动拒绝线下付款凭证 |
| **入参** | `{ id: String, reason: String }` |
| **出参** | `Result<String>` |
| **前端调用** | `api/admin/operations.ts` → `rejectPaymentApi(id, reason)` |
| **Controller** | 建议加在 `CmB2bPaymentController` |

---

## 二、供应商端（Supplier）

### 4. 商品上下架

| 项 | 内容 |
|---|---|
| **接口** | `PUT /b2b/supplier/product/shelf/{id}` |
| **说明** | 切换供应商自营商品上架 / 下架状态 |
| **入参** | 路径参数 `id: String`；Body `{ status: Integer }` （1=上架 0=下架） |
| **出参** | `Result<String>` |
| **前端调用** | `api/supplier/quote.ts` → `toggleSupplierProductShelfApi(id, status)` |
| **Controller** | 建议加在 `CmB2bSupplierProductController` |

---

### 5. 报价更新（草稿修改）

| 项 | 内容 |
|---|---|
| **接口** | `PUT /b2b/supplier/quote/update` |
| **说明** | 供应商修改已提交但未审核的报价（价格、数量、备注等） |
| **入参** | `{ id: String, unitPrice: BigDecimal, minOrderQty: Integer, remark: String, ... }` |
| **出参** | `Result<String>` |
| **前端调用** | `api/supplier/quote.ts` → `updateSupplierQuoteApi(id, patch)` |
| **备注** | 当前只能撤回后重新 submit，体验较差 |
| **Controller** | 建议加在 `CmB2bSupplierQuoteController` |

---

### 6. 报价重新提交

| 项 | 内容 |
|---|---|
| **接口** | `PUT /b2b/supplier/quote/resubmit/{id}` |
| **说明** | 将已撤回（WITHDRAWN）的报价重新提交审核，无需重填全量字段 |
| **入参** | 路径参数 `id: String` |
| **出参** | `Result<String>` |
| **前端调用** | `api/supplier/quote.ts` → `resubmitSupplierQuoteApi(id)` |
| **Controller** | 建议加在 `CmB2bSupplierQuoteController` |

---

### 7. 拒绝集采单

| 项 | 内容 |
|---|---|
| **接口** | `PUT /b2b/collective/supplier/reject/{id}` |
| **说明** | 供应商拒绝接收某条集采单（如无法供货），平台重新分配 |
| **入参** | 路径参数 `id: String`；Body `{ reason: String }` |
| **出参** | `Result<String>` |
| **前端调用** | `api/supplier/order.ts` → `rejectSupplierOrderApi(id, reason)` |
| **Controller** | 建议加在 `CmB2bCollectiveOrderController` |

---

### 8. 供应商订单汇总（工作台看板）

| 项 | 内容 |
|---|---|
| **接口** | `GET /b2b/collective/supplier/summary` |
| **说明** | 返回供应商维度的订单状态统计（待确认数、已发货数、待结算金额等） |
| **入参** | `supplierId: String`（QueryString） |
| **出参** | `Result<SupplierOrderSummaryVO>` |
| **前端调用** | `api/supplier/order.ts` → `getSupplierOrderSummaryApi(supplierId)` |
| **Controller** | 建议加在 `CmB2bCollectiveOrderController` |

---

### 9. 供应商库存汇总

| 项 | 内容 |
|---|---|
| **接口** | `GET /b2b/stock/supplier/summary` |
| **说明** | 返回供应商维度的库存统计（SKU 数、预警品数、总在库量等） |
| **入参** | `supplierId: String`（QueryString） |
| **出参** | `Result<SupplierStockSummaryVO>` |
| **前端调用** | `api/supplier/inventory.ts` → `getSupplierStockSummaryApi(supplierId)` |
| **Controller** | 建议加在 `CmB2bStockController` |

---

### 10. 供应商结算确认

| 项 | 内容 |
|---|---|
| **接口** | `PUT /b2b/settlement/supplier/confirm/{id}` |
| **说明** | 供应商对结算单进行确认（核对金额后确认无误） |
| **入参** | 路径参数 `id: String` |
| **出参** | `Result<String>` |
| **前端调用** | `api/supplier/inventory.ts` → `confirmSupplierSettlementApi(id)` |
| **Controller** | 建议加在 `CmB2bSettlementController` |

---

### 11. 供应商结算汇总

| 项 | 内容 |
|---|---|
| **接口** | `GET /b2b/settlement/supplier/summary` |
| **说明** | 返回供应商维度的结算统计（待结算金额、已结算金额等） |
| **入参** | `supplierId: String`（QueryString） |
| **出参** | `Result<SupplierSettlementSummaryVO>` |
| **前端调用** | `api/supplier/inventory.ts` → `getSupplierSettlementSummaryApi(supplierId)` |
| **Controller** | 建议加在 `CmB2bSettlementController` |

---

### 12. 供应商企业资料查询

| 项 | 内容 |
|---|---|
| **接口** | `GET /b2b/supplier/profile` |
| **说明** | 供应商查看自身企业资料（营业执照、联系人、银行账号等） |
| **入参** | `supplierId: String`（QueryString） |
| **出参** | `Result<SupplierProfileVO>` |
| **前端调用** | `api/supplier/inventory.ts` → `getSupplierProfileApi(supplierId)` |
| **Controller** | 建议加在 `CmB2bSupplierController` |

---

### 13. 供应商企业资料更新

| 项 | 内容 |
|---|---|
| **接口** | `PUT /b2b/supplier/profile` |
| **说明** | 供应商更新自身企业资料 |
| **入参** | `SupplierProfileVO`（RequestBody） |
| **出参** | `Result<String>` |
| **前端调用** | `api/supplier/inventory.ts` → `updateSupplierProfileApi(patch)` |
| **Controller** | 建议加在 `CmB2bSupplierController` |

---

### 14. 更新物流信息

| 项 | 内容 |
|---|---|
| **接口** | `PUT /b2b/delivery/tracking/{id}` |
| **说明** | 发货后补录或修改物流公司和快递单号 |
| **入参** | 路径参数 `id: String`；Body `{ carrier: String, trackingNo: String }` |
| **出参** | `Result<String>` |
| **前端调用** | `api/supplier/shipment.ts` → `updateTrackingApi(id, carrier, trackingNo)` |
| **Controller** | 建议加在 `CmB2bDeliveryController` |

---

### 15. 发货汇总

| 项 | 内容 |
|---|---|
| **接口** | `GET /b2b/delivery/supplier/summary` |
| **说明** | 返回供应商维度的发货统计（待发货数、已发货数、异常数等） |
| **入参** | `supplierId: String`（QueryString） |
| **出参** | `Result<ShipmentSummaryVO>` |
| **前端调用** | `api/supplier/shipment.ts` → `getShipmentSummaryApi(supplierId)` |
| **Controller** | 建议加在 `CmB2bDeliveryController` |

---

## 三、门店端（Store）

### 16. 门店工作台汇总

| 项 | 内容 |
|---|---|
| **接口** | `GET /b2b/store/workbench/summary` |
| **说明** | 返回门店维度的工作台统计（待付款数、待收货数、本月采购金额等） |
| **入参** | `storeId: String`（QueryString） |
| **出参** | `Result<StoreWorkbenchSummaryVO>` |
| **前端调用** | `api/store/order.ts` → `getStoreWorkbenchSummaryApi(storeId)` |
| **Controller** | 建议加在 `CmB2bStoreOrderController` |

---

### 17. 热门目录

| 项 | 内容 |
|---|---|
| **接口** | `GET /b2b/catalog/hot` |
| **说明** | 返回采购量 Top N 的平台目录商品，用于门店首页推荐 |
| **入参** | `limit: Integer`（QueryString，默认 8） |
| **出参** | `Result<List<CatalogStoreVO>>` |
| **前端调用** | `api/store/catalog.ts` → `listHotCatalogApi(limit)` |
| **Controller** | 建议加在 `CmB2bPlatformCatalogController` |

---

### 18. 扣减目录库存

| 项 | 内容 |
|---|---|
| **接口** | `POST /b2b/catalog/reduce-stock` |
| **说明** | 门店下单时预扣平台目录库存（或由集采单触发，视业务流程确定） |
| **入参** | `{ updates: [{ catalogId: String, qty: Integer }] }` |
| **出参** | `Result<String>` |
| **前端调用** | `api/store/catalog.ts` → `reduceCatalogStockApi(updates)` |
| **备注** | 若库存由集采单自动扣减，此接口可不实现 |
| **Controller** | 建议加在 `CmB2bPlatformCatalogController` |

---

### 19. 门店支付列表

| 项 | 内容 |
|---|---|
| **接口** | `GET /b2b/payment/store/list` |
| **说明** | 门店查询自身的支付记录列表（分页，可按状态/时间过滤） |
| **入参** | `storeId: String, status: Integer, pageNo: Integer, pageSize: Integer`（QueryString） |
| **出参** | `Result<IPage<CmB2bPayment>>` |
| **前端调用** | `api/store/payment.ts` → `listStorePaymentsApi(params)` |
| **Controller** | 建议加在 `CmB2bPaymentController` |

---

## 四、优先级建议

| 优先级 | 接口 | 理由 |
|---|---|---|
| P0（联调必需） | #1 供应商申请详情 | 审核流程的核心，无此接口审核页无法展开 |
| P0（联调必需） | #3 拒付操作 | 支付审核闭环 |
| P0（联调必需） | #7 拒绝集采单 | 订单流转闭环 |
| P1（核心体验） | #4 商品上下架 | 供应商商品管理基础操作 |
| P1（核心体验） | #14 更新物流信息 | 发货后补录单号，物流跟踪依赖 |
| P1（核心体验） | #16 门店工作台汇总 | 门店首页数据，无数据页面空白 |
| P1（核心体验） | #19 门店支付列表 | 门店付款管理核心列表 |
| P2（完善体验） | #5 报价更新 / #6 报价重提 | 现有撤回+重提流程可替代 |
| P2（完善体验） | #8–#11 各汇总接口 | 看板数据，mock 可暂时替代 |
| P3（可延后） | #12 #13 企业资料 | 入驻时已采集，修改场景频率低 |
| P3（可延后） | #17 热门目录 / #18 扣库存 | 视业务流程是否需要 |
