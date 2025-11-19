package org.jeecg.tickets.api;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.netsdk.common.Res;
import com.netsdk.demo.module.LoginModule;
import com.netsdk.lib.NetSDKLib;
import com.sun.jna.Pointer;
import org.jeecg.common.api.vo.Result;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.tickets.scenic.entity.ScenicSpot;
import org.jeecg.tickets.scenic.service.ScenicSpotService;
import org.jeecg.tickets.scenic.service.ScenicTicketService;
import org.jeecg.tickets.scenic.view.CHMParams;
import org.jeecg.tickets.scenic.view.ScenicTicketView;
import org.jeecg.tickets.scenic.view.ScenicView;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.entity.TicketOrder;
import org.jeecg.tickets.ticket.enums.TicketType;
import org.jeecg.tickets.ticket.service.TicketItemService;
import org.jeecg.tickets.ticket.service.TicketOrderService;
import org.jeecg.tickets.ticket.service.TicketVerificationService;
import org.jeecg.tickets.utils.TicketUtil;
import org.jeecg.tickets.veiw.DHTest;
import org.jeecg.tickets.veiw.PayResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.swing.*;
import java.util.*;

@RequestMapping("/tickets/un_auth/api")
@RestController
public class UnAuthApi extends TicketsApi {
    private final ScenicSpotService scenicSpotService;
    private final TicketVerificationService ticketVerificationService;
    private final TicketOrderService ticketOrderService;
    private final TicketItemService ticketItemService;

    public UnAuthApi(ScenicSpotService scenicSpotService, TicketOrderService ticketOrderService, TicketVerificationService ticketVerificationService, TicketItemService ticketItemService) {
        this.scenicSpotService = scenicSpotService;
        this.ticketOrderService = ticketOrderService;
        this.ticketVerificationService = ticketVerificationService;
        this.ticketItemService = ticketItemService;
    }

    @RequestMapping("/CheckCode")
    @IgnoreAuth
    public Map<String,Object> CheckCode(@RequestBody String params){
        CHMParams param = JSONObject.parseObject(params,CHMParams.class);
        Map<String, Object> map = new HashMap<>();
        boolean success = false;
        success = ticketVerificationService.checkHDTicket(param.getCodeVal(),TicketType.getTicketTypeByCode(param.getCodeType()));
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
    public Map<String,Object> QueryCmd(@RequestBody CHMParams chmParams  ){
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
            TicketUtil.genTicket(order);
        }
        return new HashMap<>();
    }

    @RequestMapping("/dhTest")
    @IgnoreAuth
    public Map<String,Object> dhTest(@RequestBody DHTest test){
        HashMap<String,Object> map = new HashMap<>();
        LoginModule.init(new DisConnect(),new HaveReConnect());
        Boolean b = LoginModule.login(test.getIp(),test.getPort(), test.getUser(), test.getPass());
        map.put("flag",b);
        return map;
    }
    /////////////////面板///////////////////
    // 设备断线回调: 通过 CLIENT_Init 设置该回调函数，当设备出现断线时，SDK会调用该函数
    private static class DisConnect implements NetSDKLib.fDisConnect {
        public void invoke(NetSDKLib.LLong m_hLoginHandle, String pchDVRIP, int nDVRPort, Pointer dwUser) {
            System.out.printf("Device[%s] Port[%d] DisConnect!\n", pchDVRIP, nDVRPort);
            // 断线提示
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    System.err.println("断线");
                }
            });
        }
    }

    // 网络连接恢复，设备重连成功回调
    // 通过 CLIENT_SetAutoReconnect 设置该回调函数，当已断线的设备重连成功时，SDK会调用该函数
    private static class HaveReConnect implements NetSDKLib.fHaveReConnect {
        public void invoke(NetSDKLib.LLong m_hLoginHandle, String pchDVRIP, int nDVRPort, Pointer dwUser) {
            System.out.printf("ReConnect Device[%s] Port[%d]\n", pchDVRIP, nDVRPort);

            // 重连提示
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    System.err.println("重连");
                }
            });
        }
    }

    /***
     * 获取景区列表
     * @param scenicName 景区名称 模糊查询
     * @return
     */
    @RequestMapping("/list")
    public Result scenicList(String scenicName,String currentCoordinate ,@RequestParam(defaultValue = "1") Integer current, @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ScenicSpot> page = scenicSpotService.apiPage(scenicName, currentCoordinate,current, pageSize);
        return Result.ok(page);
    }
}
