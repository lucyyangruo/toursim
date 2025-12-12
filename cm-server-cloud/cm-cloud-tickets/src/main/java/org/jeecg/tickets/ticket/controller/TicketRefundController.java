package org.jeecg.tickets.ticket.controller;

import org.jeecg.common.api.vo.Result;
import org.jeecg.tickets.ticket.entity.TicketOrder;
import org.jeecg.tickets.ticket.entity.TicketRefundInfo;
import org.jeecg.tickets.ticket.service.TicketRefundInfoService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ticket/refund")
public class TicketRefundController {
    private final TicketRefundInfoService ticketRefundInfoService;

    public TicketRefundController(TicketRefundInfoService ticketRefundInfoService) {
        this.ticketRefundInfoService = ticketRefundInfoService;
    }

    @RequestMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer pageNo, @RequestParam(defaultValue = "10") Integer pageSize, TicketOrder ticketOrder) {
        return Result.ok(ticketRefundInfoService.page(pageNo,pageSize,ticketOrder));
    }
    @RequestMapping("/reject_refund")
    public Result rejectRefund(@RequestBody TicketRefundInfo ticketRefundInfo) {
        ticketRefundInfoService.rejectRefund(ticketRefundInfo);
        return Result.ok();
    }
    @RequestMapping("/do_refund")
    public Result doRefund(@RequestBody TicketRefundInfo ticketRefundInfo) {
        ticketRefundInfoService.doRefund(ticketRefundInfo);
        return Result.ok();
    }

}
