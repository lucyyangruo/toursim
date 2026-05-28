package org.jeecg.b2b.common.util;

import org.jeecg.b2b.common.constant.B2bConstants;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 订单号/单据号生成器
 * 格式：前缀 + yyyyMMdd + 6位自增序号（每天重置）
 */
public class OrderNoGenerator {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final AtomicLong SEQ = new AtomicLong(0);
    private static volatile String lastDate = "";

    private static synchronized long nextSeq() {
        String today = LocalDateTime.now().format(DATE_FMT);
        if (!today.equals(lastDate)) {
            lastDate = today;
            SEQ.set(0);
        }
        return SEQ.incrementAndGet();
    }

    private static String gen(String prefix) {
        String date = LocalDateTime.now().format(DATE_FMT);
        return prefix + date + String.format("%06d", nextSeq());
    }

    /** B2B + yyyyMMdd + 6位序号，如 B2B20250115000001 */
    public static String genOrderNo() {
        return gen(B2bConstants.ORDER_NO_PREFIX);
    }

    /** CL + yyyyMMdd + 6位序号 */
    public static String genCollectiveNo() {
        return gen(B2bConstants.COLLECTIVE_NO_PREFIX);
    }

    /** DL + yyyyMMdd + 6位序号 */
    public static String genDeliveryNo() {
        return gen(B2bConstants.DELIVERY_NO_PREFIX);
    }

    /** SS + yyyyMMdd + 6位序号 */
    public static String genStoreSettlementNo() {
        return gen(B2bConstants.STORE_SETTLEMENT_NO_PREFIX);
    }

    /** PS + yyyyMMdd + 6位序号 */
    public static String genSupplierSettlementNo() {
        return gen(B2bConstants.SUPPLIER_SETTLEMENT_NO_PREFIX);
    }

    /** 登录账号：前缀 + yyyyMMdd + 6位序号，如 supplier_20250101000001 */
    public static String genLoginAccount(String rolePrefix) {
        return rolePrefix + "_" + LocalDateTime.now().format(DATE_FMT) + String.format("%06d", nextSeq());
    }
}
