package org.jeecg.tickets.ticket.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.tickets.ticket.entity.TicketOrder;
import org.jeecg.tickets.ticket.entity.TicketRefundInfo;
import org.jeecg.tickets.ticket.service.TicketOrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ticket/order")
public class TicketOrderController {
    private final TicketOrderService ticketOrderService;

    public TicketOrderController(TicketOrderService ticketOrderService) {
        this.ticketOrderService = ticketOrderService;
    }

    @RequestMapping("/page")
    public Result page(@RequestParam Integer pageNo, @RequestParam Integer pageSize){
        return Result.ok(ticketOrderService.page(null,pageNo,pageSize));
    }
    @RequestMapping("/refund/page")
    public Result refundPage(@RequestParam Integer pageNo, @RequestParam Integer pageSize){

        return Result.ok(ticketOrderService.refundPage(pageNo,pageSize));
    }
    @RequestMapping(value = "/refund",method = RequestMethod.POST)
    public Result refund(@RequestBody TicketRefundInfo ticketRefundInfo){
        ticketOrderService.refund(ticketRefundInfo);
        return Result.ok();
    }
}
