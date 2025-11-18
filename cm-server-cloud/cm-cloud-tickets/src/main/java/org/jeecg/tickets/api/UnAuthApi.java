package org.jeecg.tickets.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import org.jeecg.tickets.ticket.service.TicketItemService;
import org.jeecg.tickets.ticket.service.TicketOrderService;
import org.jeecg.tickets.ticket.service.TicketVerificationService;
import org.jeecg.tickets.utils.TicketUtil;
import org.jeecg.tickets.veiw.PayResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    public Map<String,Object> CheckCode(CHMParams params){
        boolean success = ticketVerificationService.checkHDTicket(params.getCodeVal());
        Map<String, Object> map = new HashMap<>();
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
    public Map<String,Object> payStatus(@RequestBody PayResult payResult){
        System.err.println("接到的参数为"+payResult);
        if("1".equals(payResult.getResult())){
            //支付成功，出票
            String orderCode = payResult.getReqTraceNum();
            TicketOrder order = ticketOrderService.getOrderByCode(orderCode);
            order.setOrderStatus(1);
            TicketUtil.genTicket(order);
        }
        return new HashMap<>();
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
