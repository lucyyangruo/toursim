package org.jeecg.shop.controller;

import com.alibaba.fastjson.JSONObject;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.system.vo.RechargeInfoVo;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.exterior.service.ICmMemberApi;
import org.jeecg.exterior.service.ICmPaymentApi;
import org.jeecg.exterior.params.*;
import org.jeecg.exterior.vo.*;
import org.jeecg.shop.entity.CmShopOrder;
import org.jeecg.shop.entity.CmShopSupplier;
import org.jeecg.shop.service.ICmShopOrderService;
import org.jeecg.shop.service.ICmShopSupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/cmEnterprise")
public class CmEnterpriseController {

    @Autowired
    private ICmMemberApi memberApi;
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private ICmPaymentApi paymentApi;
    @Autowired
    private ICmShopOrderService cmShopOrderService;
    @Autowired
    private ICmShopSupplierService cmShopSupplierService;

    /**
     * 企业会员实名开户
     * @param param
     * @return
     */
    @PostMapping("/openAnAccount")
    public Result<CmEnterpriseMemberVo> openAnAccount(@Validated @RequestBody CmEnterpriseRealNameParam param) {
        return Result.ok(memberApi.openAnAccount(param));
    }

    /**
     * 企业会员实名开户结果通知
     * @return
     */
    @PostMapping("/openAccountNotify")
    public void openAccountNotify(@RequestBody String messageBody){
        sysBaseAPI.openAccountNotify(messageBody);
    }

    /**
     * 充值结果通知
     * @param messageBody 通知消息体
     */
    @PostMapping("/rechargeResultNotify")
    public void rechargeResultNotify(@RequestBody String messageBody){
        sysBaseAPI.rechargeResultNotify(messageBody);
    }


    /**
     * 文件上传接口
     * @param file
     * @param fileType
     * @return
     */
    @PostMapping("/payUpload")
    public Result<CmMemberUploadVo> payUpload(@RequestParam("file") MultipartFile file, @RequestParam("fileType") String fileType) {
        return Result.ok(memberApi.payUpload(file, fileType));
    }

    /**
     * 会员资料补录
     * @param param
     * @return
     */
    @PostMapping("/memberInfoSupplement")
    public Result<CmEnterpriseMemberVo> memberInfoSupplement(@Validated @RequestBody CmMemberInfoSupplementParam param) {
        return Result.ok(memberApi.memberInfoSupplement(param));
    }

    /**
     * 线上协议签约
     * @param param
     * @return
     */
    @PostMapping("/protocolSign")
    public Result<CmProtocolSignVo> protocolSign(@Validated @RequestBody CmProtocolSignParam param) {
        return Result.ok(memberApi.protocolSign(param));
    }

    /**
     * 线上协议签约结果通知
     * @return
     */
    @PostMapping("/protocolSignCabllk")
    public void protocolSignCabllk(@RequestBody String messageBody){
        sysBaseAPI.protocolSignCabllk(messageBody);
    }

    /**
     * 会员信息查询
     * @return
     */
    @PostMapping("/queryMemberInfo")
    public Result<CmMemberInfoVo> queryMemberInfo(@RequestBody CmMemberInfoParam param) {
        return Result.ok(memberApi.queryMemberInfo(param));
    }

    /**
     * 会员绑定手机号申请
     * @return
     */
    @PostMapping("/applyBindPhone")
    public Result<CmApplyBindPhoneVo> applyBindPhone(@Validated @RequestBody CmApplyBindPhoneParam param) {
        return Result.ok(memberApi.applyBindPhone(param));
    }

    /**
     * 确认绑定/解绑手机号
     * @return
     */
    @PostMapping("/confirmPhoneBinding")
    public Result<CmConfirmPhoneBindingVo> confirmPhoneBinding(@Validated @RequestBody CmConfirmPhoneBindingParam param) {
        return Result.ok(memberApi.confirmPhoneBinding(param));
    }

    /**
     * 担保消费(线上)
     * @return
     */
    @GetMapping("/guaranteeConsumeOnline")
    @Transactional
    public Result<CmGuaranteeConsumeVo> guaranteeConsumeOnline(@RequestParam("orderId")String orderId) {
        CmGuaranteeConsumeParam param = cmShopOrderService.buildGuaranteeConsumeParam(orderId);
        CmGuaranteeConsumeVo cmGuaranteeConsumeVo = paymentApi.guaranteeConsume(param);
        if (oConvertUtils.isNotEmpty(cmGuaranteeConsumeVo)){
            cmShopOrderService.initOrderPay(orderId,cmGuaranteeConsumeVo.getRespTraceNum());
        }
        return Result.ok(cmGuaranteeConsumeVo);
    }

    /**
     * 担保消费(线下)
     * @return
     */
    @PostMapping("/guaranteeConsumeOffline")
    public Result<CmGuaranteeConsumeVo> guaranteeConsumeOffline(@Validated @RequestBody CmGuaranteeConsumeOffline param) {
        CmGuaranteeConsumeParam consumeParam = cmShopOrderService.buildGuaranteeConsumeOffline(param);
        return Result.ok(paymentApi.guaranteeConsume(consumeParam));
    }

    /**
     * 充值申请
     * @return
     */
    @PostMapping("/rechargeRequest")
    public Result<CmRechargeRequestVo> rechargeRequest(@Validated @RequestBody CmRechargeRequestParam param) {
        return Result.ok(paymentApi.rechargeRequest(param));
    }

    /**
     * 退款申请
     * @return
     */
    @PostMapping("/refundRequest")
    public Result<CmRefundRequestVo> refundRequest(@Validated @RequestBody CmRefundRequestParam param) {
        return Result.ok(paymentApi.refundRequest(param));
    }

    /**
     * 通过开户状态查询会员信息
     * @return
     */
    @PostMapping("/queryMemberInfoByOpenAccountState")
    public Result<CmMemberInfoVo> queryMemberInfoByOpenAccountState() {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        CmShopSupplier supplier = cmShopSupplierService.getById(sysUser.getId());
        if (oConvertUtils.isEmpty(supplier)){
            throw new RuntimeException("商户不存在");
        }
        JSONObject jsonObject = sysBaseAPI.queryMemberInfoByOpenAccountState(supplier.getSignNum());
        CmMemberInfoVo cmMemberInfoVo = memberApi.queryMemberInfo(JSONObject.parseObject(jsonObject.toJSONString(), CmMemberInfoParam.class));
        cmMemberInfoVo.setId(supplier.getSignNum());
        return Result.ok(cmMemberInfoVo);
    }

    /**
     * 获取通联支付充值链接
     * @param rechargeInfoVo
     * @return
     */
    @PostMapping(value = "/getRechargeUrl")
    public Result getRechargeUrl(@RequestBody RechargeInfoVo rechargeInfoVo){
        String rechargeUrl = paymentApi.getRechargeUrl(rechargeInfoVo);
        return Result.OK("获取二维码成功!", rechargeUrl);
    }

    /**
     * 商城微信支付结果通知
     * @return
     */
    @PostMapping("/guaranteeConsumeNotify")
    public void guaranteeConsumeNotify(@RequestBody String messageBody) {
        cmShopOrderService.guaranteeConsumeNotify(messageBody);
    }

}
