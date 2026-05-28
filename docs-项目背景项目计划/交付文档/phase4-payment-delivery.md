# Phase 4 交付文档 — 支付模块

**交付日期**: 2026-05-24  
**状态**: ✅ 编译通过（91 个源文件）| ⏳ API 验证待执行  
**构建命令**: `mvn compile -pl cm-cloud-b2b -am -DskipTests`

---

## 交付范围

### 新增文件（10个）

#### VO（4个）

| 文件 | 说明 |
|------|------|
| `payment/vo/PaymentCreateVO.java` | 创建支付记录请求：storeOrderId |
| `payment/vo/ManualConfirmVO.java` | 人工确认收款：paymentId + actualAmount + confirmBy + remark |
| `payment/vo/PaymentQueryVO.java` | 待确认列表查询条件：storeId + startDate + endDate |
| `payment/vo/PaymentPendingVO.java` | 待确认列表响应项 |

#### Service（1个接口 + 4个实现）

| 文件 | 说明 |
|------|------|
| `payment/service/ICmB2bPaymentService.java` | 接口：createPayment / manualConfirm / queryByOrderNo / pendingList |
| `payment/service/impl/ManualB2bPaymentServiceImpl.java` | V1 核心实现（人工确认） |
| `payment/service/impl/TongLianB2bPaymentServiceImpl.java` | TODO 桩 |
| `payment/service/impl/WechatB2bPaymentServiceImpl.java` | TODO 桩 |
| `payment/service/impl/AlipayB2bPaymentServiceImpl.java` | TODO 桩 |

#### Controller（1个）

| 文件 | 说明 |
|------|------|
| `payment/controller/CmB2bPaymentController.java` | 7个端点，无 @AutoLog |

---

## 已有文件（Phase 3 创建，本 Phase 复用）

| 文件 | 说明 |
|------|------|
| `payment/entity/CmB2bPayment.java` | 支付实体（Phase 3 已创建） |
| `payment/mapper/CmB2bPaymentMapper.java` | 基础 Mapper（Phase 3 已创建） |
| `resources/mapper/payment/CmB2bPaymentMapper.xml` | Mapper XML（Phase 3 已创建） |

---

## Controller 端点

| 方法 | 路径 | 说明 | 预期权限 |
|------|------|------|---------|
| POST | `/b2b/payment/create` | 创建支付记录（幂等） | 门店 |
| PUT | `/b2b/payment/manual/confirm` | 人工确认收款 | 管理员 |
| GET | `/b2b/payment/query/{orderNo}` | 查询支付状态（按订单号） | 门店/管理员 |
| GET | `/b2b/payment/pending/list` | 待确认收款列表 | 管理员 |
| POST | `/b2b/payment/callback/tonglian` | 通联回调（TODO） | 公开 |
| POST | `/b2b/payment/callback/wechat` | 微信回调（TODO） | 公开 |
| POST | `/b2b/payment/callback/alipay` | 支付宝回调（TODO） | 公开 |

---

## 业务流与数据流

### 业务流（用户视角）

```
门店下单(Phase3)
    ↓
【门店】POST /payment/create     ← 生成待支付单，告知应付金额
    ↓
【门店】线下转账给平台
    ↓
【管理员】PUT /payment/manual/confirm  ← 确认收到钱
    ↓
自动检查是否触发集采(Phase5)
```

### 数据流（表级别）

**Step 1：创建支付记录**

```
cm_b2b_store_order (读)
    ↓ 取 totalAmount / storeId / orderNo
cm_b2b_payment (写) → payment_status=0, trade_no=orderNo
cm_b2b_store_order (写) → 回填 payment_id
```

**Step 2：人工确认收款**

```
cm_b2b_payment (读) → 校验 payment_status=0
cm_b2b_payment (写) → status=1, actual_amount, confirm_by, paid_time
    ↓
cm_b2b_store_order (写) → order_status: 0→1, paid_amount, payment_time
    ↓
cm_b2b_store_order_item (读) → 取所有 catalog_id
    ↓
→ checkAndAutoTrigger(catalogId)  [Phase5集采触发入口]
```

### 状态机

```
cm_b2b_payment.payment_status:
  0(待支付) → [manualConfirm] → 1(成功)
                              → 2(失败)  [预留]
                              → 3(退款)  [预留]

cm_b2b_store_order.order_status:
  0(待支付) → [manualConfirm] → 1(已支付待集采) → [Phase5接管]
```

### 涉及表汇总

| 表 | 操作 | 时机 |
|----|------|------|
| `cm_b2b_store_order` | 读 + 写 | 两个步骤都涉及 |
| `cm_b2b_payment` | 写 + 读 + 写 | 核心表 |
| `cm_b2b_store_order_item` | 读 | confirm 后取 catalogId |

> Phase 4 本身不新增库存、不生成集采单，只做资金确认，把订单状态推进到 `status=1`，为 Phase 5 集采模块提供入口。

---

## 核心业务逻辑

### createPayment（幂等）

```
1. 查 store_order，不存在则抛异常
2. 幂等检查：若已有 payment_status=0 记录则直接返回
3. 创建 payment：tradeNo=orderNo, method=OFFLINE, status=0
4. 回填 store_order.payment_id
```

### manualConfirm（V1 核心）

```
@Transactional
1. 查 payment，校验 status=0
2. 更新 payment：status=1, actualAmount, confirmBy, paidTime=now
3. 更新 store_order：status=1（已支付待集采）, paidAmount, paymentTime=now
4. 查 store_order_item，取所有 catalogId（distinct）
   → 逐个调用 collectiveOrderService.checkAndAutoTrigger(catalogId)（异常不阻断主流程）
5. 返回 {paymentStatus:1, orderStatus:1, collectiveTriggerChecked:true}
```

### queryByOrderNo

```
1. 按 order_no 查 store_order
2. 按 store_order_id 查最新 payment 记录
```

---

## API 验证命令

### Step 14：创建支付记录

```bash
curl -X POST "http://localhost:7015/b2b/payment/create" \
  -H "Content-Type: application/json" \
  -d '{"storeOrderId":"<ORDER_ID>"}'
# 返回 payment 对象，含 id 和 paymentAmount
```

### Step 15：人工确认收款

```bash
curl -X PUT "http://localhost:7015/b2b/payment/manual/confirm" \
  -H "Content-Type: application/json" \
  -d '{
    "paymentId":"<PAYMENT_ID>",
    "actualAmount":1500.00,
    "confirmBy":"admin",
    "remark":"线下转账已到账"
  }'
# 返回: {"paymentStatus":1,"orderStatus":1,"collectiveTriggerChecked":true}
# 验证: SELECT order_status FROM cm_b2b_store_order WHERE id=? → 应为 1
```

### Step 16：查询支付状态

```bash
curl "http://localhost:7015/b2b/payment/query/<ORDER_NO>"
```

### Step 17：待确认列表

```bash
curl "http://localhost:7015/b2b/payment/pending/list?pageNo=1&pageSize=10"
```

---

## 编译信息

```
[INFO] Compiling 91 source files
[INFO] BUILD SUCCESS
```

**Phase 3 → Phase 4 新增**: 81 → 91 源文件（+10）

---

## 后续 Phase 回调点

- **Phase 5 完成后**：在 `manualConfirm` 的 TODO 处调用 `collectiveService.checkAndAutoTrigger(catalogId)`，需先获取 catalogId（通过 storeOrderItems → catalogId）。
