package org.jeecg.shop.controller;

import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.system.vo.RechargeInfoVo;
import org.jeecg.common.util.MinioUtil;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.exterior.entity.CmBankAcctDetail;
import org.jeecg.exterior.entity.CmRegionCode;
import org.jeecg.exterior.service.ICmMemberApi;
import org.jeecg.exterior.service.ICmPaymentApi;
import org.jeecg.exterior.params.*;
import org.jeecg.exterior.service.IShopConfigService;
import org.jeecg.exterior.vo.*;
import org.jeecg.shop.entity.CmShopSupplier;
import org.jeecg.shop.service.ICmShopOrderService;
import org.jeecg.shop.service.ICmShopSupplierService;
import org.jeecg.shop.service.ICmShopUserService;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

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
    private ICmShopUserService cmShopUserService;
    @Autowired
    private ICmShopSupplierService cmShopSupplierService;
    @Autowired
    private IShopConfigService shopConfigService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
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
     * 资料补录结果通知
     * @return
     */
    @PostMapping("/memberInfoSupplementCallback")
    public void memberInfoSupplementCallback(@RequestBody String messageBody){
        sysBaseAPI.memberInfoSupplementCallback(messageBody);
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
     * 会员解绑手机号申请
     * @return
     */
    @PostMapping("/applyUnbindPhone")
    public Result<CmApplyUnBindPhoneVo> applyUnbindPhone(@Validated @RequestBody CmApplyUnBindPhoneParam param) {
        return Result.ok(memberApi.applyUnbindPhone(param));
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
     * consumeType 1余额支付   2线上支付
     * @return
     */
    @GetMapping("/guaranteeConsumeOnline")
    @Transactional
    public Result<CmGuaranteeConsumeVo> guaranteeConsumeOnline(@RequestParam("orderId")String orderId, @RequestParam("consumeType")String consumeType) {

        CmGuaranteeConsumeParam param = cmShopOrderService.buildGuaranteeConsumeParam(orderId);
        //根据消费类型来判断是 使用什么方式支付  1余额支付   2线上支付
        if (StringUtils.equals("1",consumeType)) {
            List<JSONObject> receiverList = param.getReceiverList();
            //余额是否足够支付当前订单 如果够就支付 不够就提示余额不足
            Boolean enoughFlag =  cmShopUserService.prepaidCardsPay(param);
            if (enoughFlag) {
                //构建储值卡核销参数
                CmPrePaidCardParam cmPrePaidCardParam = new CmPrePaidCardParam();
                cmPrePaidCardParam.setReceiverList(receiverList);
                cmPrePaidCardParam.setRespUrl(shopConfigService.getConfigByType("prepaid_card_url").getContext());
                //调用储值卡核销接口
                PrepaidCardRespVo prepaidCardRespVo = paymentApi.prepaidCardsPay(cmPrePaidCardParam);
                //根据返回结果修改订单中的关联Id
                boolean isSuccess = "1".equals(prepaidCardRespVo.getResult()) && "00000".equals(prepaidCardRespVo.getRespCode());
                if (isSuccess) {
                    cmShopOrderService.initOrderPay(orderId,prepaidCardRespVo.getRespTraceNum());
                    return Result.ok("完成支付");
                }else {
                    return Result.error("支付失败");
                }
            }else {
                return Result.error("余额不足！");
            }
        }else{
            CmGuaranteeConsumeVo cmGuaranteeConsumeVo = paymentApi.guaranteeConsume(param);
            if (oConvertUtils.isNotEmpty(cmGuaranteeConsumeVo)){
                cmShopOrderService.initOrderPay(orderId,cmGuaranteeConsumeVo.getRespTraceNum());
            }
            return Result.ok(cmGuaranteeConsumeVo);
        }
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
     * 获取通联支付充值信息
     * @param rechargeInfoVo
     * @return
     */
    @PostMapping(value = "/getRechargeInfo")
    public Result getRechargeInfo(@RequestBody RechargeInfoVo rechargeInfoVo){
        //构建通联支付KA客户版充值相关参数 参考文档 https://prodoc.allinpay.com/doc/1516/
        CmRechargeRequestParam rechargeRequestParam = cmShopUserService.buildRechargeRequestParams(rechargeInfoVo);
        //调用充值申请接口
        CmRechargeRequestVo cmRechargeRequestVo = paymentApi.rechargeRequest(rechargeRequestParam);
        // 解析响应中的信息
        if (cmRechargeRequestVo == null || cmRechargeRequestVo.getChnlFrontParamInfo() == null) {
            throw new RuntimeException("支付接口未返回信息");
        }
        // 将渠道参数信息JSON字符串解析为实体类
        ChnlFrontParamInfo chnlFrontParamInfo = JSON.parseObject(cmRechargeRequestVo.getChnlFrontParamInfo(),ChnlFrontParamInfo.class);
        if (chnlFrontParamInfo == null || chnlFrontParamInfo.getChnlPayInfo() == null) {
            throw new RuntimeException("解析支付信息失败");
        }
        //将支付信息转换为对象形式返回
        JSONObject cashierJson = JSONObject.parseObject(chnlFrontParamInfo.getChnlPayInfo());
        return Result.OK("获取支付信息成功!", cashierJson);
    }

    /**
     * 商城微信支付结果通知
     * @return
     */
    @PostMapping("/guaranteeConsumeNotify")
    public void guaranteeConsumeNotify(@RequestBody String messageBody) {
        cmShopOrderService.guaranteeConsumeNotify(messageBody);
    }


    /**
     * 储值卡订单核销结果处理
     * @param messageBody
     * @return
     */
    @PostMapping(value = "/prepaidCardPayResultHandle")
    public Result prepaidCardsPay(@RequestBody String messageBody){
        Boolean recharge = cmShopOrderService.prepaidCardPayResultHandle(messageBody);
        if (!recharge){
            return Result.error("余额核销失败");
        }
        return Result.OK("余额核销成功");
    }
    /**
     * 查询银行账户列表
     * @return
     */
    @GetMapping("/queryBankAcctList")
    public Result<?> queryBankAcctList() {
        String jsonList = stringRedisTemplate.opsForValue().get(CommonConstant.BANK_ACCT_LIST);
        if (jsonList != null) {
            List<CmBankAcctDetail> list = JSONObject.parseArray(jsonList, CmBankAcctDetail.class);
            return Result.ok(list);
        }
        try {
            ImportParams params = new ImportParams();
            params.setTitleRows(0);
            params.setHeadRows(1);
            InputStream inputStream = MinioUtil.getMinioFile("tourismfiles", "templates/云商通银行代码.xlsx");
            List<CmBankAcctDetail> dataList = ExcelImportUtil.importExcel(
                    inputStream,
                    CmBankAcctDetail.class,
                    params
            );
            if (!CollectionUtils.isEmpty(dataList)){
                dataList = dataList.stream().filter(item -> item.getOpenBankBranchName() != null && !item.getOpenBankBranchName().trim().isEmpty()).collect(Collectors.toList());
                stringRedisTemplate.opsForValue().set(CommonConstant.BANK_ACCT_LIST, JSONObject.toJSONString(dataList));
            }
            return Result.ok(dataList);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询省市地区码列表
     * @return
     */
    @GetMapping("/queryRegionCodeList")
    public Result<?> queryRegionCodeList() {
        String jsonList = stringRedisTemplate.opsForValue().get(CommonConstant.REGION_CODE_LIST);
        if (jsonList != null) {
            List<CmRegionCode> list = JSONObject.parseArray(jsonList, CmRegionCode.class);
            return Result.ok(list);
        }
        try {
            ImportParams params = new ImportParams();
            params.setTitleRows(0);
            params.setHeadRows(1);
            InputStream inputStream = MinioUtil.getMinioFile("tourismfiles", "templates/省市地区码.xlsx");
            List<CmRegionCode> dataList = ExcelImportUtil.importExcel(
                    inputStream,
                    CmRegionCode.class,
                    params
            );
            if (!CollectionUtils.isEmpty(dataList)){
                stringRedisTemplate.opsForValue().set(CommonConstant.REGION_CODE_LIST, JSONObject.toJSONString(dataList));
            }
            return Result.ok(dataList);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/queryAreaData")
    public Result<List<JSONObject>> queryAreaData(){
        String jsonList = stringRedisTemplate.opsForValue().get(CommonConstant.AREA_LIST);
        if (jsonList != null) {
            List<JSONObject> list = JSONObject.parseArray(jsonList, JSONObject.class);
            return Result.ok(list);
        }
        try {
            JSONObject root = JSON.parseObject(oConvertUtils.readStatic("classpath:static/areajson.json"));
            List<JSONObject> areaList = root.getJSONArray("areajson").toJavaList(JSONObject.class);
            if (!CollectionUtils.isEmpty(areaList)){
                stringRedisTemplate.opsForValue().set(CommonConstant.AREA_LIST, JSONObject.toJSONString(areaList));
            }
            return Result.ok(areaList);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

}
