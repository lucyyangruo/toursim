# Phase 6 交付文档 — 结算 + 利润

**交付日期**: 2026-05-25  
**状态**: ✅ 编译通过（120 个源文件）| ⏳ API 验证待执行  
**构建命令**: `export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home && mvn compile -pl cm-cloud-b2b -am -DskipTests`

---

## 交付范围

### 新增文件（11个）

#### 实体类（3个）

| 文件 | 表 |
|------|-----|
| `settlement/entity/CmB2bStoreSettlement.java` | `cm_b2b_store_settlement` |
| `settlement/entity/CmB2bSupplierSettlement.java` | `cm_b2b_supplier_settlement` |
| `settlement/entity/CmB2bProfitRecord.java` | `cm_b2b_profit_record` |

#### Mapper（3个接口 + 3个XML）

| 文件 | 自定义方法 |
|------|-----------|
| `CmB2bStoreSettlementMapper.java` + `.xml` | BaseMapper 只，CRUD via QueryWrapper |
| `CmB2bSupplierSettlementMapper.java` + `.xml` | BaseMapper 只，CRUD via QueryWrapper |
| `CmB2bProfitRecordMapper.java` + `.xml` | `selectSummary`（聚合统计）、`selectTrend`（按天分组趋势）|

#### VO（2个）

| 文件 | 用途 |
|------|------|
| `settlement/vo/ProfitSummaryVO.java` | 利润汇总（含 trend 列表）|
| `settlement/vo/ProfitTrendVO.java` | 按天趋势行 |

#### Service（1个接口 + 1个实现）

| 文件 | 关键方法 |
|------|---------|
| `ICmB2bSettlementService.java` | genSettlement / paySupplier / listStoreSettlements / listSupplierSettlements / profitSummary |
| `CmB2bSettlementServiceImpl.java` | 完整实现（见下方核心逻辑）|

#### Controller（1个）

| 文件 | 路径 | 端点数 |
|------|------|--------|
| `CmB2bSettlementController.java` | `/b2b` | 5 |

---

## 已修改文件（1个）

### CmB2bStoreOrderServiceImpl.java（Phase 3 回调点补全）

在 `confirmReceive` 中，将 `TODO Phase 6` 替换为实际调用：

```java
// 若全部收货（status=5），生成结算单
if (allReceived) {
    try {
        settlementService.genSettlement(storeOrderId, delivery.getCollectiveOrderId());
    } catch (Exception e) {
        log.warn("结算单生成异常，orderId={}，msg={}", storeOrderId, e.getMessage());
    }
}
```

---

## Controller 端点

### CmB2bSettlementController `/b2b`

| 方法 | 路径 | 说明 | 预期权限 |
|------|------|------|---------|
| GET | `/settlement/store/list` | 门店结算单分页列表（storeId/status 可选过滤）| 管理员/门店 |
| GET | `/settlement/supplier/list` | 供应商结算单分页列表（supplierId/status 可选过滤）| 管理员/供应商 |
| PUT | `/settlement/supplier/pay/{id}` | 确认付款给供应商 | 管理员 |
| GET | `/profit/list` | 利润明细列表（collectiveOrderId 可选过滤）| 管理员 |
| GET | `/profit/summary` | 利润汇总统计（startTime/endTime 可选）| 管理员 |

---

## 核心业务逻辑

### genSettlement（订单全部收货时自动触发）

```
1. 查 store_order + store_order_items → 累计 subtotal
2. 生成 CmB2bStoreSettlement：
   settlementNo = SS + yyyyMMdd + seq
   settlementAmount = Σ(subtotal)
   commissionAmount = 0（V1 简化）
   totalPayable = settlementAmount
   status = 1（V1：下单已付款即已结算）
   settleTime = now

3. 若 collectiveOrderId 不为空：
   a. 查 collective_order_items → 累计 unitPrice × totalQty
   b. 取 supplierId（从 collective_order_items 第一条）
   c. 生成 CmB2bSupplierSettlement：
      settlementNo = PS + yyyyMMdd + seq
      settlementAmount = Σ(unitPrice × totalQty)
      status = 0（待付款）
   
   d. 生成 CmB2bProfitRecord：
      grossProfit = store.totalPayable - supplier.settlementAmount
      profitRate = grossProfit / store.totalPayable（4位小数，HALF_UP）
      calcTime = now
```

### paySupplier

```
1. 查 supplier_settlement，校验 status=0
2. 更新 status=1，paidAmount，settleTime=now，remark
```

### profitSummary

```
1. profitRecordMapper.selectSummary(startTime, endTime) → 聚合 SUM/AVG
2. profitRecordMapper.selectTrend(startTime, endTime) → 按天 GROUP BY
3. 设置 summary.trend = trendList
4. 返回 ProfitSummaryVO
```

---

## 编译信息

```
[INFO] Compiling 120 source files
[INFO] BUILD SUCCESS
```

**Phase 5 → Phase 6 新增**: 109 → 120 源文件（+11）

---

## API 验证命令（Step 22~23，接续 Phase 5 验证）

### Step 22：验证门店结算单生成

```bash
# 在 Phase 5 Step 21 确认收货后执行
curl "http://localhost:7015/b2b/settlement/store/list?storeId=<STORE_ID>"
# 应看到一条 status=1 的结算单，settlementAmount 与订单总额一致
```

### Step 23：验证利润统计

```bash
curl "http://localhost:7015/b2b/profit/summary"
# 应返回 totalGrossProfit = 门店结算额 - 供应商结算额（差价利润）
# trend 列表应有今日一条记录
```

### Step 24：确认付款给供应商

```bash
# 先查供应商结算单 ID
curl "http://localhost:7015/b2b/settlement/supplier/list?supplierId=<SUPPLIER_ID>"

curl -X PUT "http://localhost:7015/b2b/settlement/supplier/pay/<SETTLEMENT_ID>" \
  -G \
  --data-urlencode "actualPaidAmount=<AMOUNT>" \
  --data-urlencode "remark=银行转账已打款"
# 验证: status 变为 1（已付款）
```

---

## 已知注意点

| 事项 | 说明 |
|------|------|
| collectiveOrderId 为 null | 仅生成门店结算单，供应商结算和利润记录跳过，log.warn 记录 |
| commissionRate V1 简化 | 暂设为 0，如需启用需在 catalog 表增加 commission_rate 字段并在 genSettlement 中读取 |
| 结算单幂等 | 当前无幂等检查，若 genSettlement 重复调用会生成多条结算单（V1 不处理，生产需加唯一索引） |
| profitSummary 无数据 | selectSummary 返回 null 时返回全零 VO，trend 为空列表 |

---

## 业务流

### 主链路：收货 → 结算 → 利润 → 付款

```
门店确认收货（全部收货，order.status = 5）
        │
        ▼
【自动】生成门店结算单（CmB2bStoreSettlement）
  status = 1（已结算，V1：支付已确认即视为已结算）
  settlementNo = SS + yyyyMMdd + seq
  settlementAmount = Σ(actualPrice × quantity)   ← 按平台目录价
  commissionAmount = 0（V1 简化）
  totalPayable     = settlementAmount
  settleTime       = now
        │
        ├── collectiveOrderId 是否存在？
        │           │ 是
        │           ▼
        │   【自动】生成供应商结算单（CmB2bSupplierSettlement）
        │     status = 0（待付款）
        │     settlementNo = PS + yyyyMMdd + seq
        │     settlementAmount = Σ(unitPrice × totalQty)   ← 按供应商报价
        │           │
        │           ▼
        │   【自动】生成利润记录（CmB2bProfitRecord）
        │     grossProfit = 门店 totalPayable − 供应商 settlementAmount
        │     profitRate  = grossProfit / totalPayable（4位小数）
        │     calcTime    = now
        │
        ▼
【手动】管理员查看待付款供应商结算单
  GET /b2b/settlement/supplier/list?status=0
        │
        ▼
【手动】管理员确认付款给供应商
  PUT /b2b/settlement/supplier/pay/{id}
  status: 0（待付款）→ 1（已付款）
  settleTime = now，记录 actualPaidAmount、remark
        │
        ▼
【查询】管理员查利润汇总 & 趋势
  GET /b2b/profit/summary?startTime=...&endTime=...
  返回：总收入 / 总支出 / 总毛利 / 平均毛利率 / 按天趋势列表
```

### 三张单据的关系

| 单据 | 方向 | 触发时机 | V1 初始状态 |
|------|------|---------|------------|
| 门店结算单（SS） | 门店 → 平台 | 全部收货自动生成 | 1（已结算）|
| 供应商结算单（PS）| 平台 → 供应商 | 全部收货自动生成 | 0（待付款）|
| 利润记录 | 平台内审计 | 随供应商结算单同步生成 | 只读，不变更 |

### 差价利润来源

```
门店付款（按平台目录价）   75元/箱 × 20箱 = 1500元   ← store.totalPayable
供应商收款（按供应商报价）  40元/箱 × 20箱 =  800元   ← supplier.settlementAmount
                                               ─────
平台毛利润                                     700元（毛利率 46.7%）
```

---

## 数据流

### genSettlement 数据流（核心写操作）

```
输入：storeOrderId + collectiveOrderId
        │
        ├─▶ cm_b2b_store_order_item
        │       SELECT WHERE store_order_id = ?
        │       → 读取每行 subtotal（actualPrice × quantity 快照）
        │       → SUM(subtotal) = settlementAmount
        │
        ├─▶ cm_b2b_store_settlement   [INSERT]
        │       settlementNo / storeId / storeOrderId
        │       settlementAmount / commissionAmount=0 / totalPayable
        │       status=1 / settleTime=now
        │
        ├─▶ cm_b2b_collective_order_item（collectiveOrderId 非空时）
        │       SELECT WHERE collective_order_id = ?
        │       → 读取每行 unitPrice × totalQty
        │       → SUM = supplierSettlementAmount
        │       → 取第一行 supplierId
        │
        ├─▶ cm_b2b_supplier_settlement  [INSERT]
        │       settlementNo / supplierId / collectiveOrderId
        │       settlementAmount / status=0
        │
        └─▶ cm_b2b_profit_record  [INSERT]
                collectiveOrderId
                storeSettlementTotal = store.totalPayable
                supplierSettlementTotal = supplier.settlementAmount
                grossProfit = storeTotal − supplierTotal
                profitRate  = grossProfit / storeTotal（HALF_UP, scale=4）
                calcTime = now
```

### profitSummary 数据流（只读聚合）

```
输入：startTime（可空）+ endTime（可空）
        │
        ├─▶ CmB2bProfitRecordMapper.selectSummary()
        │       SELECT
        │         COUNT(*)                       → totalOrders
        │         SUM(store_settlement_total)    → totalStoreAmount
        │         SUM(supplier_settlement_total) → totalSupplierAmount
        │         SUM(commission_total)          → totalCommission
        │         SUM(gross_profit)              → totalGrossProfit
        │         SUM(gross_profit)/SUM(store_settlement_total) → avgProfitRate
        │       FROM cm_b2b_profit_record
        │       WHERE calc_time BETWEEN startTime AND endTime
        │
        ├─▶ CmB2bProfitRecordMapper.selectTrend()
        │       SELECT
        │         DATE_FORMAT(calc_time,'%Y-%m-%d') → statDate
        │         COUNT(*)                          → orderCount
        │         SUM(store_settlement_total)       → storeAmount
        │         SUM(supplier_settlement_total)    → supplierAmount
        │         SUM(gross_profit)                 → grossProfit
        │       FROM cm_b2b_profit_record
        │       GROUP BY DATE_FORMAT(calc_time,'%Y-%m-%d')
        │       ORDER BY statDate ASC
        │
        └─▶ ProfitSummaryVO
                summary 字段（来自 selectSummary）
                trend   字段（来自 selectTrend，List<ProfitTrendVO>）
```

### confirmReceive 中的结算触发链

```
CmB2bStoreOrderServiceImpl.confirmReceive(ConfirmReceiveVO vo)
        │   @Transactional
        │
        ├── 更新 delivery.status = 2（门店已确认收货）
        ├── 更新 store_order_item.received_qty += receivedQty
        ├── 写入/更新 cm_b2b_store_stock（门店库存 +receivedQty）
        │
        ├── 检查该订单所有 item.received_qty >= item.quantity？
        │       是 → order.status = 5（已完成）
        │       否 → order.status = 4（部分收货）
        │
        └── if (allReceived) {
                try {
                    settlementService.genSettlement(
                        storeOrderId,
                        delivery.getCollectiveOrderId()   ← 来自发货单
                    );
                    // genSettlement 内部有独立 @Transactional
                    // 三张单在同一事务内原子提交
                } catch (Exception e) {
                    log.warn(...)
                    // 结算异常不回滚收货，保障收货流程正常完成
                }
            }
```

### 跨 Phase 数据依赖

```
Phase 3 store_order_item.subtotal
    └──→ Phase 6 store_settlement.settlementAmount（直接累加）

Phase 5 collective_order_item.unitPrice × totalQty
    └──→ Phase 6 supplier_settlement.settlementAmount（直接累加）

Phase 5 delivery.collectiveOrderId
    └──→ Phase 6 genSettlement 入参（传递集采单维度）

Phase 3 store_order.paidAmount（Phase 4 manualConfirm 写入）
    └──→ Phase 6 store_settlement.paidAmount（V1 等于 totalPayable）
```

---

## V1 简化点与后续扩展建议

| 事项 | V1 做法 | 完整版建议 |
|------|---------|----------|
| 门店结算初始状态 | 直接 status=1（已结算）| 先 status=0，管理员核账后置 1 |
| commissionRate（服务费）| 固定 0 | catalog 表加 `commission_rate` 字段，genSettlement 读取计算 |
| 结算单幂等 | 无保护 | `cm_b2b_store_settlement` 对 `store_order_id` 加唯一索引 |
| 供应商银行信息 | 字段留空 | 供应商入驻时录入 `bankName`/`bankAccount`，结算时自动带入 |
| 利润记录可修改 | 不可修改（无 update 接口）| 保持不可修改，作为审计日志 |
