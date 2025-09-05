package org.jeecg.shop.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: shi
 * @Date: 2025/04/22/17:54
 * @Description:
 */

@Data
public class CmShopGroupBuyingProductVo {
    // 开始时间
    private Date startTime;
    // 结束时间
    private Date endTime;

    // id
    private String id;

    // 商品id
    private String productId;
    // 旅游商品id
    private String tourismProductId;

    // 商品名称
    private String productName;
    // 旅行商品名称
    private String tourismProductName;

    // 商品供应商名称
    private String productSupplierName;
    // 旅行商品供应商名称
    private String tourismProductSupplierName;

    // 拼单时限
    private Integer orderDeadline;

    // 已拼单数量
    private Integer combinedNum;

    // 库存
    // private Integer groupBuyingNum;

    // 拼团所需人数
    private Integer groupBuyingPersonNum;

    // 商品库存
     private Integer groupBuyingNum;
    // 旅行商品库存
    // private Integer tourismProductStock;
    // 库存
    // private Integer groupBuyingNum;

    // 单个商品价格（元）
    private BigDecimal unitPrice;

    // 商品原价
    private BigDecimal productPrice;
    // 旅行商品原价
    private BigDecimal tourismProductPrice;

    // 商品类型
    @Dict(dicCode = "group_product_type")
    private String productType;

    // 商品类型
    private String isVirtual;

    /**是否限购*/
    private Integer isLimit;
    /**限购数量*/
    private Integer quota;

}
