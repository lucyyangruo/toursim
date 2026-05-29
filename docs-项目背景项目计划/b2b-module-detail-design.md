# B2B 集采模块 — 详细设计文档

> 版本：v1.0  
> 基于：b2b-module-design.md + 项目现有架构  
> 原则：**不修改现有表结构，仅新增**；与 cm-cloud-supply / cm-cloud-shop 通过 Feign 集成

---

## 目录

1. [模块定位与边界](#一模块定位与边界)
2. [微服务规划](#二微服务规划)
3. [数据库表设计](#三数据库表设计)
4. [核心业务流程](#四核心业务流程)
5. [API 接口设计](#五api-接口设计)
6. [集采汇聚触发机制](#六集采汇聚触发机制)
7. [代码工程结构](#七代码工程结构)
8. [与现有模块集成点](#八与现有模块集成点)
9. [配置与部署](#九配置与部署)

---

## 一、模块定位与边界

### 1.1 平台角色：集采经销商

```
供应商 ──→ 以价格 A 卖给平台（供应商只知 A）
平台   ──→ 以价格 B 卖给门店（门店只知 B）
平台利润 = (B − A) × 数量
```

双方价格**互相保密**。平台扮演经销商，而非撮合方。

### 1.2 与现有模块的边界

| 现有模块 | 职责 | B2B 是否复用 |
|---------|------|------------|
| cm-cloud-supply | 供应商基础审批、商品档案 | **Feign 只读**，不修改 |
| cm-cloud-shop | C 端零售订单、用户体系 | **不复用**（B2B 与 B2C 业务逻辑差异大） |
| cm-cloud-inventory | 云仓库存台账 | **Feign 只读**，库存在 B2B 独立维护 |
| cm-cloud-demand | 项目制竞标采购 | **不关联**（两种独立采购模式并存） |

### 1.3 三端职责边界

```
【供应商端】
  - 自主维护：商品档案、实际仓库、供应报价单（含阶梯）
  - 操作：接单确认、发货录入

【平台端（后台）】
  - 维护：平台商品目录（对门店的展示价）、供应商可售库存虚拟账本
  - 操作：审批入驻、汇聚集采单、选优供应商、结算管理

【门店端】
  - 自主维护：商品档案（收货后自动写入）、虚拟库存（只读）
  - 操作：浏览平台目录、提交采购单、确认收货
```

---

## 二、微服务规划

### 2.1 新服务：cm-cloud-b2b

| 属性 | 值 |
|------|----|
| 服务名（Nacos） | `cm-cloud-b2b` |
| 端口 | **7015** |
| 包名根路径 | `org.jeecg.b2b` |
| 启动类 | `B2bCloudApplication` |
| 数据库 | 复用 `cm_tourism_business`，表前缀 `cm_b2b_` |

### 2.2 父 POM 引用

```xml
<!-- cm-server-cloud/pom.xml 新增 module -->
<module>cm-cloud-b2b</module>
```

### 2.3 服务依赖

```
cm-cloud-b2b
  ├── jeecg-boot-starter-cloud   （Spring Cloud 基础）
  ├── cm-boot-base-core          （公共基础，JeecgBoot 工具）
  ├── cm-system-cloud-api        （系统权限、用户查询）
  ├── cm-supply-cloud-api        （Feign：供应商基础信息查询，新增）
  └── cm-shop-cloud-api          （Feign：支付结果回调通知，选用）
```

---

## 三、数据库表设计

> 所有表均包含公共字段：`create_by VARCHAR(50)`, `create_time DATETIME`, `update_by VARCHAR(50)`, `update_time DATETIME`, `del_flag TINYINT DEFAULT 0`（0=正常，1=删除）

---

### 3.1 供应商端

#### cm_b2b_supplier（B2B 供应商主表）

> 独立于 cm_shop_supplier。入驻 B2B 集采平台的供应商主数据。

```sql
CREATE TABLE cm_b2b_supplier (
  id               VARCHAR(36)  PRIMARY KEY COMMENT '主键 UUID',
  supplier_name    VARCHAR(100) NOT NULL    COMMENT '供应商名称（公司名）',
  contact_person   VARCHAR(50)  NOT NULL    COMMENT '联系人姓名',
  contact_phone    VARCHAR(20)  NOT NULL    COMMENT '联系电话',
  contact_email    VARCHAR(100)             COMMENT '联系邮箱',
  province         VARCHAR(50)              COMMENT '省份',
  city             VARCHAR(50)              COMMENT '城市',
  address          VARCHAR(255)             COMMENT '详细地址',
  business_license VARCHAR(255)             COMMENT '营业执照图片 URL',
  category_ids     VARCHAR(500)             COMMENT '经营品类（多个，逗号分隔）',
  status           TINYINT DEFAULT 0        COMMENT '入驻状态 0=待审 1=已通过 2=已拒绝 3=已停用',
  review_remark    VARCHAR(500)             COMMENT '审核备注',
  reviewer         VARCHAR(50)              COMMENT '审核人',
  review_time      DATETIME                 COMMENT '审核时间',
  login_account    VARCHAR(100) UNIQUE      COMMENT '登录账号（平台分配）',
  supply_source_id VARCHAR(36)              COMMENT '关联 cm_supply_supplier.id（可选，已有供应商快速关联）',
  create_by        VARCHAR(50),
  create_time      DATETIME,
  update_by        VARCHAR(50),
  update_time      DATETIME,
  del_flag         TINYINT DEFAULT 0
) COMMENT 'B2B 供应商主表';
```

---

#### cm_b2b_supplier_product（供应商商品档案）

> 供应商维护的批发商品基础信息，是报价单的商品来源。

```sql
CREATE TABLE cm_b2b_supplier_product (
  id              VARCHAR(36)  PRIMARY KEY,
  supplier_id     VARCHAR(36)  NOT NULL    COMMENT '所属供应商 ID → cm_b2b_supplier.id',
  product_name    VARCHAR(200) NOT NULL    COMMENT '商品名称',
  brand           VARCHAR(100)             COMMENT '品牌',
  spec            VARCHAR(200)             COMMENT '规格型号（如：500ml×24瓶/箱）',
  unit            VARCHAR(20)  NOT NULL    COMMENT '计量单位（箱/件/kg）',
  barcode         VARCHAR(100)             COMMENT '商品条码/EAN',
  category_id     VARCHAR(36)              COMMENT '商品分类 ID',
  images          TEXT                     COMMENT '商品图片 JSON 数组',
  description     TEXT                     COMMENT '商品描述',
  status          TINYINT DEFAULT 1        COMMENT '状态 1=启用 0=停用',
  create_by       VARCHAR(50),
  create_time     DATETIME,
  update_by       VARCHAR(50),
  update_time     DATETIME,
  del_flag        TINYINT DEFAULT 0
) COMMENT '供应商商品档案';
```

---

#### cm_b2b_supplier_warehouse（供应商实际仓库）

> 登记物理发货地址，与虚拟库存解耦。

```sql
CREATE TABLE cm_b2b_supplier_warehouse (
  id              VARCHAR(36)  PRIMARY KEY,
  supplier_id     VARCHAR(36)  NOT NULL    COMMENT '所属供应商 ID',
  warehouse_name  VARCHAR(100) NOT NULL    COMMENT '仓库名称',
  province        VARCHAR(50)              COMMENT '省份',
  city            VARCHAR(50)              COMMENT '城市',
  address         VARCHAR(255) NOT NULL    COMMENT '详细地址',
  contact_person  VARCHAR(50)              COMMENT '仓库联系人',
  contact_phone   VARCHAR(20)              COMMENT '联系电话',
  is_default      TINYINT DEFAULT 0        COMMENT '是否默认发货仓 1=是',
  status          TINYINT DEFAULT 1        COMMENT '状态 1=启用 0=停用',
  create_by       VARCHAR(50),
  create_time     DATETIME,
  update_by       VARCHAR(50),
  update_time     DATETIME,
  del_flag        TINYINT DEFAULT 0
) COMMENT '供应商实际仓库（物理发货地登记）';
```

---

#### cm_b2b_supplier_quote（供应商报价单）

> 供应商向平台提交的批发报价。**门店不可见**，仅平台内部查看。

```sql
CREATE TABLE cm_b2b_supplier_quote (
  id              VARCHAR(36)  PRIMARY KEY,
  supplier_id     VARCHAR(36)  NOT NULL    COMMENT '供应商 ID',
  product_id      VARCHAR(36)  NOT NULL    COMMENT '商品 ID → cm_b2b_supplier_product.id',
  min_order_qty   INT          NOT NULL    COMMENT '最低起订量',
  base_price      DECIMAL(10,2) NOT NULL   COMMENT '基础单价（无阶梯时生效，含税）',
  currency        VARCHAR(10) DEFAULT 'CNY' COMMENT '币种',
  valid_from      DATE         NOT NULL    COMMENT '报价有效期开始',
  valid_to        DATE         NOT NULL    COMMENT '报价有效期结束',
  lead_time_days  INT          DEFAULT 3   COMMENT '备货周期（天）',
  status          TINYINT DEFAULT 0        COMMENT '0=待平台审核 1=已生效 2=已过期 3=已撤回',
  remark          VARCHAR(500)             COMMENT '备注',
  create_by       VARCHAR(50),
  create_time     DATETIME,
  update_by       VARCHAR(50),
  update_time     DATETIME,
  del_flag        TINYINT DEFAULT 0
) COMMENT '供应商报价单（内部价，门店不可见）';
```

---

#### cm_b2b_supplier_quote_tier（供应商报价阶梯）

> 一条报价对应多个阶梯，量大价优。

```sql
CREATE TABLE cm_b2b_supplier_quote_tier (
  id              VARCHAR(36)  PRIMARY KEY,
  quote_id        VARCHAR(36)  NOT NULL    COMMENT '关联报价单 ID → cm_b2b_supplier_quote.id',
  min_qty         INT          NOT NULL    COMMENT '阶梯最低数量（含）',
  max_qty         INT                      COMMENT '阶梯最高数量（NULL 表示无上限）',
  unit_price      DECIMAL(10,2) NOT NULL   COMMENT '该阶梯单价',
  create_by       VARCHAR(50),
  create_time     DATETIME
) COMMENT '供应商报价阶梯明细';
```

---

### 3.2 平台端 — 商品目录（价格隔离）

#### cm_b2b_platform_catalog（平台商品目录）

> 对门店展示的统一货架，基于供应商报价加价后发布。**供应商报价严格保密**。

```sql
CREATE TABLE cm_b2b_platform_catalog (
  id                VARCHAR(36)  PRIMARY KEY,
  product_name      VARCHAR(200) NOT NULL    COMMENT '平台展示商品名称',
  product_images    TEXT                     COMMENT '平台展示图片 JSON 数组',
  category_id       VARCHAR(36)              COMMENT '分类 ID',
  unit              VARCHAR(20)  NOT NULL    COMMENT '计量单位',
  base_price        DECIMAL(10,2) NOT NULL   COMMENT '平台基础刊价（无阶梯时生效）',
  min_order_qty     INT          DEFAULT 1   COMMENT '门店最低起订量',
  commission_rate   DECIMAL(5,4) DEFAULT 0   COMMENT '服务费率（默认0，纯差价模式；>0 时叠加在门店结算中）',
  preferred_quote_id VARCHAR(36)             COMMENT '当前优选供应商报价 ID（平台内部维护，门店不可见）',
  status            TINYINT DEFAULT 1        COMMENT '1=上架 0=下架 2=售罄',
  sort_order        INT          DEFAULT 0   COMMENT '排序权重',
  description       TEXT                     COMMENT '商品详情（富文本）',
  create_by         VARCHAR(50),
  create_time       DATETIME,
  update_by         VARCHAR(50),
  update_time       DATETIME,
  del_flag          TINYINT DEFAULT 0
) COMMENT '平台商品目录（外部价，门店可见）';
```

---

#### cm_b2b_platform_catalog_tier（平台目录阶梯价）

> 平台对门店的阶梯价策略，与供应商报价阶梯**完全独立**。

```sql
CREATE TABLE cm_b2b_platform_catalog_tier (
  id              VARCHAR(36)  PRIMARY KEY,
  catalog_id      VARCHAR(36)  NOT NULL    COMMENT '关联目录商品 ID → cm_b2b_platform_catalog.id',
  min_qty         INT          NOT NULL    COMMENT '阶梯最低数量（含）',
  max_qty         INT                      COMMENT '阶梯最高数量（NULL 表示无上限）',
  unit_price      DECIMAL(10,2) NOT NULL   COMMENT '该阶梯对门店的单价',
  create_by       VARCHAR(50),
  create_time     DATETIME
) COMMENT '平台目录阶梯价（门店侧）';
```

---

### 3.3 平台端 — 库存管理

#### cm_b2b_supplier_stock（供应商可售库存虚拟账本）

> 平台维护的可售库存账本，非供应商实际库存。供应商申报 → 平台按交易自动扣减。

```sql
CREATE TABLE cm_b2b_supplier_stock (
  id              VARCHAR(36)  PRIMARY KEY,
  supplier_id     VARCHAR(36)  NOT NULL    COMMENT '供应商 ID',
  product_id      VARCHAR(36)  NOT NULL    COMMENT '商品 ID → cm_b2b_supplier_product.id',
  warehouse_id    VARCHAR(36)              COMMENT '实际仓库 ID（单仓可为空，多仓时填写）',
  available_qty   INT          DEFAULT 0   COMMENT '可售数量（实际可用）',
  locked_qty      INT          DEFAULT 0   COMMENT '锁定数量（已下单未发货）',
  total_qty       INT          DEFAULT 0   COMMENT '总量 = available_qty + locked_qty',
  last_replenish_time DATETIME             COMMENT '最近补货时间',
  alert_qty       INT          DEFAULT 0   COMMENT '库存预警阈值',
  create_by       VARCHAR(50),
  create_time     DATETIME,
  update_by       VARCHAR(50),
  update_time     DATETIME,
  UNIQUE KEY uk_supplier_product_warehouse (supplier_id, product_id, warehouse_id)
) COMMENT '供应商可售库存虚拟账本（平台维护）';
```

---

#### cm_b2b_stock_log（库存变动日志）

> 审计用，记录每次库存变动的原因和数量。

```sql
CREATE TABLE cm_b2b_stock_log (
  id              VARCHAR(36)  PRIMARY KEY,
  stock_id        VARCHAR(36)  NOT NULL    COMMENT '关联库存记录 ID',
  supplier_id     VARCHAR(36)  NOT NULL    COMMENT '供应商 ID',
  product_id      VARCHAR(36)  NOT NULL    COMMENT '商品 ID',
  change_type     VARCHAR(30)  NOT NULL    COMMENT '变动类型：LOCK=锁定 UNLOCK=解锁 DEDUCT=正式扣减 REPLENISH=补货',
  change_qty      INT          NOT NULL    COMMENT '变动数量（正=增加，负=减少）',
  before_available INT                     COMMENT '变动前可售量',
  after_available  INT                     COMMENT '变动后可售量',
  before_locked    INT                     COMMENT '变动前锁定量',
  after_locked     INT                     COMMENT '变动后锁定量',
  biz_id          VARCHAR(36)              COMMENT '关联业务单据 ID（订单/集采单等）',
  biz_type        VARCHAR(30)              COMMENT '业务类型：STORE_ORDER/COLLECTIVE_ORDER/DELIVERY',
  operator        VARCHAR(50)              COMMENT '操作人',
  remark          VARCHAR(500)             COMMENT '备注',
  create_time     DATETIME     NOT NULL
) COMMENT '库存变动日志（审计）';
```

---

### 3.4 门店端

#### cm_b2b_store（门店主表）

> 入驻 B2B 采购平台的门店主数据。

```sql
CREATE TABLE cm_b2b_store (
  id              VARCHAR(36)  PRIMARY KEY,
  store_name      VARCHAR(100) NOT NULL    COMMENT '门店名称',
  store_type      TINYINT      DEFAULT 1   COMMENT '门店店铺类别 1=普通 2=自营 3=文旅优选',
  contact_person  VARCHAR(50)  NOT NULL    COMMENT '负责人姓名',
  contact_phone   VARCHAR(20)  NOT NULL    COMMENT '联系电话',
  contact_email   VARCHAR(100)             COMMENT '联系邮箱',
  province        VARCHAR(50)              COMMENT '省份',
  city            VARCHAR(50)              COMMENT '城市',
  address         VARCHAR(255) NOT NULL    COMMENT '详细地址',
  business_license VARCHAR(255)            COMMENT '营业执照图片 URL',
  status          TINYINT      DEFAULT 0   COMMENT '状态 0=待审 1=已通过 2=已拒绝 3=已停用',
  review_remark   VARCHAR(500)             COMMENT '审核备注',
  reviewer        VARCHAR(50)              COMMENT '审核人',
  review_time     DATETIME                 COMMENT '审核时间',
  login_account   VARCHAR(100) UNIQUE      COMMENT '登录账号',
  credit_limit    DECIMAL(12,2) DEFAULT 0  COMMENT '信用额度（预留，赊账场景）',
  create_by       VARCHAR(50),
  create_time     DATETIME,
  update_by       VARCHAR(50),
  update_time     DATETIME,
  del_flag        TINYINT DEFAULT 0
) COMMENT 'B2B 门店主表';
```

---

#### cm_b2b_store_product（门店商品档案）

> 门店自己的商品记录，收货后可自动带入，方便门店做进销存。

```sql
CREATE TABLE cm_b2b_store_product (
  id              VARCHAR(36)  PRIMARY KEY,
  store_id        VARCHAR(36)  NOT NULL    COMMENT '所属门店 ID → cm_b2b_store.id',
  catalog_id      VARCHAR(36)              COMMENT '来源平台目录 ID（收货自动带入时关联）',
  supplier_product_id VARCHAR(36)          COMMENT '来源供应商商品 ID',
  product_name    VARCHAR(200) NOT NULL    COMMENT '商品名称',
  spec            VARCHAR(200)             COMMENT '规格',
  unit            VARCHAR(20)              COMMENT '单位',
  category_id     VARCHAR(36)              COMMENT '分类',
  retail_price    DECIMAL(10,2)            COMMENT '门店零售价（门店自定）',
  status          TINYINT DEFAULT 1        COMMENT '状态 1=启用 0=停用',
  create_by       VARCHAR(50),
  create_time     DATETIME,
  update_by       VARCHAR(50),
  update_time     DATETIME,
  del_flag        TINYINT DEFAULT 0
) COMMENT '门店商品档案（收货后自动写入）';
```

---

#### cm_b2b_store_order（门店采购单 / 意向单）

> 门店提交后即生成，付款前可取消。门店只看到自己的订单，不感知供应商信息。

```sql
CREATE TABLE cm_b2b_store_order (
  id                VARCHAR(36)  PRIMARY KEY,
  order_no          VARCHAR(40)  NOT NULL UNIQUE COMMENT '订单编号（平台生成，格式：B2B+日期+序号）',
  store_id          VARCHAR(36)  NOT NULL         COMMENT '门店 ID → cm_b2b_store.id',
  order_status      TINYINT      DEFAULT 0        COMMENT '订单状态（见状态枚举）',
  total_amount      DECIMAL(12,2) NOT NULL        COMMENT '订单总金额（按平台目录价）',
  paid_amount       DECIMAL(12,2) DEFAULT 0       COMMENT '实际支付金额',
  payment_id        VARCHAR(36)                   COMMENT '支付记录 ID → cm_b2b_payment.id',
  payment_time      DATETIME                      COMMENT '支付确认时间',
  payment_method    VARCHAR(20)                   COMMENT '支付方式：WECHAT/ALIPAY/TONGLIAN/OFFLINE',
  delivery_address  VARCHAR(500)                  COMMENT '收货地址（JSON 快照）',
  remark            VARCHAR(500)                  COMMENT '门店备注',
  cancel_reason     VARCHAR(200)                  COMMENT '取消原因',
  cancel_time       DATETIME                      COMMENT '取消时间',
  expired_time      DATETIME                      COMMENT '待支付超时时间（默认下单后 24h）',
  create_by         VARCHAR(50),
  create_time       DATETIME,
  update_by         VARCHAR(50),
  update_time       DATETIME,
  del_flag          TINYINT DEFAULT 0
) COMMENT '门店采购单（意向单，付款前可取消）';

-- 订单状态枚举：
-- 0 = 待支付
-- 1 = 已支付，待集采
-- 2 = 集采中（已进入集采单）
-- 3 = 发货中
-- 4 = 部分收货
-- 5 = 已完成（全部收货确认）
-- 6 = 已取消
-- 7 = 退款中
-- 8 = 已退款
```

---

#### cm_b2b_store_order_item（门店订单明细）

```sql
CREATE TABLE cm_b2b_store_order_item (
  id                  VARCHAR(36)  PRIMARY KEY,
  store_order_id      VARCHAR(36)  NOT NULL    COMMENT '所属订单 ID → cm_b2b_store_order.id',
  catalog_id          VARCHAR(36)  NOT NULL    COMMENT '平台目录商品 ID → cm_b2b_platform_catalog.id',
  product_name        VARCHAR(200) NOT NULL    COMMENT '商品名称快照',
  spec                VARCHAR(200)             COMMENT '规格快照',
  unit                VARCHAR(20)  NOT NULL    COMMENT '单位快照',
  quantity            INT          NOT NULL    COMMENT '下单数量',
  catalog_price       DECIMAL(10,2) NOT NULL   COMMENT '刊价快照（下单时目录基础价）',
  actual_price        DECIMAL(10,2) NOT NULL   COMMENT '实际成交价快照（阶梯价计算后）',
  subtotal            DECIMAL(12,2) NOT NULL   COMMENT '小计 = actual_price × quantity',
  collective_item_id  VARCHAR(36)              COMMENT '集采明细 ID（下单时为空，集采单生成后回填）',
  received_qty        INT          DEFAULT 0   COMMENT '已收货数量',
  create_by           VARCHAR(50),
  create_time         DATETIME,
  update_by           VARCHAR(50),
  update_time         DATETIME
) COMMENT '门店订单明细（含价格快照）';
```

---

#### cm_b2b_store_stock（门店虚拟库存）

> 收货确认后系统自动写入，门店只读。

```sql
CREATE TABLE cm_b2b_store_stock (
  id              VARCHAR(36)  PRIMARY KEY,
  store_id        VARCHAR(36)  NOT NULL    COMMENT '门店 ID',
  product_id      VARCHAR(36)  NOT NULL    COMMENT '门店商品档案 ID → cm_b2b_store_product.id',
  catalog_id      VARCHAR(36)              COMMENT '来源平台目录 ID',
  available_qty   INT          DEFAULT 0   COMMENT '可用库存',
  alert_qty       INT          DEFAULT 0   COMMENT '预警阈值（门店自设）',
  last_in_time    DATETIME                 COMMENT '最近入库时间',
  create_by       VARCHAR(50),
  create_time     DATETIME,
  update_by       VARCHAR(50),
  update_time     DATETIME,
  UNIQUE KEY uk_store_product (store_id, product_id)
) COMMENT '门店虚拟库存（收货确认后自动写入）';
```

---

### 3.5 平台端 — 支付

> ⚠️ **当前阶段说明**：第三方支付平台（通联/微信/支付宝）尚未完成对接，**V1 阶段采用"人工确认收款"模式**：门店线下转账后，由平台运营人员在后台手动标记支付成功。表结构按最终形态设计，预留第三方对接字段，待接入时填充。

#### cm_b2b_payment（支付记录）

```sql
CREATE TABLE cm_b2b_payment (
  id                VARCHAR(36)  PRIMARY KEY,
  store_order_id    VARCHAR(36)  NOT NULL    COMMENT '关联门店订单 ID',
  store_id          VARCHAR(36)  NOT NULL    COMMENT '付款门店 ID',
  payment_amount    DECIMAL(12,2) NOT NULL   COMMENT '应付金额',
  actual_amount     DECIMAL(12,2)            COMMENT '实际支付金额（确认后填写）',
  trade_no          VARCHAR(100) UNIQUE      COMMENT '平台内部交易号',
  payment_method    VARCHAR(20)              COMMENT '支付方式：OFFLINE=线下转账（V1），WECHAT/ALIPAY/TONGLIAN 待接入',
  payment_status    TINYINT      DEFAULT 0   COMMENT '0=待支付 1=支付成功 2=支付失败 3=已退款',
  -- ↓ 以下字段 V1 阶段留空，第三方支付接入后启用 ↓
  third_trade_no    VARCHAR(200)             COMMENT '【待接入】第三方平台交易号',
  callback_data     TEXT                     COMMENT '【待接入】第三方回调原始数据（JSON）',
  expire_time       DATETIME                 COMMENT '【待接入】支付码过期时间',
  -- ↑ -----------------------------------------------↑
  paid_time         DATETIME                 COMMENT '支付成功时间',
  confirm_by        VARCHAR(50)              COMMENT 'V1：人工确认人；接入后：系统回调自动填写',
  refund_time       DATETIME                 COMMENT '退款时间',
  refund_amount     DECIMAL(12,2)            COMMENT '退款金额',
  remark            VARCHAR(500)             COMMENT '备注（V1：运营人员填写转账凭证说明等）',
  create_by         VARCHAR(50),
  create_time       DATETIME,
  update_by         VARCHAR(50),
  update_time       DATETIME
) COMMENT 'B2B 支付记录（V1 人工确认，预留第三方对接字段）';
```

---

### 3.6 平台端 — 集采流程

#### cm_b2b_collective_order（集采汇总单）

> 付款确认后，平台将多个门店订单聚合，以平台名义向供应商下采购单。  
> **供应商只看到这张单，不知道背后有几个门店。**

```sql
CREATE TABLE cm_b2b_collective_order (
  id                  VARCHAR(36)  PRIMARY KEY,
  collective_no       VARCHAR(40)  NOT NULL UNIQUE COMMENT '集采单编号（格式：CL+日期+序号）',
  supplier_id         VARCHAR(36)  NOT NULL         COMMENT '目标供应商 ID → cm_b2b_supplier.id',
  order_status        TINYINT      DEFAULT 0        COMMENT '集采单状态（见枚举）',
  total_amount        DECIMAL(12,2) NOT NULL        COMMENT '集采总金额（按供应商报价）',
  order_count         INT          NOT NULL         COMMENT '聚合门店订单数',
  trigger_type        VARCHAR(20)                   COMMENT '触发方式：QTY_THRESHOLD=量阈值 TIME_THRESHOLD=时间兜底 MANUAL=手动',
  remark              VARCHAR(500)                  COMMENT '平台备注',
  confirm_time        DATETIME                      COMMENT '供应商接单时间',
  expected_delivery_date DATE                       COMMENT '预计发货日期',
  create_by           VARCHAR(50),
  create_time         DATETIME,
  update_by           VARCHAR(50),
  update_time         DATETIME,
  del_flag            TINYINT DEFAULT 0
) COMMENT '集采汇总单（平台向供应商下单）';

-- 状态枚举：
-- 0 = 待供应商确认
-- 1 = 供应商已确认
-- 2 = 发货中
-- 3 = 部分发货
-- 4 = 全部发货完成
-- 5 = 已完成（门店全部收货）
-- 6 = 已取消
```

---

#### cm_b2b_collective_order_item（集采明细）

> 每条明细对应一个商品，聚合了多个门店的需求数量。

```sql
CREATE TABLE cm_b2b_collective_order_item (
  id                  VARCHAR(36)  PRIMARY KEY,
  collective_order_id VARCHAR(36)  NOT NULL    COMMENT '集采单 ID → cm_b2b_collective_order.id',
  supplier_id         VARCHAR(36)  NOT NULL    COMMENT '供应商 ID',
  product_id          VARCHAR(36)  NOT NULL    COMMENT '供应商商品 ID → cm_b2b_supplier_product.id',
  catalog_id          VARCHAR(36)              COMMENT '关联平台目录 ID',
  product_name        VARCHAR(200) NOT NULL    COMMENT '商品名称快照',
  unit                VARCHAR(20)  NOT NULL    COMMENT '单位快照',
  total_qty           INT          NOT NULL    COMMENT '汇总采购数量（多门店求和）',
  delivered_qty       INT          DEFAULT 0   COMMENT '已发货数量',
  unit_price          DECIMAL(10,2) NOT NULL   COMMENT '供应商报价单价快照',
  subtotal            DECIMAL(12,2) NOT NULL   COMMENT '小计 = unit_price × total_qty',
  quote_id            VARCHAR(36)              COMMENT '采用的报价单 ID',
  create_by           VARCHAR(50),
  create_time         DATETIME,
  update_by           VARCHAR(50),
  update_time         DATETIME
) COMMENT '集采明细（平台视角）';
```

---

#### cm_b2b_collective_trigger_config（集采触发配置）

> 管理员可配置集采的触发条件阈值。

```sql
CREATE TABLE cm_b2b_collective_trigger_config (
  id                   VARCHAR(36) PRIMARY KEY,
  config_key           VARCHAR(50) NOT NULL UNIQUE COMMENT '配置项标识',
  qty_threshold        INT         DEFAULT 500      COMMENT '量阈值：累计数量达到此值时触发（单商品维度）',
  time_threshold_hours INT         DEFAULT 48       COMMENT '时间阈值：距首笔订单超过 N 小时后强制触发',
  is_active            TINYINT     DEFAULT 1        COMMENT '是否启用 1=启用 0=停用',
  remark               VARCHAR(200)                 COMMENT '备注',
  create_by            VARCHAR(50),
  create_time          DATETIME,
  update_by            VARCHAR(50),
  update_time          DATETIME
) COMMENT '集采触发条件配置';

-- 初始化默认配置
INSERT INTO cm_b2b_collective_trigger_config
  (id, config_key, qty_threshold, time_threshold_hours, remark, create_time)
VALUES
  (UUID(), 'DEFAULT', 500, 48, '默认集采触发配置', NOW());
```

---

### 3.7 平台端 — 履约（发货收货）

#### cm_b2b_delivery（发货收货单）

> 挂载在集采单上，追踪物流履约。V1 以供应商直发门店为主。

```sql
CREATE TABLE cm_b2b_delivery (
  id                    VARCHAR(36)  PRIMARY KEY,
  delivery_no           VARCHAR(40)  NOT NULL UNIQUE COMMENT '发货单编号',
  collective_order_id   VARCHAR(36)  NOT NULL         COMMENT '集采单 ID → cm_b2b_collective_order.id',
  collective_item_id    VARCHAR(36)  NOT NULL         COMMENT '集采明细 ID → cm_b2b_collective_order_item.id',
  store_id              VARCHAR(36)  NOT NULL         COMMENT '收货门店 ID（直发模式）',
  supplier_id           VARCHAR(36)  NOT NULL         COMMENT '发货供应商 ID',
  warehouse_id          VARCHAR(36)                  COMMENT '发货仓库 ID',
  delivery_mode         TINYINT      DEFAULT 1        COMMENT '履约模式 1=供应商直发门店 2=经平台云仓',
  delivery_qty          INT          NOT NULL         COMMENT '本次发货数量',
  received_qty          INT          DEFAULT 0        COMMENT '门店实际收货数量',
  logistics_company     VARCHAR(100)                 COMMENT '物流公司',
  tracking_no           VARCHAR(100)                 COMMENT '快递/物流单号',
  status                TINYINT      DEFAULT 0        COMMENT '0=待发货 1=已发货 2=门店已确认收货 3=异常',
  shipped_time          DATETIME                     COMMENT '发货时间',
  received_time         DATETIME                     COMMENT '收货确认时间',
  receive_remark        VARCHAR(500)                 COMMENT '收货备注（如破损情况）',
  create_by             VARCHAR(50),
  create_time           DATETIME,
  update_by             VARCHAR(50),
  update_time           DATETIME,
  del_flag              TINYINT DEFAULT 0
) COMMENT '发货收货单（V1 供应商直发门店）';
```

---

### 3.8 平台端 — 结算

#### cm_b2b_store_settlement（门店付平台结算单）

> 门店按平台目录价结算，差价由此体现。

```sql
CREATE TABLE cm_b2b_store_settlement (
  id                    VARCHAR(36)  PRIMARY KEY,
  settlement_no         VARCHAR(40)  NOT NULL UNIQUE COMMENT '结算单编号',
  store_id              VARCHAR(36)  NOT NULL         COMMENT '门店 ID',
  store_order_id        VARCHAR(36)  NOT NULL         COMMENT '对应门店订单 ID',
  collective_order_id   VARCHAR(36)                  COMMENT '对应集采单 ID',
  settlement_amount     DECIMAL(12,2) NOT NULL        COMMENT '结算金额（按目录价）',
  commission_amount     DECIMAL(12,2) DEFAULT 0       COMMENT '服务费金额（commission_rate > 0 时计算）',
  total_payable         DECIMAL(12,2) NOT NULL        COMMENT '门店应付合计',
  paid_amount           DECIMAL(12,2) DEFAULT 0       COMMENT '已付金额',
  status                TINYINT      DEFAULT 0        COMMENT '0=待结算 1=已结算 2=已退款',
  settle_time           DATETIME                     COMMENT '结算完成时间',
  create_by             VARCHAR(50),
  create_time           DATETIME,
  update_by             VARCHAR(50),
  update_time           DATETIME,
  del_flag              TINYINT DEFAULT 0
) COMMENT '门店付平台结算单';
```

---

#### cm_b2b_supplier_settlement（平台付供应商结算单）

> 平台按供应商报价结算，差价利润 = 门店结算总额 - 供应商结算总额。

```sql
CREATE TABLE cm_b2b_supplier_settlement (
  id                    VARCHAR(36)  PRIMARY KEY,
  settlement_no         VARCHAR(40)  NOT NULL UNIQUE COMMENT '结算单编号',
  supplier_id           VARCHAR(36)  NOT NULL         COMMENT '供应商 ID',
  collective_order_id   VARCHAR(36)  NOT NULL         COMMENT '集采单 ID',
  settlement_amount     DECIMAL(12,2) NOT NULL        COMMENT '结算金额（按供应商报价）',
  paid_amount           DECIMAL(12,2) DEFAULT 0       COMMENT '已付金额',
  status                TINYINT      DEFAULT 0        COMMENT '0=待付款 1=已付款',
  bank_name             VARCHAR(100)                  COMMENT '收款银行',
  bank_account          VARCHAR(100)                  COMMENT '收款账号',
  settle_time           DATETIME                     COMMENT '打款时间',
  remark                VARCHAR(500),
  create_by             VARCHAR(50),
  create_time           DATETIME,
  update_by             VARCHAR(50),
  update_time           DATETIME,
  del_flag              TINYINT DEFAULT 0
) COMMENT '平台付供应商结算单';
```

---

#### cm_b2b_profit_record（平台差价利润记录）

> 审计用，每完成一笔集采结算后自动生成，差价利润清晰可见。

```sql
CREATE TABLE cm_b2b_profit_record (
  id                      VARCHAR(36)   PRIMARY KEY,
  collective_order_id     VARCHAR(36)   NOT NULL    COMMENT '集采单 ID',
  store_settlement_total  DECIMAL(12,2) NOT NULL    COMMENT '门店侧结算总额（收入）',
  supplier_settlement_total DECIMAL(12,2) NOT NULL  COMMENT '供应商侧结算总额（支出）',
  commission_total        DECIMAL(12,2) DEFAULT 0   COMMENT '服务费总额（commission_rate 产生）',
  gross_profit            DECIMAL(12,2) NOT NULL    COMMENT '毛利润 = 门店总额 - 供应商总额',
  profit_rate             DECIMAL(6,4)              COMMENT '毛利率 = gross_profit / store_settlement_total',
  calc_time               DATETIME     NOT NULL    COMMENT '利润计算时间',
  create_by               VARCHAR(50),
  create_time             DATETIME
) COMMENT '平台差价利润记录（审计）';
```

---

## 四、核心业务流程

### 4.1 供应商入驻流程

```
供应商提交入驻申请（填写信息/上传营业执照）
    → cm_b2b_supplier（status=0 待审）
    → 平台后台审核
        ├── 拒绝：status=2，填写 review_remark
        └── 通过：status=1，系统生成 login_account
                → 供应商可登录，维护商品档案、仓库、报价单
```

### 4.2 门店入驻流程

```
门店提交入驻申请
    → cm_b2b_store（status=0 待审）
    → 平台后台审核通过（status=1）
    → 门店可登录，浏览平台目录，发起采购
```

### 4.3 价格发布流程（平台操作）

```
供应商提交报价单（cm_b2b_supplier_quote + 阶梯 cm_b2b_supplier_quote_tier）
    → 平台审核报价（quote.status = 1 生效）
    → 平台参考报价，建立/更新平台商品目录（cm_b2b_platform_catalog）
        ├── 设置门店侧阶梯价（cm_b2b_platform_catalog_tier）
        ├── 设置 preferred_quote_id（选优供应商）
        └── 上架（status=1）→ 门店可见
```

### 4.4 订单流转（核心主流程）

```
【1】门店下单
   门店浏览平台目录 → 填写采购数量 → 提交
     → 查询阶梯价，计算实际成交价
     → 生成 cm_b2b_store_order（status=0 待支付）
     → 生成 cm_b2b_store_order_item（collective_item_id 为空）
     → 锁定供应商可售库存：cm_b2b_supplier_stock.locked_qty += qty
     → 写入 cm_b2b_stock_log（LOCK）
     → 创建 cm_b2b_payment，生成第三方交易码
     → 订单 24h 内未付款自动取消（定时任务）

【2】门店支付（V1：人工确认模式）
   ─── V1 当前实现 ───────────────────────────────────
   门店线下转账给平台（银行转账/对公账户）
     → 平台运营人员在后台查看待支付订单
     → 核实收款后，手动调用"确认收款"操作
     → cm_b2b_payment（status=1，confirm_by=操作人，paid_time=当前时间）
     → 更新 cm_b2b_store_order（status=1 已支付待集采，payment_time 填写）
     → 进入集采汇聚判断（见第六章）

   ─── 待接入：第三方支付（预留，接口骨架已建） ────────────
   门店通过第三方渠道（通联/微信/支付宝）完成支付
     → 第三方异步回调 → /b2b/payment/callback/{channel}
     → 验签 → cm_b2b_payment（status=1，third_trade_no，callback_data 填写）
     → 更新 cm_b2b_store_order（status=1）→ 触发集采判断
   ──────────────────────────────────────────────────

【3】集采汇聚（触发后）
   平台系统或定时任务扫描待集采订单
     → 按商品 + 供应商维度聚合数量
     → 若满足触发条件：
         → 生成 cm_b2b_collective_order（trigger_type 标注原因）
         → 生成 cm_b2b_collective_order_item（汇总数量，锁定供应商报价）
         → 回填 cm_b2b_store_order_item.collective_item_id
         → 更新 cm_b2b_store_order（status=2 集采中）

【4】供应商接单与发货
   平台通知供应商（站内消息/短信）
     → 供应商确认接单：cm_b2b_collective_order（status=1 已确认）
     → 供应商按 cm_b2b_delivery 分发发货单（每个门店一条）
     → 填写物流信息（logistics_company, tracking_no）
     → 更新 cm_b2b_delivery（status=1 已发货）
     → 正式扣减库存：supplier_stock.available_qty -= qty, locked_qty -= qty
     → 写入 cm_b2b_stock_log（DEDUCT）

【5】门店收货确认
   门店确认收货
     → 更新 cm_b2b_delivery（status=2 已确认，received_qty，received_time）
     → 更新 cm_b2b_store_order_item.received_qty
     → 门店库存写入/更新：cm_b2b_store_stock.available_qty += received_qty
     → 自动在 cm_b2b_store_product 写入商品档案（若不存在）
     → 若所有明细收货完成：更新 cm_b2b_store_order（status=5 已完成）
     → 触发结算生成（见步骤 6）

【6】结算生成（收货完成后触发）
   → 生成 cm_b2b_store_settlement（门店付平台，按目录价）
   → 生成 cm_b2b_supplier_settlement（平台付供应商，按报价）
   → 生成 cm_b2b_profit_record（差价利润审计）
```

### 4.5 订单取消流程

```
【付款前取消】
   门店/系统（超时）取消
     → cm_b2b_store_order（status=6 已取消）
     → 归还锁定库存：locked_qty -= qty
     → 写入 cm_b2b_stock_log（UNLOCK）

【付款后取消（异常场景）】
   需人工介入
     → 平台审批取消
     → 触发退款流程：cm_b2b_payment（status=3 已退款）
     → 归还锁定库存
```

---

## 五、API 接口设计

> 网关路由前缀：`/b2b/**`  
> 认证：统一走 JeecgBoot Token（X-Access-Token 请求头）  
> 响应格式：`{"code":200, "message":"成功", "result":{...}}`

---

### 5.1 供应商管理接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/b2b/supplier/apply` | 供应商入驻申请 | 公开（无 Token） |
| GET  | `/b2b/supplier/list` | 供应商列表（分页） | 平台管理员 |
| GET  | `/b2b/supplier/{id}` | 供应商详情 | 平台/供应商本人 |
| PUT  | `/b2b/supplier/review` | 审核入驻申请 | 平台管理员 |
| PUT  | `/b2b/supplier/update` | 更新供应商信息 | 供应商本人 |

### 5.2 供应商商品档案接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/b2b/supplier/product/add` | 新增商品档案 | 供应商 |
| PUT  | `/b2b/supplier/product/edit` | 修改商品档案 | 供应商 |
| GET  | `/b2b/supplier/product/list` | 商品列表（分页） | 供应商 |
| DELETE | `/b2b/supplier/product/{id}` | 删除（逻辑删除） | 供应商 |

### 5.3 供应商报价接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/b2b/supplier/quote/submit` | 提交报价单（含阶梯） | 供应商 |
| GET  | `/b2b/supplier/quote/list` | 报价列表 | 供应商/平台 |
| PUT  | `/b2b/supplier/quote/review` | 审核报价单 | 平台管理员 |
| PUT  | `/b2b/supplier/quote/withdraw/{id}` | 撤回报价 | 供应商 |

### 5.4 平台商品目录接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/b2b/catalog/add` | 新建平台目录商品 | 平台管理员 |
| PUT  | `/b2b/catalog/edit` | 编辑目录商品 | 平台管理员 |
| PUT  | `/b2b/catalog/shelf/{id}` | 上/下架操作 | 平台管理员 |
| GET  | `/b2b/catalog/list` | 目录列表（门店侧，含阶梯价） | 门店 |
| GET  | `/b2b/catalog/detail/{id}` | 商品详情（门店侧） | 门店 |
| GET  | `/b2b/catalog/admin/list` | 后台管理列表（含供应商信息） | 平台管理员 |

### 5.5 库存管理接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/b2b/stock/replenish` | 供应商申报补货 | 供应商 |
| GET  | `/b2b/stock/supplier/list` | 查询可售库存列表 | 供应商/平台 |
| GET  | `/b2b/stock/log` | 库存变动日志 | 平台管理员 |

### 5.6 门店管理接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/b2b/store/apply` | 门店入驻申请 | 公开 |
| GET  | `/b2b/store/list` | 门店列表 | 平台管理员 |
| PUT  | `/b2b/store/review` | 审核门店入驻 | 平台管理员 |
| GET  | `/b2b/store/stock/list` | 门店虚拟库存查询 | 门店 |
| GET  | `/b2b/store/product/list` | 门店商品档案列表 | 门店 |

### 5.7 门店订单接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/b2b/store/order/create` | 创建门店采购单 | 门店 |
| GET  | `/b2b/store/order/list` | 订单列表（分页） | 门店 |
| GET  | `/b2b/store/order/detail/{id}` | 订单详情 | 门店 |
| PUT  | `/b2b/store/order/cancel/{id}` | 取消订单（付款前） | 门店 |
| PUT  | `/b2b/store/order/confirm-receive` | 确认收货 | 门店 |
| GET  | `/b2b/store/order/admin/list` | 后台订单管理列表 | 平台管理员 |

### 5.8 支付接口

> ⚠️ **V1 仅实现人工确认接口**，第三方渠道接口建立骨架但方法体留空，注释标注 `TODO: 接入第三方支付后实现`。

**V1 已实现：**

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/b2b/payment/create` | 创建支付记录（返回应付金额和收款账号信息） | 门店 |
| PUT  | `/b2b/payment/manual/confirm` | **人工确认收款**（核实转账后标记支付成功） | 平台管理员 |
| GET  | `/b2b/payment/query/{orderNo}` | 查询支付状态 | 门店/平台管理员 |
| GET  | `/b2b/payment/pending/list` | 待确认收款列表（运营工作台） | 平台管理员 |

**待接入（骨架预留，TODO 注释）：**

| 方法 | 路径 | 说明 | 状态 |
|------|------|------|------|
| POST | `/b2b/payment/callback/tonglian` | 通联支付回调 | `TODO` |
| POST | `/b2b/payment/callback/wechat` | 微信支付回调 | `TODO` |
| POST | `/b2b/payment/callback/alipay` | 支付宝回调 | `TODO` |

### 5.9 集采管理接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET  | `/b2b/collective/pending-orders` | **待集采订单列表**（按商品分组，含累计数量/首笔时间/距自动触发剩余时间） | 平台管理员 |
| POST | `/b2b/collective/trigger` | **手动发起集采**（支持按商品或按订单列表两种模式，见 6.4 节） | 平台管理员 |
| GET  | `/b2b/collective/list` | 集采单列表（分页，含状态筛选） | 平台管理员 |
| GET  | `/b2b/collective/detail/{id}` | 集采单详情（含门店分配明细） | 平台管理员/供应商 |
| PUT  | `/b2b/collective/supplier/confirm/{id}` | 供应商确认接单 | 供应商 |
| POST | `/b2b/collective/delivery/ship` | 供应商录入发货信息 | 供应商 |
| GET  | `/b2b/collective/config` | 查询自动触发配置 | 平台管理员 |
| PUT  | `/b2b/collective/config` | 更新自动触发配置（阈值/时间/开关） | 平台管理员 |

### 5.10 结算接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET  | `/b2b/settlement/store/list` | 门店结算单列表 | 平台管理员/门店 |
| GET  | `/b2b/settlement/supplier/list` | 供应商结算单列表 | 平台管理员/供应商 |
| PUT  | `/b2b/settlement/supplier/pay/{id}` | 平台确认付款给供应商 | 平台管理员 |
| GET  | `/b2b/profit/list` | 差价利润记录列表 | 平台管理员 |
| GET  | `/b2b/profit/summary` | 利润汇总统计 | 平台管理员 |

---

## 六、集采汇聚触发机制

### 6.1 三种触发方式总览

| 触发方式 | 触发者 | trigger_type 值 | 说明 |
|---------|--------|----------------|------|
| **量阈值自动** | 系统定时任务 | `QTY_THRESHOLD` | 同一商品累计待集采数量 ≥ 配置阈值 |
| **时间兜底自动** | 系统定时任务 | `TIME_THRESHOLD` | 距首笔已付款订单超过 N 小时 |
| **运营手动** | 平台运营人员 | `MANUAL` | 后台点击"发起集采"，主动选择商品/订单范围 |

---

### 6.2 自动触发条件（满足任意一个即触发）

| 条件 | 说明 | 配置项 |
|------|------|--------|
| **条件 A：量阈值** | 同一商品（catalog_id）已付款待集采的累计数量 ≥ qty_threshold | `cm_b2b_collective_trigger_config.qty_threshold` 默认 500 |
| **条件 B：时间兜底** | 距该商品最早的已付款订单时间 ≥ time_threshold_hours | `cm_b2b_collective_trigger_config.time_threshold_hours` 默认 48h |

### 6.3 自动触发流程

```
定时任务（每小时整点执行，CRON: 0 0 * * * ?）
  │
  ├─ 查询所有 status=1（已支付待集采）的门店订单明细，按 catalog_id 分组
  │
  ├─ 对每个 catalog_id：
  │    ├─ 累计总量 ≥ qty_threshold？        → 触发，trigger_type = QTY_THRESHOLD
  │    └─ 首笔订单距今 ≥ time_threshold_h？ → 触发，trigger_type = TIME_THRESHOLD
  │         （两个条件同时满足时，优先标记为 QTY_THRESHOLD）
  │
  └─ 触发后执行聚合逻辑（与手动触发共用同一 service 方法）：
       ├─ 查询 preferred_quote_id 对应的供应商
       ├─ 按汇总数量匹配 cm_b2b_supplier_quote_tier，取阶梯单价
       ├─ 生成 cm_b2b_collective_order + item
       ├─ 回填所有相关 cm_b2b_store_order_item.collective_item_id
       └─ 更新 cm_b2b_store_order.status = 2（集采中）
```

---

### 6.4 手动触发流程（运营后台）

#### 操作入口

后台"集采管理 → 待集采订单"页面，运营人员可查看**尚未进入集采的已付款订单**，并按需手动发起集采。

#### 手动触发操作逻辑

```
【操作方式一：按商品触发】
  运营人员在待集采订单列表，选择某个商品（catalog_id）
    → 点击"对此商品发起集采"
    → 系统展示弹窗：
        当前该商品待集采门店数：X 家
        当前累计数量：Y 箱
        当前优选供应商：XXX（报价 ZZ 元，可在此处临时切换）
    → 确认后调用 POST /b2b/collective/trigger
        body: { catalogId: "xxx", triggerType: "MANUAL", supplierQuoteId: "yyy"（可选覆盖） }
    → 系统生成集采单，trigger_type = MANUAL，操作人记录在 create_by

【操作方式二：按订单批量触发】
  运营人员勾选多条门店订单（跨商品）
    → 点击"批量发起集采"
    → 系统按商品自动分组，每组生成一张集采单
    → 弹窗确认聚合预览后执行
        body: { orderIds: ["id1","id2",...], triggerType: "MANUAL" }
```

#### 手动触发 API

```
POST /b2b/collective/trigger
权限：平台管理员

Request Body（按商品触发）：
{
  "triggerMode": "BY_CATALOG",        // BY_CATALOG=按商品 | BY_ORDERS=按订单列表
  "catalogId": "xxx",                 // triggerMode=BY_CATALOG 时必填
  "orderIds": ["id1", "id2"],         // triggerMode=BY_ORDERS 时必填
  "supplierQuoteId": "yyy",           // 可选，不填时使用 preferred_quote_id
  "remark": "运营备注"
}

Response：
{
  "code": 200,
  "result": {
    "collectiveOrders": [             // 生成的集采单列表（可能多张）
      { "id": "...", "collectiveNo": "CL20241201001", "supplierName": "xxx", "totalQty": 450 }
    ]
  }
}
```

#### 手动触发的专属后台列表接口

```
GET /b2b/collective/pending-orders
权限：平台管理员
说明：查询当前所有"已付款待集采"订单，按商品分组，展示每组的累计数量、首笔时间、距自动触发剩余时间
```

---

### 6.5 特殊场景处理

| 场景 | 处理方式 |
|------|---------|
| 触发时供应商报价已过期 | 暂停集采，在后台标红提示，等待运营人员手动选择替代供应商后重新触发 |
| 触发时可售库存不足 | 按当前可用量部分集采，剩余订单继续保持 status=1 等待下一轮 |
| 手动触发选择了非优选供应商 | 记录 `supplierQuoteId` 覆盖，集采单备注说明变更原因 |
| 多商品同一供应商 | 手动触发时后台弹窗提示是否合并为一张集采单；自动触发默认分单（逐商品） |
| 重复触发保护 | 服务层加幂等检查：同一 catalog_id 若已存在 status=0/1/2 的集采单且有未完成明细，则拒绝重复生成 |

---

## 七、代码工程结构

```
cm-server-cloud/
└── cm-cloud-b2b/
    ├── pom.xml
    └── src/main/java/org/jeecg/
        ├── B2bCloudApplication.java              启动类
        │
        ├── b2b/
        │   ├── common/                           公共工具
        │   │   ├── enums/                        状态枚举类
        │   │   │   ├── OrderStatusEnum.java
        │   │   │   ├── CollectiveOrderStatusEnum.java
        │   │   │   ├── DeliveryStatusEnum.java
        │   │   │   └── PaymentStatusEnum.java
        │   │   ├── util/
        │   │   │   ├── OrderNoGenerator.java     订单号生成（雪花ID）
        │   │   │   └── PriceTierCalculator.java  阶梯价计算工具
        │   │   └── constant/
        │   │       └── B2bConstants.java
        │   │
        │   ├── supplier/                         ── 供应商端
        │   │   ├── entity/
        │   │   │   ├── CmB2bSupplier.java
        │   │   │   ├── CmB2bSupplierProduct.java
        │   │   │   ├── CmB2bSupplierWarehouse.java
        │   │   │   ├── CmB2bSupplierQuote.java
        │   │   │   └── CmB2bSupplierQuoteTier.java
        │   │   ├── mapper/
        │   │   ├── service/
        │   │   │   ├── ICmB2bSupplierService.java
        │   │   │   ├── ICmB2bSupplierProductService.java
        │   │   │   ├── ICmB2bSupplierQuoteService.java
        │   │   │   └── impl/
        │   │   └── controller/
        │   │       ├── CmB2bSupplierController.java
        │   │       ├── CmB2bSupplierProductController.java
        │   │       └── CmB2bSupplierQuoteController.java
        │   │
        │   ├── catalog/                          ── 平台商品目录
        │   │   ├── entity/
        │   │   │   ├── CmB2bPlatformCatalog.java
        │   │   │   └── CmB2bPlatformCatalogTier.java
        │   │   ├── mapper/
        │   │   ├── service/
        │   │   └── controller/
        │   │       └── CmB2bPlatformCatalogController.java
        │   │
        │   ├── stock/                            ── 库存管理
        │   │   ├── entity/
        │   │   │   ├── CmB2bSupplierStock.java
        │   │   │   └── CmB2bStockLog.java
        │   │   ├── mapper/
        │   │   ├── service/
        │   │   │   ├── ICmB2bStockService.java   核心：锁定/解锁/扣减
        │   │   │   └── impl/
        │   │   └── controller/
        │   │
        │   ├── store/                            ── 门店端
        │   │   ├── entity/
        │   │   │   ├── CmB2bStore.java
        │   │   │   ├── CmB2bStoreProduct.java
        │   │   │   ├── CmB2bStoreOrder.java
        │   │   │   ├── CmB2bStoreOrderItem.java
        │   │   │   └── CmB2bStoreStock.java
        │   │   ├── mapper/
        │   │   ├── service/
        │   │   │   ├── ICmB2bStoreOrderService.java  下单/取消/收货
        │   │   │   └── impl/
        │   │   └── controller/
        │   │       ├── CmB2bStoreController.java
        │   │       └── CmB2bStoreOrderController.java
        │   │
        │   ├── payment/                          ── 支付
        │   │   ├── entity/
        │   │   │   └── CmB2bPayment.java
        │   │   ├── service/
        │   │   │   ├── ICmB2bPaymentService.java
        │   │   │   └── impl/
        │   │   │       ├── ManualB2bPaymentServiceImpl.java    V1：人工确认收款（已实现）
        │   │   │       ├── TongLianB2bPaymentServiceImpl.java  TODO: 待接入通联
        │   │   │       ├── WechatB2bPaymentServiceImpl.java    TODO: 待接入微信
        │   │   │       └── AlipayB2bPaymentServiceImpl.java    TODO: 待接入支付宝
        │   │   └── controller/
        │   │       └── CmB2bPaymentController.java
        │   │
        │   ├── collective/                       ── 集采流程
        │   │   ├── entity/
        │   │   │   ├── CmB2bCollectiveOrder.java
        │   │   │   ├── CmB2bCollectiveOrderItem.java
        │   │   │   ├── CmB2bDelivery.java
        │   │   │   └── CmB2bCollectiveTriggerConfig.java
        │   │   ├── job/
        │   │   │   └── CollectiveTriggerJob.java  定时任务（每小时）
        │   │   ├── service/
        │   │   │   ├── ICmB2bCollectiveOrderService.java
        │   │   │   ├── ICmB2bDeliveryService.java
        │   │   │   └── impl/
        │   │   └── controller/
        │   │       ├── CmB2bCollectiveOrderController.java
        │   │       └── CmB2bDeliveryController.java
        │   │
        │   └── settlement/                       ── 结算
        │       ├── entity/
        │       │   ├── CmB2bStoreSettlement.java
        │       │   ├── CmB2bSupplierSettlement.java
        │       │   └── CmB2bProfitRecord.java
        │       ├── service/
        │       │   └── ICmB2bSettlementService.java
        │       └── controller/
        │           └── CmB2bSettlementController.java
        │
        └── interceptor/                          请求拦截（复用 supply 模式）
```

---

## 八、与现有模块集成点

### 8.1 集成方式总览

| 集成点 | 方向 | 方式 | 说明 |
|--------|------|------|------|
| 权限/用户 | B2B → System | Feign | B2B 供应商/门店账号权限通过 cm-system 管理 |
| 供应商基础信息 | B2B → Supply | Feign（只读） | 快速关联已审批的 supply 供应商，`supply_source_id` 字段 |
| 支付回调通知 | B2B → Shop | Feign（可选） | 复用 Shop 的微信/支付宝 AppID 配置 |
| 网关路由 | Gateway → B2B | 配置 | 新增路由规则 |
| 定时任务 | System → B2B | Feign | cm-system 调度 CollectiveTriggerJob（或 B2B 自主 @Scheduled） |

### 8.2 网关路由配置新增

```yaml
# cm-cloud-gateway 配置文件新增
- id: cm-cloud-b2b
  uri: lb://cm-cloud-b2b
  predicates:
    - Path=/b2b/**
  filters:
    - StripPrefix=0
```

### 8.3 Nacos 配置新增

在 `jeecg-dev.yaml` 中新增 B2B 服务的特有配置：

```yaml
b2b:
  collective:
    qty-threshold: 500          # 集采量阈值默认值
    time-threshold-hours: 48    # 时间兜底阈值
    job-cron: "0 0 * * * ?"     # 集采定时任务 CRON（每小时整点）
  payment:
    expire-minutes: 1440        # 支付超时分钟数（24h）
  order:
    auto-cancel-hours: 24       # 待支付订单自动取消小时数
```

### 8.4 不影响现有功能的保障

- **零修改原则**：不修改 cm_shop_*、cm_supply_*、cm_inventory_* 任何现有表
- **独立事务**：B2B 业务数据库操作均在 `cm-cloud-b2b` 服务内，不引入跨服务分布式事务（V1 阶段）
- **Feign 调用只读**：对其他服务只做查询，不触发写操作

---

## 九、配置与部署

### 9.1 pom.xml 主要依赖

```xml
<dependencies>
    <dependency>
        <groupId>org.jeecgframework.boot</groupId>
        <artifactId>jeecg-boot-starter-cloud</artifactId>
    </dependency>
    <dependency>
        <groupId>org.jeecgframework.boot</groupId>
        <artifactId>cm-boot-base-core</artifactId>
    </dependency>
    <dependency>
        <groupId>org.jeecgframework.boot</groupId>
        <artifactId>cm-system-cloud-api</artifactId>
    </dependency>
    <!-- Redisson 分布式锁（库存扣减防并发）-->
    <dependency>
        <groupId>org.redisson</groupId>
        <artifactId>redisson-spring-boot-starter</artifactId>
    </dependency>
</dependencies>
```

### 9.2 启动类

```java
package org.jeecg;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {"org.jeecg"})
@MapperScan("org.jeecg.b2b.**.mapper")
public class B2bCloudApplication {
    public static void main(String[] args) {
        SpringApplication.run(B2bCloudApplication.class, args);
    }
}
```

### 9.3 application.yml 核心配置

```yaml
server:
  port: 7015
spring:
  application:
    name: cm-cloud-b2b
  cloud:
    nacos:
      discovery:
        server-addr: ${NACOS_HOST:127.0.0.1}:8848
      config:
        server-addr: ${NACOS_HOST:127.0.0.1}:8848
        file-extension: yaml
        shared-configs:
          - data-id: jeecg-dev.yaml
            refresh: true
```

### 9.4 关键并发控制

库存扣减使用 **Redisson 分布式锁** 防止超卖：

```java
// 锁粒度：supplier_id + product_id
String lockKey = "b2b:stock:lock:" + supplierId + ":" + productId;
RLock lock = redissonClient.getLock(lockKey);
try {
    lock.lock(5, TimeUnit.SECONDS);
    // 执行 available_qty 扣减 + stock_log 写入
} finally {
    lock.unlock();
}
```

---

## 附录：表名汇总

| 分类 | 表名 | 说明 |
|------|------|------|
| 供应商端 | cm_b2b_supplier | 供应商主表 |
| | cm_b2b_supplier_product | 供应商商品档案 |
| | cm_b2b_supplier_warehouse | 供应商实际仓库 |
| | cm_b2b_supplier_quote | 供应商报价单（内部价） |
| | cm_b2b_supplier_quote_tier | 供应商报价阶梯 |
| 平台目录 | cm_b2b_platform_catalog | 平台商品目录（外部价） |
| | cm_b2b_platform_catalog_tier | 平台目录阶梯价 |
| 库存 | cm_b2b_supplier_stock | 供应商可售库存虚拟账本 |
| | cm_b2b_stock_log | 库存变动日志 |
| 门店端 | cm_b2b_store | 门店主表 |
| | cm_b2b_store_product | 门店商品档案 |
| | cm_b2b_store_order | 门店采购单（意向单） |
| | cm_b2b_store_order_item | 门店订单明细 |
| | cm_b2b_store_stock | 门店虚拟库存 |
| 支付 | cm_b2b_payment | 支付记录 |
| 集采流程 | cm_b2b_collective_order | 集采汇总单 |
| | cm_b2b_collective_order_item | 集采明细 |
| | cm_b2b_collective_trigger_config | 集采触发配置 |
| | cm_b2b_delivery | 发货收货单 |
| 结算 | cm_b2b_store_settlement | 门店付平台结算 |
| | cm_b2b_supplier_settlement | 平台付供应商结算 |
| | cm_b2b_profit_record | 差价利润记录（审计） |

**合计新建：20 张表，0 张修改现有表**
