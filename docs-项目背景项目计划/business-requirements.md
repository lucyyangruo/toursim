# 业务需求与缺口分析

## 一、平台定位

**双端服务平台**，通过交易抽成获利：

| 端 | 定位 |
|----|------|
| **B端** | 门店/供应商入驻，上架商品，使用平台提供的进销存工具，参与交易并按比例结算 |
| **C端线上** | 用户在线购物（类似淘宝），浏览商品、下单、支付、收货 |
| **C端线下** | 线下门店放置换码牌（二维码），接入第三方支付平台，平台同步展示交易数据 |

---

## 二、B端目标功能

### 2.1 门店/供应商入驻

| 功能 | 现状 | 说明 |
|------|------|------|
| 入驻申请（填写基本信息、上传证照） | ✅ 已实现 | cm_shop_supplier，含营业执照、门牌照、身份证字段 |
| 审批流（平台审核入驻资质） | ✅ 已实现 | status 字段，含审批状态 |
| 保证金缴纳 | ✅ 已实现 | depositMoney 字段 |
| 门店/供应商类型区分 | ✅ 已实现 | B2B storeType 暂统一为 1=普通、2=自营、3=文旅优选；supplierType 保留业务分类 |
| 物理门店信息（坐标、营业时间） | ✅ 已实现 | coordinate、businessTime 字段 |
| 平台抽成比例配置 | ✅ 已实现 | revenueSplit 字段 |

### 2.2 商品管理

| 功能 | 现状 | 说明 |
|------|------|------|
| 商品上架/下架 | ✅ 已实现 | cm_shop_product + SKU + 图片 |
| 商品分类管理 | ✅ 已实现 | cm_shop_product_category + cm_shop_main_category |
| 拼团商品 | ✅ 已实现 | cm_shop_group_buying_product |
| 旅游产品上架 | ✅ 已实现 | cm_shop_tourism_product |

### 2.3 平台进销存（平台统一采购入云仓）

> 采购主体为**平台运营方**，向供应链供应商采购，商品统一入云仓，不是门店独立进货。

| 功能 | 现状 | 说明 |
|------|------|------|
| 供应商管理 | ✅ 已实现 | cm_supply_supplier（含审批）/ cm_inventory_supplier |
| 商品档案管理 | ✅ 已实现 | cm_inventory_product_archive |
| 采购计划 → 采购订单（自动复制明细） | ✅ 已实现 | cm_inventory_procurement_plan → cm_inventory_order |
| 收货入库 | ✅ 已实现 | cm_inventory_receipt + receipt_item |
| 库存台账 | ✅ 框架存在 | cm_inventory_inventory（productId+warehouseId+quantity+location 流水账） |
| 销售出库记录 | ✅ 已实现 | cm_inventory_sales_order |
| 库存预警 | ✅ 已实现 | cm_inventory_alert |
| 退货管理 | ✅ 已实现 | cm_inventory_return / sales_return_order |
| **收货确认自动更新库存台账** | ⚠️ 待确认/补全 | 收货单确认后是否自动写 cm_inventory_inventory 需核查 |
| **商城商品关联进销存商品** | ❌ 缺失 | cm_shop_product 无 inventory_product_id 字段 |

### 2.4 供需广场（项目制竞标采购）

> 适合大额/一次性项目采购，不适合门店日常进货。

| 功能 | 现状 | 说明 |
|------|------|------|
| 活动管理（需求时间容器） | ✅ 已实现 | cm_demand_activity |
| 需求发布与审批 | ✅ 已实现 | cm_demand_demand，含审批状态 |
| 供应商竞标/候选提交 | ✅ 已实现 | cm_demand_supplier |
| 中标确认 | ✅ 已实现 | listedFlag=6 标记中标 |
| 合同生成 | ✅ 已实现 | cm_demand_contract |
| 需求到期自动更新状态 | ✅ 已实现 | cm-system 定时任务通过 Feign 触发 |

### 2.5 门店从供应链下单（B2B目录采购）【待建设】

> 与供需广场**平行**的新模块，解决门店向供应商日常进货的需求。

**目标流程：**
```
供应商在平台上架批发商品目录（含批发价、起订量）
        ↓
门店浏览供应商商品目录
        ↓
门店选品，填写采购数量，提交 B2B 采购单
        ↓
供应商接单确认 → 发货
        ↓
门店/云仓收货确认
        ↓
平台记录交易，按比例抽成，完成资金结算
```

**需新建的数据结构：**

| 表名（建议） | 说明 |
|-------------|------|
| cm_b2b_product | 供应商批发商品目录（批发价、起订量、有效期，区别于零售商品） |
| cm_b2b_order | 门店采购单主表（buyerId=门店supplierId，sellerId=供应商supplierId） |
| cm_b2b_order_item | 采购单明细 |
| cm_b2b_order_delivery | 发货/收货记录 |

### 2.6 结算与财务

| 功能 | 现状 | 说明 |
|------|------|------|
| 订单结算 | ✅ 已实现 | cm_shop_order_settled |
| 供应商资金流水 | ✅ 已实现 | cm_shop_supplier_capital |
| 供应商提现 | ✅ 已实现 | cm_shop_supplier_cash |
| 保证金管理 | ✅ 已实现 | cm_shop_supplier_service_security |

---

## 三、C端目标功能

### 3.1 线上电商

| 功能 | 现状 | 说明 |
|------|------|------|
| 商品浏览/搜索 | ✅ 已实现 | cm_shop_product |
| 购物车 | ✅ 已实现 | cm_shop_user_cart |
| 下单/支付（余额/微信/支付宝） | ✅ 已实现 | cm_shop_order，多支付方式 |
| 多配送方式（快递/自提/无需配送） | ✅ 已实现 | deliveryType 字段 |
| 退款退货 | ✅ 已实现 | cm_shop_order_refund |
| 拼团 | ✅ 已实现 | cm_shop_group_order |
| 优惠券 | ✅ 已实现 | cm_shop_coupon |
| 积分/等级/余额 | ✅ 已实现 | cm_shop_user_points/grade/balance |
| 商品评价 | ✅ 已实现 | cm_shop_product_comment |
| 旅游产品购买 | ✅ 已实现 | cm_shop_tourism_order |
| 定时自动确认收货/关单 | ✅ 已实现 | IShopBaseAPI 定时任务 |

### 3.2 线下换码牌（第三方支付数据展示）【待建设，有外部依赖】

> 线下门店放置二维码，消费者通过第三方支付扫码消费，平台从第三方支付平台同步交易数据展示。

**前置条件：** 获取第三方支付平台的数据推送接口（Webhook）或对账文件接口后方可实施。

**目标功能：**
- 接收第三方支付平台的交易 Webhook 通知
- 按门店汇总线下交易流水展示
- 线上+线下交易数据合并报表

**预留数据结构（可先建表）：**

| 表名（建议） | 说明 |
|-------------|------|
| cm_offline_trade_record | 线下交易流水（来源第三方，含门店ID、金额、时间、平台单号） |
| cm_offline_trade_summary | 线下交易按门店/日期汇总 |

---

## 四、功能缺口与优先级

### P1 — 第一优先级：B2B目录下单模块（门店向供应商采购）

**背景：** 平台进销存是平台统一采购，门店自己向供应商进货的渠道完全缺失。

**缺什么：**
- 无供应商批发商品目录
- 无门店发起的 B2B 采购单
- 无 B2B 采购的发货/收货流转
- 无 B2B 交易的抽成结算

**影响：** 门店无法在平台上直接向供应商进货，B端核心价值无法体现。

---

### P2 — 第二优先级：进销存与商城的数据打通

#### P2-A：收货确认 → 库存台账自动更新

**背景：** 采购收货单（cm_inventory_receipt）确认后，是否自动写入 cm_inventory_inventory 尚不明确，需核查并补全触发逻辑。

**需要做：**
- 核查 CmInventoryReceiptService 的 confirm 逻辑
- 若无自动更新，在收货确认时写入 cm_inventory_inventory 流水记录

#### P2-B：商城商品关联进销存商品

**背景：** cm_shop_product 和 cm_inventory_product_archive 是两套独立数据，商城卖出的商品无法对应到云仓库存。

**需要做：**
- cm_shop_product 增加 `inventory_product_id` 字段（外键关联 cm_inventory_product_archive）
- 商品上架时可从商品档案中选取，建立关联

---

### P3 — 第三优先级：线下换码牌交易数据展示

**前置条件：** 获取第三方支付平台数据接口文档。

**可以先做：**
- 设计 cm_offline_trade_record 表结构
- 预留 Webhook 接收接口框架

**等到位后再做：**
- 接入第三方支付平台推送
- 线下交易数据展示页面
- 线上+线下合并报表

---

### 待确定：商城下单 → 自动扣减库存

**背景：** 商城订单支付成功后，目前不会自动扣减 cm_inventory_inventory，存在超卖风险。

**现状影响：** 非第一优先级，但需在业务量增大前解决。

**待确认事项：**
- 是否先接受超卖风险，人工核对库存
- 还是在 P2-B 完成（商品关联）后立即实施自动扣减
- 扣减时机：支付成功时 or 发货时

---

## 五、现状数据流 vs 目标数据流

### 现状（断裂）

```
【平台采购侧】
  供应商 → 采购计划 → 采购订单 → 收货 → 库存台账（云仓）
                                              ↕ 无连接
【商城销售侧】
  商品上架 → 用户下单 → 支付 → 发货 → 结算
```

### 目标（贯通）

```
【供应商侧】
  供应商入驻审批（cm_shop_supplier）
    ├─ 上架零售商品（cm_shop_product → 关联 inventory_product_id）[P2-B]
    └─ 上架批发目录（cm_b2b_product）[P1]

【平台采购 → 云仓】
  采购计划 → 采购订单 → 收货确认
    └─ 自动更新库存台账（cm_inventory_inventory）[P2-A]

【门店B2B采购】[P1 新建]
  门店浏览批发目录 → 提交采购单 → 供应商发货
    └─ 收货确认 → 结算抽成

【C端线上销售】
  用户下单 → 支付 → 云仓发货 → 收货 → 结算
    └─ 库存扣减（cm_inventory_inventory）[待确定]

【C端线下销售】[P3，有外部依赖]
  换码牌扫码 → 第三方支付收单
    └─ Webhook 同步 → cm_offline_trade_record → 数据展示
```
