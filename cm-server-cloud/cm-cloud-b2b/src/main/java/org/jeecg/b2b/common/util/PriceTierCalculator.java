package org.jeecg.b2b.common.util;

import java.math.BigDecimal;
import java.util.List;

/**
 * 阶梯价计算工具
 * 适用于供应商报价阶梯（cm_b2b_supplier_quote_tier）
 * 和平台目录阶梯（cm_b2b_platform_catalog_tier）
 */
public class PriceTierCalculator {

    /**
     * 阶梯价条目接口，实体 tier 类实现此接口即可复用计算逻辑
     */
    public interface TierItem {
        Integer getMinQty();
        Integer getMaxQty();  // null 表示无上限
        BigDecimal getUnitPrice();
    }

    /**
     * 根据 tiers 和购买数量计算实际单价
     *
     * @param tiers     阶梯列表，调用方须保证按 minQty 升序排列。若未排序，
     *                  首个匹配区间胜出而非最精确区间，导致价格计算错误。
     * @param basePrice 无阶梯时使用的基础单价
     * @param qty       购买数量
     * @return 匹配阶梯后的单价；无匹配则返回 basePrice
     */
    public static BigDecimal calcPrice(List<? extends TierItem> tiers, BigDecimal basePrice, int qty) {
        if (tiers == null || tiers.isEmpty()) {
            return basePrice;
        }
        for (TierItem tier : tiers) {
            boolean minMatch = qty >= tier.getMinQty();
            boolean maxMatch = tier.getMaxQty() == null || qty <= tier.getMaxQty();
            if (minMatch && maxMatch) {
                return tier.getUnitPrice();
            }
        }
        return basePrice;
    }

    /**
     * 计算订单小计
     *
     * @param unitPrice 单价
     * @param qty       数量
     * @return unitPrice × qty，保留2位小数
     */
    public static BigDecimal calcSubtotal(BigDecimal unitPrice, int qty) {
        return unitPrice.multiply(BigDecimal.valueOf(qty));
    }

    private PriceTierCalculator() {}
}
