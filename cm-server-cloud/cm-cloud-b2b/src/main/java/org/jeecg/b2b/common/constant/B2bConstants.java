package org.jeecg.b2b.common.constant;

/**
 * B2B 集采模块公共常量
 */
public class B2bConstants {

    // 订单号前缀
    public static final String ORDER_NO_PREFIX = "B2B";
    public static final String COLLECTIVE_NO_PREFIX = "CL";
    public static final String DELIVERY_NO_PREFIX = "DL";
    public static final String STORE_SETTLEMENT_NO_PREFIX = "SS";
    public static final String SUPPLIER_SETTLEMENT_NO_PREFIX = "PS";

    // Redisson 分布式锁 key 前缀（粒度：supplierId:productId）
    public static final String STOCK_LOCK_KEY_PREFIX = "b2b:stock:lock:";
    // 分布式锁超时秒数
    public static final int STOCK_LOCK_TIMEOUT_SECONDS = 5;

    // 订单/支付超时
    public static final int ORDER_EXPIRE_HOURS = 24;

    // 集采触发类型
    public static final String TRIGGER_TYPE_QTY = "QTY_THRESHOLD";
    public static final String TRIGGER_TYPE_TIME = "TIME_THRESHOLD";
    public static final String TRIGGER_TYPE_MANUAL = "MANUAL";

    // 集采触发模式（手动触发时区分）
    public static final String TRIGGER_MODE_BY_CATALOG = "BY_CATALOG";
    public static final String TRIGGER_MODE_BY_ORDERS = "BY_ORDERS";

    // 供应商状态
    public static final int SUPPLIER_STATUS_PENDING = 0;
    public static final int SUPPLIER_STATUS_APPROVED = 1;
    public static final int SUPPLIER_STATUS_REJECTED = 2;
    public static final int SUPPLIER_STATUS_DISABLED = 3;

    // 门店状态（同上）
    public static final int STORE_STATUS_PENDING = 0;
    public static final int STORE_STATUS_APPROVED = 1;
    public static final int STORE_STATUS_REJECTED = 2;
    public static final int STORE_STATUS_DISABLED = 3;

    // 报价单状态
    public static final int QUOTE_STATUS_PENDING = 0;
    public static final int QUOTE_STATUS_ACTIVE = 1;
    public static final int QUOTE_STATUS_EXPIRED = 2;
    public static final int QUOTE_STATUS_WITHDRAWN = 3;

    // 平台目录状态
    public static final int CATALOG_STATUS_OFF_SHELF = 0;
    public static final int CATALOG_STATUS_ON_SHELF = 1;
    public static final int CATALOG_STATUS_SOLD_OUT = 2;

    // 库存变动类型
    public static final String STOCK_CHANGE_LOCK = "LOCK";
    public static final String STOCK_CHANGE_UNLOCK = "UNLOCK";
    public static final String STOCK_CHANGE_DEDUCT = "DEDUCT";
    public static final String STOCK_CHANGE_REPLENISH = "REPLENISH";

    // 库存业务类型
    public static final String BIZ_TYPE_STORE_ORDER = "STORE_ORDER";
    public static final String BIZ_TYPE_COLLECTIVE_ORDER = "COLLECTIVE_ORDER";
    public static final String BIZ_TYPE_DELIVERY = "DELIVERY";

    // 支付方式
    public static final String PAYMENT_METHOD_OFFLINE = "OFFLINE";
    public static final String PAYMENT_METHOD_WECHAT = "WECHAT";
    public static final String PAYMENT_METHOD_ALIPAY = "ALIPAY";
    public static final String PAYMENT_METHOD_TONGLIAN = "TONGLIAN";

    // 履约模式
    public static final int DELIVERY_MODE_DIRECT = 1;   // 供应商直发门店
    public static final int DELIVERY_MODE_WAREHOUSE = 2; // 经平台云仓

    // 结算状态
    public static final int SETTLEMENT_STATUS_PENDING = 0;
    public static final int SETTLEMENT_STATUS_DONE = 1;
    public static final int SETTLEMENT_STATUS_REFUNDED = 2;

    // 默认初始密码（供应商/门店审核通过后）
    public static final String DEFAULT_INITIAL_PASSWORD = "Cm@123456";

    private B2bConstants() {}
}
