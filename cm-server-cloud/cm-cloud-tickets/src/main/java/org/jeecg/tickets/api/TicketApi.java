package org.jeecg.tickets.api;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.DateUtils;
import org.jeecg.exterior.config.CmPaymentConfig;
import org.jeecg.exterior.constant.CmResponseConstant;
import org.jeecg.exterior.params.CmGuaranteeConsumeParam;
import org.jeecg.exterior.response.CmTxResponse;
import org.jeecg.exterior.service.ICmPaymentApi;
import org.jeecg.exterior.util.CmTxClient;
import org.jeecg.exterior.vo.CmGuaranteeConsumeVo;
import org.jeecg.tickets.config.PayConfig;
import org.jeecg.tickets.scenic.entity.ScenicTicket;
import org.jeecg.tickets.scenic.service.ScenicTicketService;
import org.jeecg.tickets.scenic.view.ScenicTicketView;
import org.jeecg.tickets.ticket.entity.*;
import org.jeecg.tickets.ticket.enums.TicketCategory;
import org.jeecg.tickets.ticket.enums.VerificationCategory;
import org.jeecg.tickets.ticket.service.*;
import org.jeecg.tickets.ticket.view.CombinedTicketView;
import org.jeecg.tickets.utils.safe.TOTP;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("tickets/api/ticket")
public class TicketApi extends TicketsApi {
    @Autowired
    @Lazy
    private WxMaService wxMaService;
    private final PayConfig paymentConfig;
    private final TicketVerificationService ticketVerificationService;
    private final TicketItemService ticketItemService;
    private final ScenicTicketService scenicTicketService;
    private final TicketOrderService ticketOrderService;
    private final TicketStubService ticketStubService;
    private final ICmPaymentApi cmPaymentApi;
    private final ISysBaseAPI sysBaseAPI;
    private final CombinedTicketService combinedTicketService;
    private final TicketRefundInfoService ticketRefundInfoService;

    public TicketApi(PayConfig paymentConfig, TicketVerificationService ticketVerificationService, TicketItemService ticketItemService, ScenicTicketService scenicTicketService, TicketOrderService ticketOrderService, TicketStubService ticketStubService, ICmPaymentApi cmPaymentApi, @Qualifier("org.jeecg.common.system.api.ISysBaseAPI") ISysBaseAPI iSysBaseAPI, ISysBaseAPI sysBaseAPI, CombinedTicketService combinedTicketService, TicketRefundInfoService ticketRefundInfoService) {
        this.ticketRefundInfoService = ticketRefundInfoService;
        this.wxMaService = wxMaService;
        this.paymentConfig = paymentConfig;
        this.ticketVerificationService = ticketVerificationService;
        this.ticketItemService = ticketItemService;
        this.scenicTicketService = scenicTicketService;
        this.ticketOrderService = ticketOrderService;
        this.ticketStubService = ticketStubService;
        this.cmPaymentApi = cmPaymentApi;

        this.sysBaseAPI = sysBaseAPI;
        this.combinedTicketService = combinedTicketService;
    }

    /***
     * 票务详情
     */
    @RequestMapping("/detail/{ticketCategory}")
    public Result ticketDetail(@PathVariable String ticketCategory, String ticketCode) {
        switch (Objects.requireNonNull(TicketCategory.getTicketCategory(ticketCategory))) {
            case SCENIC:
            case SERVICE:
            case TRAFFIC:
                ScenicTicketView scenicTicketView = scenicTicketService.detail(ticketCode);
                return Result.ok(scenicTicketView);
            case UNION:

                CombinedTicket combinedTicket = combinedTicketService.getTicketByCode(ticketCode);
                CombinedTicketView view = BeanUtil.copyProperties(combinedTicket, CombinedTicketView.class);
                view.setSubTickets(combinedTicketService.getSubTickets(combinedTicket));
                return Result.ok(view);
        }
        throw new JeecgBootException("暂无票据信息");
    }

    /***
     * 票务购买
     */
    @RequestMapping("/purchase/{ticketCategory}")
    public Result ticketPurchase(@PathVariable String ticketCategory,
                                 String ticketCode,
                                 @DateTimeFormat(pattern = "yyyy-MM-dd") Date orderDate,
                                 String identityCode) {
        checkIdentityCode(ticketCategory, ticketCode, identityCode, orderDate);
        TicketOrder ticketOrder = new TicketOrder();
        ticketOrder.setTicketCode(ticketCode);
        ticketOrder.setIdentityCode(identityCode);
        ticketOrder.setVerificationDate(orderDate);
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        ticketOrder.setUserId(loginUser.getId());
        ticketOrder.setTicketCategory(ticketCategory);
        int number = 0;
        for (String code : identityCode.split(",")) {
            if (isOldPerson60(code) || isChildrenPerson18(code)) {
                number++;
                continue;
            }
            number++;
        }
        switch (Objects.requireNonNull(TicketCategory.getTicketCategory(ticketCategory))) {
            case SCENIC:
            case SERVICE:
            case TRAFFIC:
                ScenicTicketView scenicTicketView = scenicTicketService.detail(ticketCode);
                ticketOrder.setPrice(scenicTicketView.getTicketPrice().multiply(new BigDecimal(100)).multiply(new BigDecimal(number)).intValue());
                ticketOrder.setTicketName(scenicTicketView.getTicketName());
                break;
            case UNION:
                CombinedTicket combinedTicket = combinedTicketService.getTicketByCode(ticketCode);
                ticketOrder.setPrice(combinedTicket.getTicketPrice().multiply(new BigDecimal(100)).multiply(new BigDecimal(number)).intValue());
                ticketOrder.setTicketName(combinedTicket.getTicketName());
        }
        ticketOrder.setOrderCode(IdWorker.get32UUID());
        ticketOrderService.save(ticketOrder);
        String sysSignNum = sysBaseAPI.querySysSignNum();
        CmGuaranteeConsumeParam cmGuaranteeConsumeParam = new CmGuaranteeConsumeParam();
        cmGuaranteeConsumeParam.setSignNum(loginUser.getId().toString());
        List<JSONObject> receiverList = new ArrayList<>();
        JSONObject system = new JSONObject();
        system.put("signNum", sysSignNum);
        system.put("amount", Long.valueOf(ticketOrder.getPrice()));
        receiverList.add(system);
        cmGuaranteeConsumeParam.setReceiverList(receiverList);
        cmGuaranteeConsumeParam.setReqTraceNum(ticketOrder.getOrderCode());
        cmGuaranteeConsumeParam.setOrderAmount(Long.valueOf(ticketOrder.getPrice()));
        cmGuaranteeConsumeParam.setPayAmount(Long.valueOf(ticketOrder.getPrice().toString()));
        cmGuaranteeConsumeParam.setRespUrl("https://ly.shuzhishehui.cn/ticket_server/api/payStatus");
        cmGuaranteeConsumeParam.setReqsUrl("/pages/ticketIssue/index?orderCode=" + ticketOrder.getOrderCode());
        JSONObject payModeJson = new JSONObject();
        JSONObject scanWeixinObj = new JSONObject();
        scanWeixinObj.put("vspCusid", "");
        payModeJson.put("SCAN_WEIXIN", scanWeixinObj);
        cmGuaranteeConsumeParam.setPayMode(payModeJson);
        CmGuaranteeConsumeVo cmGuaranteeConsumeVo = cmPaymentApi.guaranteeConsume(cmGuaranteeConsumeParam);
        JSONObject cashierJson = JSONObject.parseObject(cmGuaranteeConsumeVo.getChnlFrontParamInfo());
//        return Result.ok(cashierJson.get("chnlPayInfo"));
        return Result.ok(cmGuaranteeConsumeVo);
    }

    /***
     * 票务购买
     */
    @RequestMapping("/purchase/temp/{ticketCategory}")
    public Result ticketPurchaseTemp(@PathVariable String ticketCategory,
                                     String ticketCode,
                                     @DateTimeFormat(pattern = "yyyy-MM-dd") Date orderDate,
                                     String identityCode, String loginCode) {
        checkIdentityCode(ticketCategory, ticketCode, identityCode, orderDate);
        TicketOrder ticketOrder = new TicketOrder();
        ticketOrder.setTicketCode(ticketCode);
        ticketOrder.setIdentityCode(identityCode);
        ticketOrder.setVerificationDate(orderDate);
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        ticketOrder.setUserId(loginUser.getId());
        ticketOrder.setTicketCategory(ticketCategory);
        int number = 0;
        for (String code : identityCode.split(",")) {
            if (isOldPerson60(code) || isChildrenPerson18(code)) {
                number++;
                continue;
            }
            number++;
        }
        switch (Objects.requireNonNull(TicketCategory.getTicketCategory(ticketCategory))) {
            case SCENIC:
            case SERVICE:
            case TRAFFIC:
                ScenicTicketView scenicTicketView = scenicTicketService.detail(ticketCode);
                ticketOrder.setPrice(scenicTicketView.getTicketPrice().multiply(new BigDecimal(100)).multiply(new BigDecimal(number)).intValue());
                ticketOrder.setTicketName(scenicTicketView.getTicketName());
                break;
            case UNION:
                CombinedTicket combinedTicket = combinedTicketService.getTicketByCode(ticketCode);
                ticketOrder.setPrice(combinedTicket.getTicketPrice().multiply(new BigDecimal(100)).multiply(new BigDecimal(number)).intValue());
                ticketOrder.setTicketName(combinedTicket.getTicketName());
        }
        ticketOrder.setOrderCode(IdWorker.get32UUID());
        ticketOrderService.save(ticketOrder);
        String sysSignNum = sysBaseAPI.querySysSignNum();
        CmGuaranteeConsumeParam cmGuaranteeConsumeParam = new CmGuaranteeConsumeParam();
        cmGuaranteeConsumeParam.setSignNum(loginUser.getId().toString());
        List<JSONObject> receiverList = new ArrayList<>();
        JSONObject system = new JSONObject();
        system.put("signNum", sysSignNum);
        system.put("amount", Long.valueOf(ticketOrder.getPrice()));
        receiverList.add(system);
        cmGuaranteeConsumeParam.setReceiverList(receiverList);
        cmGuaranteeConsumeParam.setReqTraceNum(ticketOrder.getOrderCode());
        cmGuaranteeConsumeParam.setOrderAmount(Long.valueOf(ticketOrder.getPrice()));
        cmGuaranteeConsumeParam.setPayAmount(Long.valueOf(ticketOrder.getPrice().toString()));
        cmGuaranteeConsumeParam.setRespUrl("https://ly.shuzhishehui.cn/ticket_server/api/payStatus");
        cmGuaranteeConsumeParam.setReqsUrl("/pages/ticketIssue/index?orderCode=" + ticketOrder.getOrderCode());
        JSONObject payModeJson = new JSONObject();
        //云商通收银台
        Map<String, Object> CASHIER_YST = new HashMap<>();
        try {
            CASHIER_YST.put("acct", wxMaService.getUserService().getSessionInfo(loginCode).getOpenid());
        } catch (WxErrorException e) {
            throw new JeecgBootException("支付用户获取失败");
        }
//        CASHIER_YST.put("vspCusid","");
        CASHIER_YST.put("limitPay", "no_credit");
//        CASHIER_YST.put("payType","WECHATPAY_MINIPROGRAM");
        payModeJson.put("WECHATPAY_MINIPROGRAM", CASHIER_YST);
        cmGuaranteeConsumeParam.setPayMode(payModeJson);
        CmGuaranteeConsumeVo cmGuaranteeConsumeVo = guaranteeConsume(cmGuaranteeConsumeParam);
        JSONObject cashierJson = JSONObject.parseObject(cmGuaranteeConsumeVo.getChnlFrontParamInfo());
//        return Result.ok(cashierJson.get("chnlPayInfo"));
        return Result.ok(cmGuaranteeConsumeVo);
    }

    private boolean isOldPerson60(String code) {
        try {
            String ymd = code.substring(6, 14);
            LocalDate now = LocalDate.now();
            LocalDate ymd1 = LocalDate.parse(ymd, DateTimeFormatter.ofPattern("yyyyMMdd"));
            return ymd1.plusYears(60).isBefore(now);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isChildrenPerson18(String code) {
        try {
            String ymd = code.substring(6, 14);
            LocalDate now = LocalDate.now();

            LocalDate ymd1 = LocalDate.parse(ymd, DateTimeFormatter.ofPattern("yyyyMMdd"));
            return ymd1.plusYears(18).isAfter(now);
        } catch (Exception e) {
            return false;
        }

    }

    private CmGuaranteeConsumeVo guaranteeConsume(CmGuaranteeConsumeParam param) {
        try {
            CmPaymentConfig config = BeanUtil.copyProperties(paymentConfig, CmPaymentConfig.class);
            CmTxClient txClient = new CmTxClient(config);
            CmTxResponse txResponse = txClient.sendRequest("2085", (JSONObject) JSON.toJSON(param), "https://ibsapi.allinpay.com/yst-service-api/tx/handle");
            if (!CmResponseConstant.SUCCESS.equals(txResponse.getCode())) {
                throw new RuntimeException(txResponse.getMsg());
            }
            return JSON.parseObject(txResponse.getBizData(), CmGuaranteeConsumeVo.class);
        } catch (Exception e) {
            throw new RuntimeException("消费失败: " + e.getMessage());
        }
    }


    /***
     * 票务购买
     */

    @RequestMapping("/deprecated/purchase/{ticketCategory}")
    public Result deprecatedTicketPurchase(@PathVariable String ticketCategory,
                                           String ticketCode,
                                           @DateTimeFormat(pattern = "yyyy-MM-dd") Date orderDate,
                                           String identityCode) {
        checkIdentityCode(ticketCategory, ticketCode, identityCode, orderDate);
        TicketOrder ticketOrder = new TicketOrder();
        ticketOrder.setTicketCode(ticketCode);
        ticketOrder.setIdentityCode(identityCode);
        ticketOrder.setVerificationDate(orderDate);
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        ticketOrder.setUserId(loginUser.getId());
        ticketOrder.setTicketCategory(ticketCategory);
        int number = 0;
        for (String code : identityCode.split(",")) {
            if (isOldPerson60(code) || isChildrenPerson18(code)) {
                number++;
                continue;
            }
            number++;
        }
        switch (Objects.requireNonNull(TicketCategory.getTicketCategory(ticketCategory))) {
            case SCENIC:
            case SERVICE:
            case TRAFFIC:
                ScenicTicketView scenicTicketView = scenicTicketService.detail(ticketCode);
                ticketOrder.setPrice(scenicTicketView.getTicketPrice().multiply(new BigDecimal(100)).multiply(new BigDecimal(number)).intValue());
                ticketOrder.setTicketName(scenicTicketView.getTicketName());
                break;
            case UNION:
                CombinedTicket combinedTicket = combinedTicketService.getTicketByCode(ticketCode);
                ticketOrder.setPrice(combinedTicket.getTicketPrice().multiply(new BigDecimal(100)).multiply(new BigDecimal(number)).intValue());
                ticketOrder.setTicketName(combinedTicket.getTicketName());
        }
        ticketOrder.setOrderCode(IdWorker.get32UUID());
        ticketOrderService.save(ticketOrder);
        TreeMap extraData = new TreeMap();
        extraData.put("appId", "66384647e4b0148f4bb07829");
        extraData.put("mchNo", "E249974037860");
        extraData.put("reqTime", new Date().getTime());
        extraData.put("version", "1.0");
        extraData.put("amount", ticketOrder.getPrice());
        extraData.put("mchOrderNo", ticketOrder.getOrderCode());
        extraData.put("body", "商品订单购买");
        extraData.put("payTypeInfo", "YSF_PAY");
        extraData.put("signType", "MD5");
        extraData.put("notifyUrl", "https://ly.shuzhishehui.cn/ticket_server/api/deprecated/payStatus");
        StringBuilder stringBuilder = new StringBuilder();
        extraData.forEach((key, value) -> {
            stringBuilder.append(key + "=" + value + "&");
        });
        stringBuilder.append("key=r7yu2j8f1bjtv9d57c47y8bpobwsfj6g8ywktyvkilj40uxjgxarrocvbue2lg4d6wciropth06c8k35pywtn085v7umo0f0qnk63m92c0z0xheqlncy73z1ofrxchwi");
        ;
        System.out.println(stringBuilder.toString());
        extraData.put("sign", DigestUtil.md5Hex(stringBuilder.toString()).toUpperCase());
        return Result.ok(extraData);
    }

    private void checkIdentityCode(String ticketCategory,
                                   String ticketCode, String identityCode, Date orderDate) {
        switch (TicketCategory.getTicketCategory(ticketCategory)) {
            case SERVICE:
            case SCENIC:
            case TRAFFIC:
                for (String code : identityCode.split(",")) {
                    List<TicketItem> ticketItems = ticketItemService.getTicketByIdentityCode(code, DateUtils.formatDate(orderDate, "yyyy-MM-dd"));
                    for (TicketItem ticketItem : ticketItems) {
                        if (ticketItem.getTicketCode().equals(ticketCode)) {
                            throw new JeecgBootException("身份重复：无法为该身份证人员购票:" + code);
                        }
                    }
                }
                break;
            case UNION:
                List<UnionTicketInfo> unionTicketInfos = combinedTicketService.getCombinedInfo(ticketCode);
                for (UnionTicketInfo unionTicketInfo : unionTicketInfos) {
                    for (String code : identityCode.split(",")) {
                        List<TicketItem> ticketItems = ticketItemService.getTicketByIdentityCode(code, DateUtils.formatDate(orderDate, "yyyy-MM-dd"));
                        for (TicketItem ticketItem : ticketItems) {
                            if (ticketItem.getTicketCode().equals(unionTicketInfo.getTicketCode())) {
                                throw new JeecgBootException("身份重复：无法为该身份证人员购票:" + code);
                            }
                        }
                    }
                }
        }

    }


    /**
     * 我的票据
     */
    @RequestMapping("/mine/ticket")
    public Result mineTicket(String ticketName, @RequestParam(defaultValue = "1") Integer current, @RequestParam(defaultValue = "10") Integer pageSize) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Page<TicketItem> ticketItems = ticketItemService.page(ticketName, loginUser.getId(), current, pageSize);
        return Result.ok(ticketItems);
    }

    /**
     * 我的票据
     */
    @RequestMapping("/mine/order")
    public Result mineOrder(@RequestParam(defaultValue = "1") Integer current, @RequestParam(defaultValue = "10") Integer pageSize) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Page<TicketOrder> ticketOrders = ticketOrderService.page(loginUser.getId(), current, pageSize);
        return Result.ok(ticketOrders);
    }

    /**
     * 我的订单详情
     */
    @RequestMapping("/order/detail")
    public Result orderDetail(String orderCode) {
        Map<String, Object> map = new HashMap<>();
        TicketOrder order = ticketOrderService.getOrderByCode(orderCode);
        map.put("order", order);
        List<TicketItem> tickets = ticketItemService.getTicketByOrderCode(orderCode);
        map.put("tickets", tickets);
        TicketRefundInfo refundInfo = ticketRefundInfoService.getRefundInfo(orderCode);
        map.put("refundInfo", refundInfo);
        return Result.ok(map);
    }
    /**
     * 我的订单详情
     */
    @RequestMapping("/order/refund_info")
    public Result orderRefundInfo(String orderCode) {
        TicketRefundInfo refundInfo = ticketRefundInfoService.getRefundInfo(orderCode);

        return Result.ok(refundInfo);
    }

    /**
     * 我的票据
     */
    @RequestMapping("/item/detail")
    public Result itemDetail(String ticketItemId) {
        TicketItem ticketItem = ticketItemService.getTicketById(ticketItemId);
        TicketStub ticketStub = ticketStubService.getStubByCode(ticketItem.getTicketCode());
        Map<String, Object> map = new HashMap<>();
        switch (Objects.requireNonNull(TicketCategory.getTicketCategory(ticketStub.getTicketCategory()))) {
            case SCENIC:
            case SERVICE:
            case TRAFFIC:
                ScenicTicketView scenicTicketView = scenicTicketService.detail(ticketItem.getTicketCode());
                map.put("scenicTicketView", scenicTicketView);
        }

        map.put("ticketItem", ticketItem);
        return Result.ok(map);
    }

    /***
     * 票据二维码返回代码生成
     */
    @RequestMapping("/qr_code")
    public Result ticketQRCode(String ticketItemId) {
        TicketItem ticketItem = ticketItemService.getTicketById(ticketItemId);
        switch (VerificationCategory.getVerificationCategoryByCode(ticketItem.getVerificationCategory())) {
            case ONCE:
            case TIMES:
                return Result.ok(ticketItem.getVerificationCode());
            case TERM:
                return Result.ok(TOTP.generateOTP(ticketItem.getTicketCode()));
        }
        throw new JeecgBootException("不支持的票种");
    }

    /***
     * 票务二维码校验
     */
    @RequestMapping("/verify")
    public Result verifyTicket(String verificationCode, String scenicId) {
        return Result.ok(ticketVerificationService.checkTicket(verificationCode, scenicId));
    }
    /***
     * 票务卖票统计
     */
    @RequestMapping("/countTicketNumber")
    public Result countTicketNumber(@DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        List<Map<String, Object>> mapList = ticketOrderService.countTicketNumber(date);
        Map<String, List<Map<String, Object>>> result = new HashMap<>();
        for (Map<String, Object> map : mapList) {
            map.put("number", new BigDecimal(map.get("number").toString()).intValue());
            String key = map.get("ticket_name").toString();
            if (!result.containsKey(key)){
                result.put(key, new ArrayList<>());
            }
            result.get(key).add(map);
        }

        for (List<Map<String, Object>> list: result.values()) {
            zeroPadding(list,date);
        }
        return Result.ok(result);
    }
    private void zeroPadding(List<Map<String, Object>> list, Date paramDate) {
        if (list == null || list.isEmpty()) {
            return;
        }
        LocalDate date = LocalDate.now();
        LocalDate moveDate = LocalDate.now();
        if (paramDate != null) {
            date = paramDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            moveDate = paramDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }


        Set<String> set = new HashSet<>();
        while (date.plusDays(-7).isBefore(moveDate)) {
            set.add(moveDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            moveDate = moveDate.plusDays(-1);

        }
        for (String key : set) {
            boolean flag = true;
            for (Map<String, Object> map : list) {
                if (map.get("date").toString().equals(key)) {
                    flag = false;
                    break;
                }
            }
            if (flag) {
                Map<String, Object> map = new HashMap<>();
                map.put("date", key);
                map.put("number", 0);
                map.put("ticket_name", list.get(0).get("ticket_name").toString());
                list.add(map);
            }
        }
    }
    /**
     * 统计销售情况
     */
    @RequestMapping("/count_spot_sale")
    public Result countSpotSale(String scenicId,@DateTimeFormat(pattern = "yyyy-MM-dd") Date beginDate, @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endDate) {
        return Result.ok(ticketOrderService.countSpotSale(scenicId,beginDate,endDate));
    }
    /**
     * 退款申请
     */
    @RequestMapping("/refund")
    public Result refund(TicketRefundInfo refundInfo) {
        ticketOrderService.refundApply(refundInfo);
        return Result.ok();
    }

    /**
     * 凌晨同步当天的票到闸机
     */
    @GetMapping(value = "/pushTodayTicketsToGates")
    public void pushTodayTicketsToGates() {
        ticketItemService.pushTodayTicketsToGates();
    }

    /**
     * 每晚23:00清空当天未开门用户
     */
    @GetMapping(value = "/clearTodayUnopenedUserList")
    public void clearTodayUnopenedUserList() {
        ticketItemService.clearTodayUnopenedUserList();
    }

    /**
     * 每30分钟轮询闸机，同步已使用的票务(52121)
     */
    @PostMapping(value = "/verifyTicketsOne")
    public void verifyTicketsOne(@RequestBody String parameter) {
        ticketItemService.verifyTickets(parameter);
    }

    /**
     * 每30分钟轮询闸机，同步已使用的票务(52122)
     */
    @PostMapping(value = "/verifyTicketsTwo")
    public void verifyTicketsTwo(@RequestBody String parameter) {
        ticketItemService.verifyTickets(parameter);
    }

    /**
     * 每40分钟轮询闸机，检查并核销已使用的票务(所有)
     */
    @GetMapping(value = "/verifyTicketsAll")
    public void verifyTicketsAll() {
        ticketItemService.verifyTicketsAll();
    }

}
