package org.jeecg.tickets.api;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.tickets.config.DaHuaConfig;
import org.jeecg.tickets.lib.DaHuaSDK;
import org.jeecg.tickets.scenic.entity.ScenicSpot;
import org.jeecg.tickets.scenic.service.ScenicSpotService;
import org.jeecg.tickets.scenic.view.CHMParams;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.entity.TicketOrder;
import org.jeecg.tickets.ticket.entity.TicketRefundInfo;
import org.jeecg.tickets.ticket.enums.OrderStatus;
import org.jeecg.tickets.ticket.enums.RefundStatus;
import org.jeecg.tickets.ticket.enums.TicketType;
import org.jeecg.tickets.ticket.service.TicketItemService;
import org.jeecg.tickets.ticket.service.TicketOrderService;
import org.jeecg.tickets.ticket.service.TicketRefundInfoService;
import org.jeecg.tickets.ticket.service.TicketVerificationService;
import org.jeecg.tickets.utils.DHUtils;
import org.jeecg.tickets.utils.TicketUtil;
import org.jeecg.tickets.view.DHProperties;
import org.jeecg.tickets.view.PayResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.*;

@RequestMapping("/tickets/un_auth/api")
@RestController
public class UnAuthApi extends TicketsApi {
    private final ScenicSpotService scenicSpotService;
    private final TicketVerificationService ticketVerificationService;
    private final TicketOrderService ticketOrderService;
    private final TicketItemService ticketItemService;
    private final DaHuaConfig daHuaConfig;
    private final TicketRefundInfoService ticketRefundInfoService;

    public UnAuthApi(ScenicSpotService scenicSpotService, TicketOrderService ticketOrderService, TicketVerificationService ticketVerificationService, TicketItemService ticketItemService, DaHuaConfig daHuaConfig, TicketRefundInfoService ticketRefundInfoService) {
        this.scenicSpotService = scenicSpotService;
        this.ticketOrderService = ticketOrderService;
        this.ticketVerificationService = ticketVerificationService;
        this.ticketItemService = ticketItemService;
        this.daHuaConfig = daHuaConfig;
        this.ticketRefundInfoService = ticketRefundInfoService;
    }

    @RequestMapping("/CheckCode")
    @IgnoreAuth
    public Map<String,Object> CheckCode(@RequestBody String params){
        CHMParams param = JSONObject.parseObject(params,CHMParams.class);
        Map<String, Object> map = new HashMap<>();
        boolean success = false;
        success = ticketVerificationService.checkHDTicket(param.getCodeVal().split(",")[0],TicketType.getTicketTypeByCode(param.getCodeType()),"1990661174872539138");
        if (success) {
            map.put("Status", 1);
            return map;
        }

        map.put("Status", 0);
        map.put("StatusDesc","校验失败");
        return map;
    }
    @RequestMapping("/QueryCmd")
    @IgnoreAuth
    public Map<String,Object> QueryCmd(@RequestBody CHMParams chmParams){
        System.err.println("SN:"+chmParams.getSN());
        Map<String, Object> map = new HashMap<>();
        map.put("CmdID", 124567890);
        map.put("CmdCode", 0);
        Map<String,Object> cmdParams = new HashMap<>();
        cmdParams.put("DateTime",new Date());
        map.put("CmdParams",cmdParams );
        return map;
    }
    @RequestMapping("/payStatus")
    @IgnoreAuth
    public Map<String,Object> payStatus(@RequestBody String messageBody){
        System.err.println("接到的参数为"+messageBody);
        JSONObject jsonObject = JSONObject.parseObject(messageBody);
        PayResult payResult= JSONObject.parseObject(jsonObject.get("bizData").toString(),PayResult.class);
        if("1".equals(payResult.getResult())){
            //支付成功，出票
            String orderCode = payResult.getReqTraceNum();
            TicketOrder order = ticketOrderService.getOrderByCode(orderCode);
            order.setOrderStatus(1);
            order.setTraceCode(payResult.getRespTraceNum());

            ticketOrderService.updateStatus(order);
            TicketUtil.genTicket(order);
        }
        return new HashMap<>();
    }

    @RequestMapping("/refundStatus")
    @IgnoreAuth
    public Map<String,Object> refundStatus(@RequestBody String messageBody){
        System.err.println("退款接到的参数为"+messageBody);
        JSONObject jsonObject = JSONObject.parseObject(messageBody);
        PayResult payResult= JSONObject.parseObject(jsonObject.get("bizData").toString(),PayResult.class);
        if("1".equals(payResult.getResult())){
            //退款成功
            String orderCode = payResult.getReqTraceNum().split("_")[0];
            TicketOrder order = ticketOrderService.getOrderByCode(orderCode);
            order.setOrderStatus(OrderStatus.REFUND.code);

            ticketOrderService.updateStatus(order);
            ticketRefundInfoService.done(orderCode);
        }
        return new HashMap<>();
    }
    @RequestMapping("/deprecated/payStatus")
    @IgnoreAuth
    public String deprecatedPayStatus(String mchOrderNo,String state){
        System.err.println("接到的参数为"+mchOrderNo);
        System.err.println("接到的参数为"+state);

        if("2".equals(state)){
            //支付成功，出票
            String orderCode = mchOrderNo;
            TicketOrder order = ticketOrderService.getOrderByCode(orderCode);
            order.setOrderStatus(1);
            ticketOrderService.updateStatus(order);
            TicketUtil.genTicket(order);
        }
        return "success";
    }

    /**
     * 添加用户
     * @param test
     * @return
     */
    @RequestMapping("/addDhUser")
    @IgnoreAuth
    public Map<String,Object> addDhUser(@RequestBody DHProperties test){
       TicketItem item =  new TicketItem();
       item.setUserId(test.getUserInfo().getUserId());
       item.setTicketName(test.getUserInfo().getUserName());
       item.setIdentityCode(test.getUserInfo().getIdentityCode());
       DaHuaSDK.sendTicket(item,test);
        return new HashMap<>();
    }

    /**
     * 删除用户
     * @param test
     * @return
     */
    @RequestMapping("/removeDhUser")
    @IgnoreAuth
    public Map<String,Object> removeDhUser(@RequestBody DHProperties test){
        TicketItem item =  new TicketItem();
        item.setUserId(test.getUserInfo().getUserId());
        DaHuaSDK.removeDhUser(item,test);
        return new HashMap<>();
    }


    /***
     * 获取景区列表 别删除 影响IgnoreAuth
     * @param scenicName 景区名称 模糊查询
     * @return
     */
    @RequestMapping("/list")
    public Result scenicList(String scenicName,String currentCoordinate ,@RequestParam(defaultValue = "1") Integer current, @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ScenicSpot> page = scenicSpotService.apiPage(scenicName, currentCoordinate,current, pageSize);
        return Result.ok(page);
    }

}
