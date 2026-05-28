# B2B 展示名称统一填充服务交付文档

**交付日期**: 2026-05-27  
**状态**: ✅ 编译通过 | ✅ 契约测试通过  
**适用范围**: B2B 平台端、供应商端主要列表/详情接口的展示字段增强

---

## 背景

部分平台端和供应商端接口原先只返回业务主键，例如 `supplierId`、`productId`、`collectiveOrderId`，前端列表需要展示供应商名称、商品名称时还要额外查字典或二次请求。

本次补充统一展示名称填充服务，在不修改数据库表结构的前提下，为相关返回对象增加 `supplierName`、`productName` 展示字段。

---

## 实现方式

新增统一服务：

| 文件 | 说明 |
|------|------|
| `b2b/common/service/B2bDisplayNameService.java` | 批量查询并填充供应商名、商品名 |

名称来源：

| 展示字段 | 来源表 | 来源字段 |
|----------|--------|----------|
| `supplierName` | `cm_b2b_supplier` | `supplier_name` |
| `productName` | `cm_b2b_supplier_product` | `product_name` |
| 发货/结算/利润中的 `productName` | `cm_b2b_collective_order_item` | `product_name` 快照 |

实体新增字段均使用：

```java
@TableField(exist = false)
```

因此这些字段只用于接口返回，不参与数据库读写映射，不需要执行 ALTER TABLE。

---

## 覆盖模块与接口

### B2B-供应商报价管理

| 接口 | 新增字段位置 |
|------|--------------|
| `GET /b2b/supplier/quote/list` | 返回 item 的 `quote.supplierName`、`quote.productName` |

涉及实体：

| 文件 | 新增字段 |
|------|----------|
| `supplier/entity/CmB2bSupplierQuote.java` | `supplierName`, `productName` |

---

### B2B-库存管理

| 接口 | 新增字段位置 |
|------|--------------|
| `GET /b2b/stock/supplier/list` | 库存记录 `supplierName`、`productName` |
| `GET /b2b/stock/log` | 库存流水 `supplierName`、`productName` |

涉及实体：

| 文件 | 新增字段 |
|------|----------|
| `stock/entity/CmB2bSupplierStock.java` | `supplierName`, `productName` |
| `stock/entity/CmB2bStockLog.java` | `supplierName`, `productName` |

---

### B2B-发货管理

| 接口 | 新增字段位置 |
|------|--------------|
| `GET /b2b/delivery/list` | 发货记录 `supplierName`、`productName` |
| `GET /b2b/delivery/detail/{id}` | 发货详情 `supplierName`、`productName` |

涉及实体：

| 文件 | 新增字段 |
|------|----------|
| `collective/entity/CmB2bDelivery.java` | `supplierName`, `productName` |

说明：发货单自身没有直接保存 `productId`，商品名通过 `collectiveItemId` 查询集采明细 `cm_b2b_collective_order_item.product_name` 快照获得。

---

### B2B-结算与利润

| 接口 | 新增字段位置 |
|------|--------------|
| `GET /b2b/settlement/store/list` | 门店结算记录 `supplierName`、`productName` |
| `GET /b2b/settlement/supplier/list` | 供应商结算记录 `supplierName`、`productName` |
| `GET /b2b/profit/list` | 利润记录 `supplierName`、`productName` |

涉及实体：

| 文件 | 新增字段 |
|------|----------|
| `settlement/entity/CmB2bStoreSettlement.java` | `supplierName`, `productName` |
| `settlement/entity/CmB2bSupplierSettlement.java` | `supplierName`, `productName` |
| `settlement/entity/CmB2bProfitRecord.java` | `supplierName`, `productName` |

说明：结算和利润记录按集采单维度汇总，若一个集采单包含多个商品或供应商，返回值用英文逗号拼接，例如：

```text
supplierName: 供应商A,供应商B
productName: 矿泉水,方便面
```

---

## 已修改调用点

| Controller/Service | 填充逻辑 |
|--------------------|----------|
| `CmB2bSupplierQuoteServiceImpl.listWithTiers` | 查询报价列表后填充报价单名称 |
| `CmB2bStockController.supplierList` | 查询供应商库存分页后填充名称 |
| `CmB2bStockController.stockLog` | 查询库存流水分页后填充名称 |
| `CmB2bDeliveryController.list` | 查询发货分页后填充名称 |
| `CmB2bDeliveryController.detail` | 查询发货详情后填充名称 |
| `CmB2bSettlementController.storeList` | 查询门店结算分页后填充名称 |
| `CmB2bSettlementController.supplierList` | 查询供应商结算分页后填充名称 |
| `CmB2bSettlementController.profitList` | 查询利润分页后填充名称 |

---

## 返回示例

### 供应商报价列表

```json
{
  "quote": {
    "id": "QUOTE_ID",
    "supplierId": "SUPPLIER_ID",
    "supplierName": "测试供应商",
    "productId": "PRODUCT_ID",
    "productName": "矿泉水 24瓶/箱",
    "basePrice": 35.00,
    "status": 0
  },
  "tiers": []
}
```

### 供应商库存列表

```json
{
  "id": "STOCK_ID",
  "supplierId": "SUPPLIER_ID",
  "supplierName": "测试供应商",
  "productId": "PRODUCT_ID",
  "productName": "矿泉水 24瓶/箱",
  "availableQty": 100,
  "lockedQty": 20,
  "totalQty": 120
}
```

---

## 验证结果

编译验证：

```bash
mvn -pl cm-server-cloud/cm-cloud-b2b test-compile
```

结果：

```text
BUILD SUCCESS
```

契约测试：

```text
PASS org.jeecg.b2b.common.B2bDisplayNameContractTest#platformAndSupplierSideResponsesExposeDisplayNamesAsNonTableFields
PASS org.jeecg.b2b.supplier.CmB2bSupplierQuoteListContractTest#quoteListAllowsAdminToOmitSupplierId
PASS org.jeecg.b2b.supplier.CmB2bSupplierQuoteListContractTest#quoteListOnlyFiltersBySupplierIdWhenProvided
Ran 3 tests successfully.
```

说明：项目父 POM 中 `maven-surefire-plugin` 配置了 `skipTests=true`，常规 `mvn test` 会跳过实际测试执行；上述契约测试为直接执行测试方法得到的结果。

---

## 注意事项

1. 本次不修改数据库表结构，新增字段只用于接口 JSON 返回。
2. `supplierName`、`productName` 允许为空；当关联供应商、商品或集采明细不存在时，不阻断原接口返回。
3. 结算与利润模块的商品名来自集采明细快照，不重新回查商品档案，保证历史单据展示稳定。
4. 后续如果需要更多展示字段，例如 `storeName`、`warehouseName`，建议继续扩展 `B2bDisplayNameService`，保持同一套批量填充入口。
