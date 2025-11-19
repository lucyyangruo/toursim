package org.jeecg.tickets.api;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.gson.JsonObject;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.exterior.params.CmGuaranteeConsumeParam;
import org.jeecg.exterior.service.ICmPaymentApi;
import org.jeecg.exterior.vo.CmGuaranteeConsumeVo;
import org.jeecg.tickets.scenic.entity.ScenicTicket;
import org.jeecg.tickets.scenic.service.ScenicTicketService;
import org.jeecg.tickets.scenic.view.ScenicTicketView;
import org.jeecg.tickets.ticket.entity.CombinedTicket;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.entity.TicketOrder;
import org.jeecg.tickets.ticket.entity.TicketStub;
import org.jeecg.tickets.ticket.enums.TicketCategory;
import org.jeecg.tickets.ticket.enums.VerificationCategory;
import org.jeecg.tickets.ticket.service.*;
import org.jeecg.tickets.utils.safe.TOTP;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("tickets/api/ticket")
public class TicketApi extends TicketsApi {

    private final TicketVerificationService ticketVerificationService;
    private final TicketItemService ticketItemService;
    private final ScenicTicketService scenicTicketService;
    private final TicketOrderService ticketOrderService;
    private final TicketStubService ticketStubService;
    private final ICmPaymentApi cmPaymentApi;
    private final ISysBaseAPI sysBaseAPI;
    private final CombinedTicketService combinedTicketService;

    public TicketApi(TicketVerificationService ticketVerificationService, TicketItemService ticketItemService, ScenicTicketService scenicTicketService, TicketOrderService ticketOrderService, TicketStubService ticketStubService, ICmPaymentApi cmPaymentApi, @Qualifier("org.jeecg.common.system.api.ISysBaseAPI") ISysBaseAPI iSysBaseAPI, ISysBaseAPI sysBaseAPI, CombinedTicketService combinedTicketService) {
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
    public Result ticketDetail(@PathVariable String ticketCategory ,String ticketCode) {
        switch (Objects.requireNonNull(TicketCategory.getTicketCategory(ticketCategory))) {
            case SCENIC:
            case SERVICE:
            case TRAFFIC:
                ScenicTicketView scenicTicketView = scenicTicketService.detail(ticketCode);
                return Result.ok(scenicTicketView);
            case UNION:
                CombinedTicket combinedTicket = combinedTicketService.getTicketByCode(ticketCode);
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
        TicketOrder ticketOrder = new TicketOrder();
        ticketOrder.setTicketCode(ticketCode);
        ticketOrder.setIdentityCode(identityCode);
        ticketOrder.setVerificationDate(orderDate);
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        ticketOrder.setUserId(loginUser.getId());
        ticketOrder.setTicketCategory(ticketCategory);
        switch (Objects.requireNonNull(TicketCategory.getTicketCategory(ticketCategory))) {
            case SCENIC:
            case SERVICE:
            case TRAFFIC:
                ScenicTicketView scenicTicketView = scenicTicketService.detail(ticketCode);
                ticketOrder.setPrice(scenicTicketView.getTicketPrice().multiply(new BigDecimal(100)).intValue());
                ticketOrder.setTicketName(scenicTicketView.getTicketName());
                break;
            case UNION:
                CombinedTicket combinedTicket = combinedTicketService.getTicketByCode(ticketCode);
                ticketOrder.setPrice(combinedTicket.getTicketPrice().multiply(new BigDecimal(100)).intValue());
                ticketOrder.setTicketName(combinedTicket.getTicketName());
        }
        ticketOrder.setOrderCode(IdWorker.get32UUID());
        ticketOrderService.save(ticketOrder);
        String sysSignNum = sysBaseAPI.querySysSignNum();
        CmGuaranteeConsumeParam cmGuaranteeConsumeParam = new CmGuaranteeConsumeParam();
        cmGuaranteeConsumeParam.setSignNum(loginUser.getId().toString());
        List<JSONObject> receiverList = new ArrayList<>();
        JSONObject system =  new JSONObject();
        system.put("signNum", sysSignNum);
        system.put("amount", Long.valueOf(ticketOrder.getPrice()));
        receiverList.add(system);
        cmGuaranteeConsumeParam.setReceiverList(receiverList);
        cmGuaranteeConsumeParam.setReqTraceNum(ticketOrder.getOrderCode());
        cmGuaranteeConsumeParam.setOrderAmount(Long.valueOf(ticketOrder.getPrice()));
        cmGuaranteeConsumeParam.setPayAmount(Long.valueOf(ticketOrder.getPrice().toString()));
        cmGuaranteeConsumeParam.setRespUrl("https://ly.shuzhishehui.cn/ticket_server/api/payStatus");
        JSONObject payModeJson = new JSONObject();
        JSONObject scanWeixinObj = new JSONObject();
        scanWeixinObj.put("vspCusid", "");
        payModeJson.put("SCAN_WEIXIN", scanWeixinObj);
        cmGuaranteeConsumeParam.setPayMode(payModeJson);
        CmGuaranteeConsumeVo cmGuaranteeConsumeVo = cmPaymentApi.guaranteeConsume(cmGuaranteeConsumeParam);
        return Result.ok(cmGuaranteeConsumeVo);
    }

    /**
     * 我的票据
     */
    @RequestMapping("/mine")
    public Result mineTicket(String ticketName, @RequestParam(defaultValue = "1") Integer current, @RequestParam(defaultValue = "10") Integer pageSize) {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Page<TicketItem> ticketItems = ticketItemService.page(ticketName,loginUser.getId(),current,pageSize);
        return Result.ok(ticketItems);
    }
    /**
     * 我的票据
     */
    @RequestMapping("/item/detail")
    public Result itemDetail(String ticketItemId) {
        TicketItem ticketItem = ticketItemService.getTicketById(ticketItemId);
        TicketStub ticketStub = ticketStubService.getStubByCode(ticketItem.getTicketCode());
        Map<String,Object> map = new HashMap<>();
        switch (Objects.requireNonNull(TicketCategory.getTicketCategory(ticketStub.getTicketCategory()))) {
            case SCENIC:
            case SERVICE:
            case TRAFFIC:
                ScenicTicketView scenicTicketView = scenicTicketService.detail(ticketItem.getTicketCode());
                map.put("scenicTicketView",scenicTicketView);
        }

        map.put("ticketItem",ticketItem);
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
    public Result verifyTicket(String verificationCode) {
        return Result.ok(ticketVerificationService.checkTicket(verificationCode));
    }

}
