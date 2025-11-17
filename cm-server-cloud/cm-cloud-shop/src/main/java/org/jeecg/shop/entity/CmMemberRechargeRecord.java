package org.jeecg.shop.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 会员充值记录表
 * @Author: jeecg-boot
 * @Date:   2025-11-17
 * @Version: V1.0
 */
@Data
@TableName("cm_member_recharge_record")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="cm_member_recharge_record对象", description="会员充值记录表")
public class CmMemberRechargeRecord implements Serializable {
    private static final long serialVersionUID = 1L;

	/**充值记录ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "充值记录ID")
    private java.lang.String id;
	/**本次充值金额（单位：分）*/
	@Excel(name = "本次充值金额（单位：分）", width = 15)
    @ApiModelProperty(value = "本次充值金额（单位：分）")
    private java.lang.Long rechargeAmount;
	/**本次充值获得的积分*/
	@Excel(name = "本次充值获得的积分", width = 15)
    @ApiModelProperty(value = "本次充值获得的积分")
    private java.lang.Long pointsObtained;
	/**商户订单号*/
	@Excel(name = "商户订单号", width = 15)
    @ApiModelProperty(value = "商户订单号")
    private java.lang.String reqTraceNum;
	/**通联订单号*/
	@Excel(name = "通联订单号", width = 15)
    @ApiModelProperty(value = "通联订单号")
    private java.lang.String respTraceNum;
	/**会员编号*/
	@Excel(name = "会员编号", width = 15)
    @ApiModelProperty(value = "会员编号")
    private java.lang.String signNum;
	/**渠道交易号（第三方支付的chnlTrxid）*/
	@Excel(name = "渠道交易号（第三方支付的chnlTrxid）", width = 15)
    @ApiModelProperty(value = "渠道交易号（第三方支付的chnlTrxid）")
    private java.lang.String channelTrxId;
	/**支付状态*/
	@Excel(name = "支付状态", width = 15)
    @ApiModelProperty(value = "支付状态")
    private java.lang.String payStatus;
	/**支付完成时间*/
	@Excel(name = "支付完成时间", width = 15)
    @ApiModelProperty(value = "支付完成时间")
    private java.lang.String finishTime;
	/**支付结果通知时间*/
	@Excel(name = "支付结果通知时间", width = 15)
    @ApiModelProperty(value = "支付结果通知时间")
    private java.lang.String notifyTime;
	/**交易账号（微信openid/支付宝user_id等）*/
	@Excel(name = "交易账号（微信openid/支付宝user_id等）", width = 15)
    @ApiModelProperty(value = "交易账号（微信openid/支付宝user_id等）")
    private java.lang.String payAcctNo;
}
