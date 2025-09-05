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
public class CmShopGroupOrderVo {
    // 拼团订单表id
    private String id;
    // 拼团商品表id
    private String groupBuyingId;
    // 订单状态
    @Dict(dicCode = "group_buy_order_status")
    private String orderStatus;
    private String orderStatusText;
    // 发起人（用户id）
    @Dict(dictTable = "sys_user",dicText = "realname",dicCode = "id",ds = "master")
    private String promoter;
    private String promoterName;
    // 订单截止时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date expireTime;
    private Integer delFlag;

    // 商品名称
    private String productName;
    private String tourismmProductName;

    // 商品类型
    private String productType;

    // 拼团开始时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    // 拼团结束时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date endTime;
    // 当前参团人数
    private Integer memberNum;
    // 所需拼团人数
    private Integer groupBuyingPersonNum;

    // 限购
    private Integer quota;

    // 参团成员信息
    private List<CmShopGroupMemberVo> memberList;

}
