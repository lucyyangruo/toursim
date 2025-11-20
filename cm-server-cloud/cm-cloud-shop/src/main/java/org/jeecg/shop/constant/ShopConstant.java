package org.jeecg.shop.constant;

import io.swagger.annotations.ApiModelProperty;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;

/**
 * @author: 电子商诚常量
 */
public interface ShopConstant {

    /**
     * 商品审核状态 0待审核 1审核通过 2审核未通过 3强制下架 4草稿
     */
    String AUDIT_STATUS_DSH = "0";
    String AUDIT_STATUS_SHTG = "1";
    String AUDIT_STATUS_SHWTG = "2";
    String AUDIT_STATUS_QZXJ = "3";
    String AUDIT_STATUS_CG = "4";

    /**
     * 商品状态 10销售中 20仓库中 30回收站
     */
    String PRODUCT_STATUS_XSZ = "10";
    String PRODUCT_STATUS_CKZ = "20";
    String PRODUCT_STATUS_HSZ = "30";

    /**
     * 评价状态 0待审核 1审核通过 2审核不通过
     */
    String COMMENT_STATUS_DSH = "0";
    String COMMENT_STATUS_SHTG = "1";
    String COMMENT_STATUS_SHBTG = "2";

    /**
     * 是否为图片评价 0否 1是
     */
    Integer IS_PICTURE_Y = 1;
    Integer IS_PICTURE_N = 0;

    /**
     * 商品新增是否审核(0:否 1:是)
     */
    String AUDIT_SETTING_KEY = "addAudit";
    String AUDIT_Y = "1";
    String AUDIT_N = "0";

    /**
     * 商品编辑是否审核(0:否 1:是)
     */
    String EDIT_SETTING_KEY = "editAudit";
    String EDIT_Y = "1";
    String EDIT_N = "0";

    /**
     * 审批标识(Y:是 N:否)
     */
    String APPROVAL_FLAG_Y = "Y";
    String APPROVAL_FLAG_N = "N";

    /**
     * 审批状态(1:同意 2:拒绝)
     */
    String APPROVAL_STATUS_TY = "1";
    String APPROVAL_STATUS_BTY = "2";

    /**
     * 订单状态(10:进行中 20:已取消 30:已完成)
     */
    String ORDER_STATUS_JXZ = "10";
    String ORDER_STATUS_QX = "20";
    String ORDER_STATUS_QXSQZ = "21";
    String ORDER_STATUS_YWC = "30";

    /**
     * 订单列表分类
     */
    String[] ORDER_TYPE_KEYS = {"all", "payment", "delivery", "received", "comment", "six", "cancel", "cancelApply"};
    String[] ORDER_TYPE_BABELS = {"全部", "未付款", "待发货", "待收货", "待评价", "已完成", "已取消", "取消申请中"};
    String ORDER_TYPE_ALL = "all";
    String ORDER_TYPE_PAYMENT = "payment";
    String ORDER_TYPE_DELIVERY = "delivery";
    String ORDER_TYPE_RECEIVED = "received";
    String ORDER_TYPE_COMMENT = "comment";
    String ORDER_TYPE_SIX = "six";
    String ORDER_TYPE_CANCEL = "cancel";
    String ORDER_TYPE_CANCELAPPLY = "cancelApply";
    //进行中
    String ORDER_TYPE_AFOOT = "afoot";

    /**
     * 付款状态(10:未付款 20:已付款)
     */
    String PAY_STATUS_WFG = "10";
    String PAY_STATUS_YFG = "20";

    /**
     * 付款状态(0:未付款 1:支付成功)
     */
    String LIVE_PAY_STATUS_WFG = "0";
    String LIVE_PAY_STATUS_YFG = "1";

    /**
     * 发货状态(10:未发货 20:已发货)
     */
    String DELIVERY_STATUS_WFH = "10";
    String DELIVERY_STATUS_YFH = "20";

    /**
     * 收货状态(10:未收货 20:已收货)
     */
    String RECEIPT_STATUS_WSH = "10";
    String RECEIPT_STATUS_YSH = "20";

    /**
     * 是否已评价(0:否 1:是)is_comment
     */
    String IS_COMMENT_N = "0";
    String IS_COMMENT_Y = "1";

    /**
     * 配送方式(10:快递配送 20:上门自提 30:外卖配送)
     */
    String DELIVERY_KDPS = "10";
    String DELIVERY_SMZT = "20";
    String DELIVERY_WMPS = "30";

    /**
     * 优惠卷的使用状态(0:未使用 1:已使用)
     */
    String IS_USE_WSY = "0";
    String IS_USE_YSY = "1";

    /**
     * 优惠卷是否过期(0未过期 1已过期)
     */
    String IS_EXPIRE_WGQ = "0";
    String IS_EXPIRE_YGQ = "1";

    /**
     * deductStockType
     */
    Integer DEDUCT_STOCK_XDJKC = 10;
    Integer DEDUCT_STOCK_FKJKC = 20;

    /**
     * 是否允许下单使用积分抵扣(0:不允许 1:允许)
     */
    String IS_SHOP_DISCOUNT_SETTING_KEY = "isShoppingDiscount";
    String IS_SHOP_DISCOUNT_N = "0";
    String IS_SHOP_DISCOUNT_Y = "1";

    /**
     * 是否开启购物送积分(0:关闭 1:开启)
     */
    String IS_SHOP_GIFT_Y_SETTING_KEY = "isShoppingGift";
    String GIFTRATIO = "giftRatio";
    //积分抵扣条件
    String FULL_ORDER_PRICE = "fullOrderPrice";
    String DISCOUNT_RATIO = "discountRatio";
    //最高可抵扣金额[?]%
    String MAX_MONEY_RATIO = "maxMoneyRatio";
    String IS_SHOP_GIFT_N = "0";
    String IS_SHOP_GIFT_Y = "1";

    /**
     * 是否开启会员折扣(0:关闭 1:开启)
     */
    String IS_ENABLE_GRADE_N = "0";
    String IS_ENABLE_GRADE_Y = "1";

    /**
     * 优惠卷类型(10:满减券 20:折扣券)
     */
    String COUPON_TYPE_JMJ = "10";
    String COUPON_TYPE_ZKJ = "20";

    /**
     * 优惠卷到期类型(10领取后生效 20固定时间)
     */
    String COUPON_EXPIRE_TYPE_LQHSX = "10";
    String COUPON_EXPIRE_TYPE_GDSJ = "20";

    /**
     * 订单售后列表分类
     */
    String[] ORDER_REFUND_TYPE_KEYS = {"0", "10", "20", "30"};
    String[] ORDER_REFUND_TYPE_BABELS = {"进行中", "已拒绝", "已完成", "已取消"};

    /**
     * 商家审核状态(0:待审核 10:已同意 20:已拒绝)
     */
    String REFUND_IS_AGREE_DSH = "0";
    String REFUND_IS_AGREE_YTY = "10";
    String REFUND_IS_AGREE_YJJ = "20";

    /**
     * 售后单状态(0:进行中 10:已拒绝 20:已完成 30:已取消)
     */
    String REFUND_STATUS_JXZ = "0";
    String REFUND_STATUS_YJJ = "10";
    String REFUND_STATUS_YWC = "20";
    String REFUND_STATUS_YQX = "30";

    /**
     * 售后类型(10:退货退款 20:换货 30:仅退款)
     */
    String REFUND_TYPE_THTK = "10";
    String REFUND_TYPE_HH = "20";
    String REFUND_TYPE_JTK = "30";

    /**
     * 平台是否发货(0:未发货 1:已发货)
     */
    String REFUND_IS_PLATE_SEND_WFH = "0";
    String REFUND_IS_PLATE_SEND_YFH = "1";

    /**
     * 商家收货状态(0:未收货 1:已收货)
     */
    String REFUND_IS_RECEIPT_WSH = "0";
    String REFUND_IS_RECEIPT_YSH = "1";

    /**
     * 用户是否发货(0未发货 1已发货)
     */
    String REFUND_IS_USER_SEND_DFH = "0";
    String REFUND_IS_USER_SEND_YFH = "1";

    /**
     * 订单是否已结算(0:未结算 1:已结算)
     */
    String ORDER_IS_SETTLED_WJS = "0";
    String ORDER_IS_SETTLED_YJS = "1";

    String KEY = "key";
    String LABEL = "label";
    String NUM = "num";

    /**
     * 支付类型()
     */
    String PAT_TYPE_YE = "10";
    String PAT_TYPE_WX = "20";
    String PAT_TYPE_ZFB = "30";

    /**
     * 用户是否发货(0:未发货 1:已发货)
     */
    String IS_USER_SEND_WFH = "0";
    String IS_USER_SEND_YFH = "1";

    /**
     * 库存计算方式(10:下单减库存 20:付款减库存)
     */
    Integer STOCK_TYPE_XDJKC = 10;
    Integer STOCK_TYPE_FGJKC = 20;

    /**
     * 提现申请状态 (10:待审核 20:审核通过 30:驳回 40:已打款)
     */
    Integer APPLY_STATUS_DSH = 10;
    Integer APPLY_STATUS_SHTG = 20;
    Integer APPLY_STATUS_BH = 30;
    Integer APPLY_STATUS_YDG = 40;

    /**
     * 打款方式 (10:支付宝 20:银行卡)
     */
    Integer PAY_TYPE_ZFB = 10;
    Integer PAY_TYPE_YHK = 20;

    /**
     * 商品分类标识（商品：shop、 餐饮：restaurant）
     */
    String SHOP_CATEGORY_CY_FLAG = "restaurant";
    String SHOP_CATEGORY_SP_FLAG = "shop";

    /**
     * 购物车类型（商品：shop、 餐饮：restaurant）
     */
    String CART_TYPE_CY_FLAG = "restaurant";
    String CART_TYPE_SP_FLAG = "shop";

    /**
     * 优惠卷分类（1：购物券 2：服务券 3：旅游卷 4：餐饮卷）
     */
    String COUPON_CATEGORY_GWJ = "1";
    String COUPON_CATEGORY_FWJ = "2";
    String COUPON_CATEGORY_LYJ = "3";
    String COUPON_CATEGORY_CYJ = "4";

    /**
     * 本周特价商品（0：否 1：是）
     */
    String IS_PRODUCT_SPECIAL_OFFER_N = "0";
    String IS_PRODUCT_SPECIAL_OFFER_Y = "1";

    /**
     * 商品是否热门（0：否 1：是）
     */
    String IS_PRODUCT_HOT_N = "0";
    String IS_PRODUCT_HOT_Y = "1";

    /**
     * 是否显示领券中心(0否 1是)
     */
    String SHOW_CENTER_N = "0";
    String SHOW_CENTER_Y = "1";

    /**
     * 优惠卷适用范围(10全部商品 20指定商品)
     */
    String COUPON_APPLY_RANGE_ALL = "10";
    String COUPON_APPLY_RANGE_PRODUCT = "20";

    /**
     * 优惠限制(0不限制 1不可与促销同时 2不可与等级优惠同时 3不可于促销和等级同时)
     */
    String COUPON_FREE_LIMIT_NO = "0";
    String COUPON_FREE_LIMIT_ONE = "1";
    String COUPON_FREE_LIMIT_TWO = "2";
    String COUPON_FREE_LIMIT_THREE = "3";

    /**
     * 生活服务 售卖状态，0：草稿，1下架，2上架
     */
    String LIVE_SALE_STATUS_CG = "0";
    String LIVE_SALE_STATUS_XJ = "1";
    String LIVE_SALE_STATUS_SJ = "2";

    /**
     * 生活服务 类型 是否启用，0草稿,1禁用，2启用
     */
    Integer LIVE_ACTIVE_STATUS_CG = 0;
    Integer LIVE_ACTIVE_STATUS_JY = 1;
    Integer LIVE_ACTIVE_STATUS_QY = 2;

    /**
     * 门店状态(0禁用 1启用)
     */
    String STORE_STATUS_QY = "1";
    String STORE_STATUS_JY = "0";

    /**
     * 生活服务 订单状态，0：待支付，1：派单中，2：待服务，3：服务中，4：待评价，5：订单完成，6：已取消，7：已关闭
     */
    String LIVE_ORDER_STATUS_DZF = "0";
    String LIVE_ORDER_STATUS_PDZ = "1";
    String LIVE_ORDER_STATUS_DFW = "2";
    String LIVE_ORDER_STATUS_FWZ = "3";
    String LIVE_ORDER_STATUS_DPJ = "4";
    String LIVE_ORDER_STATUS_DDWC = "5";
    String LIVE_ORDER_STATUS_YQX = "6";
    String LIVE_ORDER_STATUS_YGB = "7";

    /**
     * 订单标识（live：生活服务订单 shop：商诚订单 restaurant：餐饮订单）
     */
    String ORDER_FLAG_LIVE = "live";
    String ORDER_FLAG_SHOP = "shop";
    String ORDER_FLAG_RESTAURANT = "restaurant";

    /**
     * 订单标签（live：生活服务订单 shop：商诚订单 restaurant：餐饮订单）
     */
    String ORDER_LABEL_LIVE = "生活服务";
    String ORDER_LABEL_SHOP = "商诚";
    String ORDER_LABEL_RESTAURANT = "餐饮";

    /**
     * 小程序供应商商品列表类型（xsz：销售中 kcyj：库存预警 ysw：已售完 yxj：已下架）
     */
    String SUPPLIER_SHOP_TYPE_XSZ = "xsz";
    String SUPPLIER_SHOP_TYPE_KCYJ = "kcyj";
    String SUPPLIER_SHOP_TYPE_YSW = "ysw";
    String SUPPLIER_SHOP_TYPE_YXJ = "yxj";

    /**
     * 商品规格（单规格：10 多规格：20）
     */
    String SHOP_SPEC_TYPE_SINGLE = "10";
    String SHOP_SPEC_TYPE_MULTIPLE = "20";

    /**
     * 商品属性（实物商品：1 虚拟商品：0）
     */
    String SHOP_IS_VIRTUAL_SW = "1";
    String SHOP_IS_VIRTUAL_XN = "0";

    /**
     * 分账标识（1：分账 2：不分账）
     */
    String DISTRIBUTION_FLAG_YES = "1";
    String DISTRIBUTION_FLAG_NO = "2";

    /**
     * 分账方式(direct:直营 affiliate:连营 self:自营 assigned:指定商户)
     */
    String DISTRIBUTION_TYPE_DIRECT = "direct";
    String DISTRIBUTION_TYPE_AFFILIATE = "affiliate";
    String DISTRIBUTION_TYPE_SELF = "self";
    String DISTRIBUTION_TYPE_ASSIGNED = "assigned";

}