-- ============================================================
-- B2B 集采模块数据库初始化脚本
-- 数据库：cm_tourism_business（复用现有库，表前缀 cm_b2b_）
-- 版本：v1.0
-- 说明：新建 20 张表，不修改任何现有表
-- ============================================================

-- ============================================================
-- 供应商端（5张表）
-- ============================================================

CREATE TABLE IF NOT EXISTS `cm_b2b_supplier` (
  `id`               VARCHAR(36)   NOT NULL COMMENT '主键 UUID',
  `supplier_name`    VARCHAR(100)  NOT NULL COMMENT '供应商名称（公司名）',
  `auth_type`        VARCHAR(20)   DEFAULT NULL COMMENT '认证类型 PERSONAL/MERCHANT/SUPPLIER',
  `logo_id`          VARCHAR(255)  DEFAULT NULL COMMENT 'logo文件ID或URL',
  `store_type`       TINYINT       DEFAULT NULL COMMENT '供应商店铺类别 1=普通 2=自营 3=文旅优选',
  `main_category`    VARCHAR(100)  DEFAULT NULL COMMENT '主营类别',
  `contact_person`   VARCHAR(50)   NOT NULL COMMENT '联系人姓名',
  `contact_phone`    VARCHAR(20)   NOT NULL COMMENT '联系电话',
  `contact_email`    VARCHAR(100)  DEFAULT NULL COMMENT '联系邮箱',
  `province`         VARCHAR(50)   DEFAULT NULL COMMENT '省份',
  `city`             VARCHAR(50)   DEFAULT NULL COMMENT '城市',
  `address`          VARCHAR(255)  DEFAULT NULL COMMENT '详细地址',
  `business_license` VARCHAR(255)  DEFAULT NULL COMMENT '营业执照图片 URL',
  `category_ids`     VARCHAR(500)  DEFAULT NULL COMMENT '经营品类（多个，逗号分隔）',
  `bank_account`     VARCHAR(100)  DEFAULT NULL COMMENT '银行账号',
  `bank_name`        VARCHAR(100)  DEFAULT NULL COMMENT '开户行',
  `bank_no`          VARCHAR(100)  DEFAULT NULL COMMENT '开户行号',
  `description`      VARCHAR(1000) DEFAULT NULL COMMENT '简介',
  `store_photos`     TEXT          DEFAULT NULL COMMENT '店铺照片，多张',
  `map_address`      VARCHAR(255)  DEFAULT NULL COMMENT '地图地址',
  `coordinate`       VARCHAR(100)  DEFAULT NULL COMMENT '地图坐标',
  `status`           TINYINT       NOT NULL DEFAULT 0 COMMENT '入驻状态 0=待审 1=已通过 2=已拒绝 3=已停用',
  `review_status`    TINYINT       DEFAULT 0 COMMENT '审核状态 0=待审核 1=审核通过 2=审核拒绝',
  `operation_status` TINYINT       DEFAULT 0 COMMENT '业务状态 0=待启用 1=启用 2=停用',
  `apply_source`     VARCHAR(30)   DEFAULT NULL COMMENT '申请来源 LOGIN/QR_CODE/PUBLIC_FORM',
  `claim_token`      VARCHAR(100)  DEFAULT NULL COMMENT '认领令牌摘要',
  `claim_expire_time` DATETIME     DEFAULT NULL COMMENT '认领令牌过期时间',
  `review_remark`    VARCHAR(500)  DEFAULT NULL COMMENT '审核备注',
  `reviewer`         VARCHAR(50)   DEFAULT NULL COMMENT '审核人',
  `review_time`      DATETIME      DEFAULT NULL COMMENT '审核时间',
  `login_account`    VARCHAR(100)  DEFAULT NULL COMMENT '登录账号（平台分配）',
  `supply_source_id` VARCHAR(36)   DEFAULT NULL COMMENT '关联 cm_supply_supplier.id（可选）',
  `credit_limit`     DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '信用额度（预留）',
  `create_by`        VARCHAR(50)   DEFAULT NULL,
  `create_time`      DATETIME      DEFAULT NULL,
  `update_by`        VARCHAR(50)   DEFAULT NULL,
  `update_time`      DATETIME      DEFAULT NULL,
  `del_flag`         TINYINT       NOT NULL DEFAULT 0 COMMENT '0=正常 1=删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_login_account` (`login_account`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='B2B 供应商主表';

CREATE TABLE IF NOT EXISTS `cm_b2b_merchant_user` (
  `id`            VARCHAR(36)  NOT NULL COMMENT '主键 UUID',
  `merchant_type` VARCHAR(20)  NOT NULL COMMENT '商户类型 SUPPLIER/STORE',
  `merchant_id`   VARCHAR(36)  NOT NULL COMMENT '主体ID',
  `user_id`       VARCHAR(36)  DEFAULT NULL COMMENT '系统用户ID',
  `username`      VARCHAR(100) DEFAULT NULL COMMENT '系统用户名',
  `phone`         VARCHAR(20)  DEFAULT NULL COMMENT '绑定手机号',
  `member_role`   VARCHAR(20)  NOT NULL DEFAULT 'OWNER' COMMENT '成员角色 OWNER/ADMIN/STAFF',
  `bind_status`   TINYINT      NOT NULL DEFAULT 0 COMMENT '绑定状态 0=待审核/待绑定 1=已绑定 2=已拒绝/解绑',
  `bind_time`     DATETIME     DEFAULT NULL COMMENT '绑定时间',
  `create_by`     VARCHAR(50)  DEFAULT NULL,
  `create_time`   DATETIME     DEFAULT NULL,
  `update_by`     VARCHAR(50)  DEFAULT NULL,
  `update_time`   DATETIME     DEFAULT NULL,
  `del_flag`      TINYINT      NOT NULL DEFAULT 0 COMMENT '删除标志 0=正常 1=删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_merchant_user_role` (`merchant_type`, `merchant_id`, `user_id`, `member_role`, `del_flag`),
  KEY `idx_user_type_status` (`user_id`, `merchant_type`, `bind_status`),
  KEY `idx_merchant_type_id` (`merchant_type`, `merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='B2B主体账号绑定关系';

CREATE TABLE IF NOT EXISTS `cm_b2b_supplier_product` (
  `id`            VARCHAR(36)   NOT NULL COMMENT '主键 UUID',
  `supplier_id`   VARCHAR(36)   NOT NULL COMMENT '所属供应商 ID → cm_b2b_supplier.id',
  `product_name`  VARCHAR(200)  NOT NULL COMMENT '商品名称',
  `brand`         VARCHAR(100)  DEFAULT NULL COMMENT '品牌',
  `spec`          VARCHAR(200)  DEFAULT NULL COMMENT '规格型号（如：500ml×24瓶/箱）',
  `unit`          VARCHAR(20)   NOT NULL COMMENT '计量单位（箱/件/kg）',
  `barcode`       VARCHAR(100)  DEFAULT NULL COMMENT '商品条码/EAN',
  `category_id`   VARCHAR(36)   DEFAULT NULL COMMENT '商品分类 ID',
  `images`        TEXT          DEFAULT NULL COMMENT '商品图片 JSON 数组',
  `description`   TEXT          DEFAULT NULL COMMENT '商品描述',
  `status`        TINYINT       NOT NULL DEFAULT 1 COMMENT '状态 1=启用 0=停用',
  `create_by`     VARCHAR(50)   DEFAULT NULL,
  `create_time`   DATETIME      DEFAULT NULL,
  `update_by`     VARCHAR(50)   DEFAULT NULL,
  `update_time`   DATETIME      DEFAULT NULL,
  `del_flag`      TINYINT       NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商商品档案';

CREATE TABLE IF NOT EXISTS `cm_b2b_supplier_warehouse` (
  `id`              VARCHAR(36)   NOT NULL COMMENT '主键 UUID',
  `supplier_id`     VARCHAR(36)   NOT NULL COMMENT '所属供应商 ID',
  `warehouse_name`  VARCHAR(100)  NOT NULL COMMENT '仓库名称',
  `province`        VARCHAR(50)   DEFAULT NULL COMMENT '省份',
  `city`            VARCHAR(50)   DEFAULT NULL COMMENT '城市',
  `address`         VARCHAR(255)  NOT NULL COMMENT '详细地址',
  `contact_person`  VARCHAR(50)   DEFAULT NULL COMMENT '仓库联系人',
  `contact_phone`   VARCHAR(20)   DEFAULT NULL COMMENT '联系电话',
  `is_default`      TINYINT       NOT NULL DEFAULT 0 COMMENT '是否默认发货仓 1=是',
  `status`          TINYINT       NOT NULL DEFAULT 1 COMMENT '状态 1=启用 0=停用',
  `create_by`       VARCHAR(50)   DEFAULT NULL,
  `create_time`     DATETIME      DEFAULT NULL,
  `update_by`       VARCHAR(50)   DEFAULT NULL,
  `update_time`     DATETIME      DEFAULT NULL,
  `del_flag`        TINYINT       NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商实际仓库（物理发货地登记）';

CREATE TABLE IF NOT EXISTS `cm_b2b_supplier_quote` (
  `id`              VARCHAR(36)    NOT NULL COMMENT '主键 UUID',
  `supplier_id`     VARCHAR(36)    NOT NULL COMMENT '供应商 ID',
  `product_id`      VARCHAR(36)    NOT NULL COMMENT '商品 ID → cm_b2b_supplier_product.id',
  `min_order_qty`   INT            NOT NULL COMMENT '最低起订量',
  `base_price`      DECIMAL(10,2)  NOT NULL COMMENT '基础单价（无阶梯时生效，含税）',
  `currency`        VARCHAR(10)    NOT NULL DEFAULT 'CNY' COMMENT '币种',
  `valid_from`      DATE           NOT NULL COMMENT '报价有效期开始',
  `valid_to`        DATE           NOT NULL COMMENT '报价有效期结束',
  `lead_time_days`  INT            NOT NULL DEFAULT 3 COMMENT '备货周期（天）',
  `status`          TINYINT        NOT NULL DEFAULT 0 COMMENT '0=待审 1=已生效 2=已过期 3=已撤回',
  `review_remark`   VARCHAR(500)   DEFAULT NULL COMMENT '审核备注',
  `remark`          VARCHAR(500)   DEFAULT NULL COMMENT '供应商备注',
  `create_by`       VARCHAR(50)    DEFAULT NULL,
  `create_time`     DATETIME       DEFAULT NULL,
  `update_by`       VARCHAR(50)    DEFAULT NULL,
  `update_time`     DATETIME       DEFAULT NULL,
  `del_flag`        TINYINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商报价单（内部价，门店不可见）';

CREATE TABLE IF NOT EXISTS `cm_b2b_supplier_quote_tier` (
  `id`          VARCHAR(36)   NOT NULL COMMENT '主键 UUID',
  `quote_id`    VARCHAR(36)   NOT NULL COMMENT '关联报价单 ID → cm_b2b_supplier_quote.id',
  `min_qty`     INT           NOT NULL COMMENT '阶梯最低数量（含）',
  `max_qty`     INT           DEFAULT NULL COMMENT '阶梯最高数量（NULL 表示无上限）',
  `unit_price`  DECIMAL(10,2) NOT NULL COMMENT '该阶梯单价',
  `create_by`   VARCHAR(50)   DEFAULT NULL,
  `create_time` DATETIME      DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_quote_id` (`quote_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商报价阶梯明细';

-- ============================================================
-- 平台商品目录（2张表）
-- ============================================================

CREATE TABLE IF NOT EXISTS `cm_b2b_platform_catalog` (
  `id`                  VARCHAR(36)    NOT NULL COMMENT '主键 UUID',
  `product_name`        VARCHAR(200)   NOT NULL COMMENT '平台展示商品名称',
  `product_images`      TEXT           DEFAULT NULL COMMENT '平台展示图片 JSON 数组',
  `category_id`         VARCHAR(36)    DEFAULT NULL COMMENT '分类 ID',
  `unit`                VARCHAR(20)    NOT NULL COMMENT '计量单位',
  `base_price`          DECIMAL(10,2)  NOT NULL COMMENT '平台基础刊价（无阶梯时生效）',
  `min_order_qty`       INT            NOT NULL DEFAULT 1 COMMENT '门店最低起订量',
  `commission_rate`     DECIMAL(5,4)   NOT NULL DEFAULT 0.0000 COMMENT '服务费率（默认0，纯差价模式）',
  `preferred_quote_id`  VARCHAR(36)    DEFAULT NULL COMMENT '当前优选供应商报价 ID（门店不可见）',
  `status`              TINYINT        NOT NULL DEFAULT 1 COMMENT '1=上架 0=下架 2=售罄',
  `sort_order`          INT            NOT NULL DEFAULT 0 COMMENT '排序权重',
  `description`         TEXT           DEFAULT NULL COMMENT '商品详情（富文本）',
  `create_by`           VARCHAR(50)    DEFAULT NULL,
  `create_time`         DATETIME       DEFAULT NULL,
  `update_by`           VARCHAR(50)    DEFAULT NULL,
  `update_time`         DATETIME       DEFAULT NULL,
  `del_flag`            TINYINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台商品目录（外部价，门店可见）';

CREATE TABLE IF NOT EXISTS `cm_b2b_platform_catalog_tier` (
  `id`          VARCHAR(36)   NOT NULL COMMENT '主键 UUID',
  `catalog_id`  VARCHAR(36)   NOT NULL COMMENT '关联目录商品 ID → cm_b2b_platform_catalog.id',
  `min_qty`     INT           NOT NULL COMMENT '阶梯最低数量（含）',
  `max_qty`     INT           DEFAULT NULL COMMENT '阶梯最高数量（NULL 表示无上限）',
  `unit_price`  DECIMAL(10,2) NOT NULL COMMENT '该阶梯对门店的单价',
  `create_by`   VARCHAR(50)   DEFAULT NULL,
  `create_time` DATETIME      DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_catalog_id` (`catalog_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台目录阶梯价（门店侧）';

-- ============================================================
-- 库存管理（2张表）
-- ============================================================

CREATE TABLE IF NOT EXISTS `cm_b2b_supplier_stock` (
  `id`                    VARCHAR(36)  NOT NULL COMMENT '主键 UUID',
  `supplier_id`           VARCHAR(36)  NOT NULL COMMENT '供应商 ID',
  `product_id`            VARCHAR(36)  NOT NULL COMMENT '商品 ID → cm_b2b_supplier_product.id',
  `warehouse_id`          VARCHAR(36)  DEFAULT NULL COMMENT '实际仓库 ID（多仓时填写）',
  `available_qty`         INT          NOT NULL DEFAULT 0 COMMENT '可售数量',
  `locked_qty`            INT          NOT NULL DEFAULT 0 COMMENT '锁定数量（已下单未发货）',
  `total_qty`             INT          NOT NULL DEFAULT 0 COMMENT '总量 = available_qty + locked_qty',
  `last_replenish_time`   DATETIME     DEFAULT NULL COMMENT '最近补货时间',
  `alert_qty`             INT          NOT NULL DEFAULT 0 COMMENT '库存预警阈值',
  `create_by`             VARCHAR(50)  DEFAULT NULL,
  `create_time`           DATETIME     DEFAULT NULL,
  `update_by`             VARCHAR(50)  DEFAULT NULL,
  `update_time`           DATETIME     DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_supplier_product_warehouse` (`supplier_id`, `product_id`, `warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商可售库存虚拟账本（平台维护）';

CREATE TABLE IF NOT EXISTS `cm_b2b_stock_log` (
  `id`               VARCHAR(36)  NOT NULL COMMENT '主键 UUID',
  `stock_id`         VARCHAR(36)  NOT NULL COMMENT '关联库存记录 ID',
  `supplier_id`      VARCHAR(36)  NOT NULL COMMENT '供应商 ID',
  `product_id`       VARCHAR(36)  NOT NULL COMMENT '商品 ID',
  `change_type`      VARCHAR(30)  NOT NULL COMMENT '变动类型：LOCK/UNLOCK/DEDUCT/REPLENISH',
  `change_qty`       INT          NOT NULL COMMENT '变动数量（正=增加，负=减少）',
  `before_available` INT          DEFAULT NULL COMMENT '变动前可售量',
  `after_available`  INT          DEFAULT NULL COMMENT '变动后可售量',
  `before_locked`    INT          DEFAULT NULL COMMENT '变动前锁定量',
  `after_locked`     INT          DEFAULT NULL COMMENT '变动后锁定量',
  `biz_id`           VARCHAR(36)  DEFAULT NULL COMMENT '关联业务单据 ID',
  `biz_type`         VARCHAR(30)  DEFAULT NULL COMMENT '业务类型：STORE_ORDER/COLLECTIVE_ORDER/DELIVERY',
  `operator`         VARCHAR(50)  DEFAULT NULL COMMENT '操作人',
  `remark`           VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time`      DATETIME     NOT NULL COMMENT '记录时间',
  PRIMARY KEY (`id`),
  KEY `idx_stock_id` (`stock_id`),
  KEY `idx_supplier_product` (`supplier_id`, `product_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存变动日志（审计）';

-- ============================================================
-- 门店端（5张表）
-- ============================================================

CREATE TABLE IF NOT EXISTS `cm_b2b_store` (
  `id`               VARCHAR(36)    NOT NULL COMMENT '主键 UUID',
  `store_name`       VARCHAR(100)   NOT NULL COMMENT '门店名称',
  `auth_type`        VARCHAR(20)    DEFAULT NULL COMMENT '认证类型 PERSONAL/MERCHANT/SUPPLIER',
  `logo_id`          VARCHAR(255)   DEFAULT NULL COMMENT 'logo文件ID或URL',
  `store_type`       TINYINT        DEFAULT NULL COMMENT '门店店铺类别 1=普通 2=自营 3=文旅优选',
  `main_category`    VARCHAR(100)   DEFAULT NULL COMMENT '主营类别',
  `contact_person`   VARCHAR(50)    NOT NULL COMMENT '负责人姓名',
  `contact_phone`    VARCHAR(20)    NOT NULL COMMENT '联系电话',
  `contact_email`    VARCHAR(100)   DEFAULT NULL COMMENT '联系邮箱',
  `province`         VARCHAR(50)    DEFAULT NULL COMMENT '省份',
  `city`             VARCHAR(50)    DEFAULT NULL COMMENT '城市',
  `address`          VARCHAR(255)   NOT NULL COMMENT '详细地址',
  `business_license` VARCHAR(255)   DEFAULT NULL COMMENT '营业执照图片 URL',
  `category_ids`     VARCHAR(500)   DEFAULT NULL COMMENT '经营品类（多个，逗号分隔）',
  `bank_account`     VARCHAR(100)   DEFAULT NULL COMMENT '银行账号',
  `bank_name`        VARCHAR(100)   DEFAULT NULL COMMENT '开户行',
  `bank_no`          VARCHAR(100)   DEFAULT NULL COMMENT '开户行号',
  `description`      VARCHAR(1000)  DEFAULT NULL COMMENT '简介',
  `store_photos`     TEXT           DEFAULT NULL COMMENT '店铺照片，多张',
  `map_address`      VARCHAR(255)   DEFAULT NULL COMMENT '地图地址',
  `coordinate`       VARCHAR(100)   DEFAULT NULL COMMENT '地图坐标',
  `status`           TINYINT        NOT NULL DEFAULT 0 COMMENT '状态 0=待审 1=已通过 2=已拒绝 3=已停用',
  `review_status`    TINYINT        DEFAULT 0 COMMENT '审核状态 0=待审核 1=审核通过 2=审核拒绝',
  `operation_status` TINYINT        DEFAULT 0 COMMENT '业务状态 0=待启用 1=启用 2=停用',
  `apply_source`     VARCHAR(30)    DEFAULT NULL COMMENT '申请来源 LOGIN/QR_CODE/PUBLIC_FORM',
  `claim_token`      VARCHAR(100)   DEFAULT NULL COMMENT '认领令牌摘要',
  `claim_expire_time` DATETIME      DEFAULT NULL COMMENT '认领令牌过期时间',
  `review_remark`    VARCHAR(500)   DEFAULT NULL COMMENT '审核备注',
  `reviewer`         VARCHAR(50)    DEFAULT NULL COMMENT '审核人',
  `review_time`      DATETIME       DEFAULT NULL COMMENT '审核时间',
  `login_account`    VARCHAR(100)   DEFAULT NULL COMMENT '登录账号',
  `supply_source_id` VARCHAR(36)    DEFAULT NULL COMMENT '关联 cm_supply_supplier.id（可选）',
  `credit_limit`     DECIMAL(12,2)  NOT NULL DEFAULT 0.00 COMMENT '信用额度（预留）',
  `create_by`        VARCHAR(50)    DEFAULT NULL,
  `create_time`      DATETIME       DEFAULT NULL,
  `update_by`        VARCHAR(50)    DEFAULT NULL,
  `update_time`      DATETIME       DEFAULT NULL,
  `del_flag`         TINYINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_login_account` (`login_account`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='B2B 门店主表';

CREATE TABLE IF NOT EXISTS `cm_b2b_store_product` (
  `id`                  VARCHAR(36)   NOT NULL COMMENT '主键 UUID',
  `store_id`            VARCHAR(36)   NOT NULL COMMENT '所属门店 ID → cm_b2b_store.id',
  `catalog_id`          VARCHAR(36)   DEFAULT NULL COMMENT '来源平台目录 ID（收货自动带入时关联）',
  `supplier_product_id` VARCHAR(36)   DEFAULT NULL COMMENT '来源供应商商品 ID',
  `product_name`        VARCHAR(200)  NOT NULL COMMENT '商品名称',
  `spec`                VARCHAR(200)  DEFAULT NULL COMMENT '规格',
  `unit`                VARCHAR(20)   DEFAULT NULL COMMENT '单位',
  `category_id`         VARCHAR(36)   DEFAULT NULL COMMENT '分类',
  `retail_price`        DECIMAL(10,2) DEFAULT NULL COMMENT '门店零售价（门店自定）',
  `status`              TINYINT       NOT NULL DEFAULT 1 COMMENT '状态 1=启用 0=停用',
  `create_by`           VARCHAR(50)   DEFAULT NULL,
  `create_time`         DATETIME      DEFAULT NULL,
  `update_by`           VARCHAR(50)   DEFAULT NULL,
  `update_time`         DATETIME      DEFAULT NULL,
  `del_flag`            TINYINT       NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_store_id` (`store_id`),
  KEY `idx_catalog_id` (`catalog_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店商品档案（收货后自动写入）';

CREATE TABLE IF NOT EXISTS `cm_b2b_store_order` (
  `id`               VARCHAR(36)    NOT NULL COMMENT '主键 UUID',
  `order_no`         VARCHAR(40)    NOT NULL COMMENT '订单编号（格式：B2B+日期+序号）',
  `store_id`         VARCHAR(36)    NOT NULL COMMENT '门店 ID → cm_b2b_store.id',
  `order_status`     TINYINT        NOT NULL DEFAULT 0 COMMENT '订单状态（0~8见枚举）',
  `total_amount`     DECIMAL(12,2)  NOT NULL COMMENT '订单总金额（按平台目录价）',
  `paid_amount`      DECIMAL(12,2)  NOT NULL DEFAULT 0.00 COMMENT '实际支付金额',
  `payment_id`       VARCHAR(36)    DEFAULT NULL COMMENT '支付记录 ID → cm_b2b_payment.id',
  `payment_time`     DATETIME       DEFAULT NULL COMMENT '支付确认时间',
  `payment_method`   VARCHAR(20)    DEFAULT NULL COMMENT '支付方式',
  `delivery_address` VARCHAR(500)   DEFAULT NULL COMMENT '收货地址（JSON 快照）',
  `remark`           VARCHAR(500)   DEFAULT NULL COMMENT '门店备注',
  `cancel_reason`    VARCHAR(200)   DEFAULT NULL COMMENT '取消原因',
  `cancel_time`      DATETIME       DEFAULT NULL COMMENT '取消时间',
  `expired_time`     DATETIME       DEFAULT NULL COMMENT '待支付超时时间（默认下单后24h）',
  `create_by`        VARCHAR(50)    DEFAULT NULL,
  `create_time`      DATETIME       DEFAULT NULL,
  `update_by`        VARCHAR(50)    DEFAULT NULL,
  `update_time`      DATETIME       DEFAULT NULL,
  `del_flag`         TINYINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_store_id` (`store_id`),
  KEY `idx_order_status` (`order_status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店采购单（意向单，付款前可取消）';

CREATE TABLE IF NOT EXISTS `cm_b2b_store_order_item` (
  `id`                 VARCHAR(36)    NOT NULL COMMENT '主键 UUID',
  `store_order_id`     VARCHAR(36)    NOT NULL COMMENT '所属订单 ID → cm_b2b_store_order.id',
  `catalog_id`         VARCHAR(36)    NOT NULL COMMENT '平台目录商品 ID → cm_b2b_platform_catalog.id',
  `product_name`       VARCHAR(200)   NOT NULL COMMENT '商品名称快照',
  `spec`               VARCHAR(200)   DEFAULT NULL COMMENT '规格快照',
  `unit`               VARCHAR(20)    NOT NULL COMMENT '单位快照',
  `quantity`           INT            NOT NULL COMMENT '下单数量',
  `catalog_price`      DECIMAL(10,2)  NOT NULL COMMENT '刊价快照（下单时目录基础价）',
  `actual_price`       DECIMAL(10,2)  NOT NULL COMMENT '实际成交价快照（阶梯价计算后）',
  `subtotal`           DECIMAL(12,2)  NOT NULL COMMENT '小计 = actual_price × quantity',
  `collective_item_id` VARCHAR(36)    DEFAULT NULL COMMENT '集采明细 ID（集采单生成后回填）',
  `received_qty`       INT            NOT NULL DEFAULT 0 COMMENT '已收货数量',
  `create_by`          VARCHAR(50)    DEFAULT NULL,
  `create_time`        DATETIME       DEFAULT NULL,
  `update_by`          VARCHAR(50)    DEFAULT NULL,
  `update_time`        DATETIME       DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_store_order_id` (`store_order_id`),
  KEY `idx_catalog_id` (`catalog_id`),
  KEY `idx_collective_item_id` (`collective_item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店订单明细（含价格快照）';

CREATE TABLE IF NOT EXISTS `cm_b2b_store_stock` (
  `id`            VARCHAR(36)  NOT NULL COMMENT '主键 UUID',
  `store_id`      VARCHAR(36)  NOT NULL COMMENT '门店 ID',
  `product_id`    VARCHAR(36)  NOT NULL COMMENT '门店商品档案 ID → cm_b2b_store_product.id',
  `catalog_id`    VARCHAR(36)  DEFAULT NULL COMMENT '来源平台目录 ID',
  `available_qty` INT          NOT NULL DEFAULT 0 COMMENT '可用库存',
  `alert_qty`     INT          NOT NULL DEFAULT 0 COMMENT '预警阈值（门店自设）',
  `last_in_time`  DATETIME     DEFAULT NULL COMMENT '最近入库时间',
  `create_by`     VARCHAR(50)  DEFAULT NULL,
  `create_time`   DATETIME     DEFAULT NULL,
  `update_by`     VARCHAR(50)  DEFAULT NULL,
  `update_time`   DATETIME     DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_store_product` (`store_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店虚拟库存（收货确认后自动写入）';

-- ============================================================
-- 支付（1张表）
-- ============================================================

CREATE TABLE IF NOT EXISTS `cm_b2b_payment` (
  `id`              VARCHAR(36)    NOT NULL COMMENT '主键 UUID',
  `store_order_id`  VARCHAR(36)    NOT NULL COMMENT '关联门店订单 ID',
  `store_id`        VARCHAR(36)    NOT NULL COMMENT '付款门店 ID',
  `payment_amount`  DECIMAL(12,2)  NOT NULL COMMENT '应付金额',
  `actual_amount`   DECIMAL(12,2)  DEFAULT NULL COMMENT '实际支付金额（确认后填写）',
  `trade_no`        VARCHAR(100)   DEFAULT NULL COMMENT '平台内部交易号',
  `payment_method`  VARCHAR(20)    DEFAULT NULL COMMENT '支付方式：OFFLINE/WECHAT/ALIPAY/TONGLIAN',
  `payment_status`  TINYINT        NOT NULL DEFAULT 0 COMMENT '0=待支付 1=成功 2=失败 3=已退款',
  -- V1 当前阶段使用字段
  `confirm_by`      VARCHAR(50)    DEFAULT NULL COMMENT 'V1：人工确认人',
  `paid_time`       DATETIME       DEFAULT NULL COMMENT '支付成功时间',
  `refund_time`     DATETIME       DEFAULT NULL COMMENT '退款时间',
  `refund_amount`   DECIMAL(12,2)  DEFAULT NULL COMMENT '退款金额',
  `remark`          VARCHAR(500)   DEFAULT NULL COMMENT '备注',
  -- 预留第三方支付字段（V1 留空）
  `third_trade_no`  VARCHAR(200)   DEFAULT NULL COMMENT '【待接入】第三方平台交易号',
  `callback_data`   TEXT           DEFAULT NULL COMMENT '【待接入】第三方回调原始数据（JSON）',
  `expire_time`     DATETIME       DEFAULT NULL COMMENT '【待接入】支付码过期时间',
  `create_by`       VARCHAR(50)    DEFAULT NULL,
  `create_time`     DATETIME       DEFAULT NULL,
  `update_by`       VARCHAR(50)    DEFAULT NULL,
  `update_time`     DATETIME       DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_trade_no` (`trade_no`),
  KEY `idx_store_order_id` (`store_order_id`),
  KEY `idx_payment_status` (`payment_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='B2B 支付记录（V1 人工确认，预留第三方对接字段）';

-- ============================================================
-- 集采流程（4张表）
-- ============================================================

CREATE TABLE IF NOT EXISTS `cm_b2b_collective_order` (
  `id`                     VARCHAR(36)    NOT NULL COMMENT '主键 UUID',
  `collective_no`          VARCHAR(40)    NOT NULL COMMENT '集采单编号（格式：CL+日期+序号）',
  `supplier_id`            VARCHAR(36)    NOT NULL COMMENT '目标供应商 ID → cm_b2b_supplier.id',
  `order_status`           TINYINT        NOT NULL DEFAULT 0 COMMENT '集采单状态（0~6见枚举）',
  `total_amount`           DECIMAL(12,2)  NOT NULL COMMENT '集采总金额（按供应商报价）',
  `order_count`            INT            NOT NULL COMMENT '聚合门店订单数',
  `trigger_type`           VARCHAR(20)    DEFAULT NULL COMMENT '触发方式：QTY_THRESHOLD/TIME_THRESHOLD/MANUAL',
  `remark`                 VARCHAR(500)   DEFAULT NULL COMMENT '平台备注',
  `confirm_time`           DATETIME       DEFAULT NULL COMMENT '供应商接单时间',
  `expected_delivery_date` DATE           DEFAULT NULL COMMENT '预计发货日期',
  `create_by`              VARCHAR(50)    DEFAULT NULL,
  `create_time`            DATETIME       DEFAULT NULL,
  `update_by`              VARCHAR(50)    DEFAULT NULL,
  `update_time`            DATETIME       DEFAULT NULL,
  `del_flag`               TINYINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_collective_no` (`collective_no`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_order_status` (`order_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='集采汇总单（平台向供应商下单）';

CREATE TABLE IF NOT EXISTS `cm_b2b_collective_order_item` (
  `id`                   VARCHAR(36)    NOT NULL COMMENT '主键 UUID',
  `collective_order_id`  VARCHAR(36)    NOT NULL COMMENT '集采单 ID → cm_b2b_collective_order.id',
  `supplier_id`          VARCHAR(36)    NOT NULL COMMENT '供应商 ID',
  `product_id`           VARCHAR(36)    NOT NULL COMMENT '供应商商品 ID → cm_b2b_supplier_product.id',
  `catalog_id`           VARCHAR(36)    DEFAULT NULL COMMENT '关联平台目录 ID',
  `product_name`         VARCHAR(200)   NOT NULL COMMENT '商品名称快照',
  `unit`                 VARCHAR(20)    NOT NULL COMMENT '单位快照',
  `total_qty`            INT            NOT NULL COMMENT '汇总采购数量（多门店求和）',
  `delivered_qty`        INT            NOT NULL DEFAULT 0 COMMENT '已发货数量',
  `unit_price`           DECIMAL(10,2)  NOT NULL COMMENT '供应商报价单价快照',
  `subtotal`             DECIMAL(12,2)  NOT NULL COMMENT '小计 = unit_price × total_qty',
  `quote_id`             VARCHAR(36)    DEFAULT NULL COMMENT '采用的报价单 ID',
  `create_by`            VARCHAR(50)    DEFAULT NULL,
  `create_time`          DATETIME       DEFAULT NULL,
  `update_by`            VARCHAR(50)    DEFAULT NULL,
  `update_time`          DATETIME       DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_collective_order_id` (`collective_order_id`),
  KEY `idx_catalog_id` (`catalog_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='集采明细（平台视角）';

CREATE TABLE IF NOT EXISTS `cm_b2b_collective_trigger_config` (
  `id`                    VARCHAR(36)  NOT NULL COMMENT '主键 UUID',
  `config_key`            VARCHAR(50)  NOT NULL COMMENT '配置项标识',
  `qty_threshold`         INT          NOT NULL DEFAULT 500 COMMENT '量阈值：累计数量达到此值时触发',
  `time_threshold_hours`  INT          NOT NULL DEFAULT 48 COMMENT '时间阈值：距首笔订单超过 N 小时后强制触发',
  `is_active`             TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用 1=启用 0=停用',
  `remark`                VARCHAR(200) DEFAULT NULL COMMENT '备注',
  `create_by`             VARCHAR(50)  DEFAULT NULL,
  `create_time`           DATETIME     DEFAULT NULL,
  `update_by`             VARCHAR(50)  DEFAULT NULL,
  `update_time`           DATETIME     DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='集采触发条件配置';

-- 初始化默认触发配置
INSERT IGNORE INTO `cm_b2b_collective_trigger_config`
  (`id`, `config_key`, `qty_threshold`, `time_threshold_hours`, `remark`, `create_time`)
VALUES
  (UUID(), 'DEFAULT', 500, 48, '默认集采触发配置', NOW());

CREATE TABLE IF NOT EXISTS `cm_b2b_delivery` (
  `id`                   VARCHAR(36)  NOT NULL COMMENT '主键 UUID',
  `delivery_no`          VARCHAR(40)  NOT NULL COMMENT '发货单编号',
  `collective_order_id`  VARCHAR(36)  NOT NULL COMMENT '集采单 ID → cm_b2b_collective_order.id',
  `collective_item_id`   VARCHAR(36)  NOT NULL COMMENT '集采明细 ID → cm_b2b_collective_order_item.id',
  `store_id`             VARCHAR(36)  NOT NULL COMMENT '收货门店 ID（直发模式）',
  `supplier_id`          VARCHAR(36)  NOT NULL COMMENT '发货供应商 ID',
  `warehouse_id`         VARCHAR(36)  DEFAULT NULL COMMENT '发货仓库 ID',
  `delivery_mode`        TINYINT      NOT NULL DEFAULT 1 COMMENT '履约模式 1=供应商直发门店 2=经平台云仓',
  `delivery_qty`         INT          NOT NULL COMMENT '本次发货数量',
  `received_qty`         INT          NOT NULL DEFAULT 0 COMMENT '门店实际收货数量',
  `logistics_company`    VARCHAR(100) DEFAULT NULL COMMENT '物流公司',
  `tracking_no`          VARCHAR(100) DEFAULT NULL COMMENT '快递/物流单号',
  `status`               TINYINT      NOT NULL DEFAULT 0 COMMENT '0=待发货 1=已发货 2=已确认 3=异常',
  `shipped_time`         DATETIME     DEFAULT NULL COMMENT '发货时间',
  `received_time`        DATETIME     DEFAULT NULL COMMENT '收货确认时间',
  `receive_remark`       VARCHAR(500) DEFAULT NULL COMMENT '收货备注（如破损情况）',
  `create_by`            VARCHAR(50)  DEFAULT NULL,
  `create_time`          DATETIME     DEFAULT NULL,
  `update_by`            VARCHAR(50)  DEFAULT NULL,
  `update_time`          DATETIME     DEFAULT NULL,
  `del_flag`             TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_delivery_no` (`delivery_no`),
  KEY `idx_collective_order_id` (`collective_order_id`),
  KEY `idx_store_id` (`store_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发货收货单（V1 供应商直发门店）';

-- ============================================================
-- 结算与利润（3张表）
-- ============================================================

CREATE TABLE IF NOT EXISTS `cm_b2b_store_settlement` (
  `id`                  VARCHAR(36)    NOT NULL COMMENT '主键 UUID',
  `settlement_no`       VARCHAR(40)    NOT NULL COMMENT '结算单编号',
  `store_id`            VARCHAR(36)    NOT NULL COMMENT '门店 ID',
  `store_order_id`      VARCHAR(36)    NOT NULL COMMENT '对应门店订单 ID',
  `collective_order_id` VARCHAR(36)    DEFAULT NULL COMMENT '对应集采单 ID',
  `settlement_amount`   DECIMAL(12,2)  NOT NULL COMMENT '结算金额（按目录价）',
  `commission_amount`   DECIMAL(12,2)  NOT NULL DEFAULT 0.00 COMMENT '服务费金额',
  `total_payable`       DECIMAL(12,2)  NOT NULL COMMENT '门店应付合计',
  `paid_amount`         DECIMAL(12,2)  NOT NULL DEFAULT 0.00 COMMENT '已付金额',
  `status`              TINYINT        NOT NULL DEFAULT 0 COMMENT '0=待结算 1=已结算 2=已退款',
  `settle_time`         DATETIME       DEFAULT NULL COMMENT '结算完成时间',
  `create_by`           VARCHAR(50)    DEFAULT NULL,
  `create_time`         DATETIME       DEFAULT NULL,
  `update_by`           VARCHAR(50)    DEFAULT NULL,
  `update_time`         DATETIME       DEFAULT NULL,
  `del_flag`            TINYINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_settlement_no` (`settlement_no`),
  KEY `idx_store_id` (`store_id`),
  KEY `idx_store_order_id` (`store_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店付平台结算单';

CREATE TABLE IF NOT EXISTS `cm_b2b_supplier_settlement` (
  `id`                  VARCHAR(36)    NOT NULL COMMENT '主键 UUID',
  `settlement_no`       VARCHAR(40)    NOT NULL COMMENT '结算单编号',
  `supplier_id`         VARCHAR(36)    NOT NULL COMMENT '供应商 ID',
  `collective_order_id` VARCHAR(36)    NOT NULL COMMENT '集采单 ID',
  `settlement_amount`   DECIMAL(12,2)  NOT NULL COMMENT '结算金额（按供应商报价）',
  `paid_amount`         DECIMAL(12,2)  NOT NULL DEFAULT 0.00 COMMENT '已付金额',
  `status`              TINYINT        NOT NULL DEFAULT 0 COMMENT '0=待付款 1=已付款',
  `bank_name`           VARCHAR(100)   DEFAULT NULL COMMENT '收款银行',
  `bank_account`        VARCHAR(100)   DEFAULT NULL COMMENT '收款账号',
  `settle_time`         DATETIME       DEFAULT NULL COMMENT '打款时间',
  `remark`              VARCHAR(500)   DEFAULT NULL,
  `create_by`           VARCHAR(50)    DEFAULT NULL,
  `create_time`         DATETIME       DEFAULT NULL,
  `update_by`           VARCHAR(50)    DEFAULT NULL,
  `update_time`         DATETIME       DEFAULT NULL,
  `del_flag`            TINYINT        NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_settlement_no` (`settlement_no`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_collective_order_id` (`collective_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台付供应商结算单';

CREATE TABLE IF NOT EXISTS `cm_b2b_profit_record` (
  `id`                         VARCHAR(36)    NOT NULL COMMENT '主键 UUID',
  `collective_order_id`        VARCHAR(36)    NOT NULL COMMENT '集采单 ID',
  `store_settlement_total`     DECIMAL(12,2)  NOT NULL COMMENT '门店侧结算总额（收入）',
  `supplier_settlement_total`  DECIMAL(12,2)  NOT NULL COMMENT '供应商侧结算总额（支出）',
  `commission_total`           DECIMAL(12,2)  NOT NULL DEFAULT 0.00 COMMENT '服务费总额',
  `gross_profit`               DECIMAL(12,2)  NOT NULL COMMENT '毛利润 = 门店总额 - 供应商总额',
  `profit_rate`                DECIMAL(6,4)   DEFAULT NULL COMMENT '毛利率 = gross_profit / store_settlement_total',
  `calc_time`                  DATETIME       NOT NULL COMMENT '利润计算时间',
  `create_by`                  VARCHAR(50)    DEFAULT NULL,
  `create_time`                DATETIME       DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_collective_order_id` (`collective_order_id`),
  KEY `idx_calc_time` (`calc_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台差价利润记录（审计）';

-- ============================================================
-- 脚本执行完毕，共建表 20 张
-- ============================================================
