package org.jeecg.b2b.payment.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.b2b.payment.entity.CmB2bPayment;
import org.jeecg.b2b.payment.service.ICmB2bPaymentService;
import org.jeecg.b2b.payment.vo.ManualConfirmVO;
import org.jeecg.b2b.payment.vo.PaymentCreateVO;
import org.jeecg.b2b.payment.vo.PaymentPendingVO;
import org.jeecg.b2b.payment.vo.PaymentQueryVO;
import org.jeecg.common.api.vo.Result;
import org.jeecg.config.shiro.IgnoreAuth;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "B2B-支付管理")
@RestController
@RequestMapping("/b2b/payment")
@Slf4j
public class CmB2bPaymentController {

    @Autowired
    private ICmB2bPaymentService paymentService;

    /**
     * 创建支付记录
     * 预期权限：门店
     */
    @ApiOperation(value = "创建支付记录")
    @RequiresPermissions("b2b:payment:create")
    @PostMapping("/create")
    public Result<CmB2bPayment> create(@RequestBody PaymentCreateVO vo) {
        CmB2bPayment payment = paymentService.createPayment(vo.getStoreOrderId());
        return Result.OK("创建成功", payment);
    }

    /**
     * 人工确认收款
     * 预期权限：管理员
     */
    @ApiOperation(value = "人工确认收款")
    @RequiresPermissions("b2b:payment:manualConfirm")
    @PutMapping("/manual/confirm")
    public Result<Map<String, Object>> manualConfirm(@RequestBody ManualConfirmVO vo) {
        Map<String, Object> result = paymentService.manualConfirm(vo);
        return Result.OK("确认成功", result);
    }

    /**
     * 查询支付状态
     * 预期权限：门店/管理员
     */
    @ApiOperation(value = "查询支付状态")
    @RequiresPermissions("b2b:payment:query")
    @GetMapping("/query/{orderNo}")
    public Result<CmB2bPayment> query(@PathVariable String orderNo) {
        CmB2bPayment payment = paymentService.queryByOrderNo(orderNo);
        return Result.OK(payment);
    }

    /**
     * 待确认收款列表
     * 预期权限：管理员
     */
    @ApiOperation(value = "待确认收款列表")
    @RequiresPermissions("b2b:payment:pendingList")
    @GetMapping("/pending/list")
    public Result<IPage<PaymentPendingVO>> pendingList(PaymentQueryVO query,
                                                       @RequestParam(defaultValue = "1") Integer pageNo,
                                                       @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<PaymentPendingVO> page = new Page<>(pageNo, pageSize);
        IPage<PaymentPendingVO> pageList = paymentService.pendingList(query, page);
        return Result.OK(pageList);
    }

    /**
     * 通联支付回调（待接入）
     * 预期权限：公开
     */
    @ApiOperation(value = "通联支付回调（TODO）")
    @IgnoreAuth
    @PostMapping("/callback/tonglian")
    public String callbackTongLian(@RequestBody String requestBody) {
        // TODO: 通联支付接入后实现
        log.warn("[B2B支付] 通联回调尚未接入，原始数据：{}", requestBody);
        return "success";
    }

    /**
     * 微信支付回调（待接入）
     * 预期权限：公开
     */
    @ApiOperation(value = "微信支付回调（TODO）")
    @IgnoreAuth
    @PostMapping("/callback/wechat")
    public String callbackWechat(@RequestBody String requestBody) {
        // TODO: 微信支付接入后实现
        log.warn("[B2B支付] 微信回调尚未接入，原始数据：{}", requestBody);
        return "<xml><return_code><![CDATA[SUCCESS]]></return_code></xml>";
    }

    /**
     * 支付宝回调（待接入）
     * 预期权限：公开
     */
    @ApiOperation(value = "支付宝回调（TODO）")
    @IgnoreAuth
    @PostMapping("/callback/alipay")
    public String callbackAlipay(@RequestBody String requestBody) {
        // TODO: 支付宝接入后实现
        log.warn("[B2B支付] 支付宝回调尚未接入，原始数据：{}", requestBody);
        return "success";
    }
}
