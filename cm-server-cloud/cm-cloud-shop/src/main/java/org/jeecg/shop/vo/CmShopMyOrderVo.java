package org.jeecg.shop.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: shi
 * @Date: 2025/04/24/17:06
 * @Description:
 */
@Data
public class CmShopMyOrderVo {
    // 拼团订单表id
    private String id;

    // 商品名称
    private String productName;

    // 供应商名称
    private String supplierName;

    // 订单创建时间
    private Date createTime;

}
