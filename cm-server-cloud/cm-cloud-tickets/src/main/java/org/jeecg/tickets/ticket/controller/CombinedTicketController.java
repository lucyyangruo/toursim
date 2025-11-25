package org.jeecg.tickets.ticket.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.tickets.scenic.view.ScenicTicketView;
import org.jeecg.tickets.ticket.entity.CombinedTicket;
import org.jeecg.tickets.ticket.service.CombinedTicketService;
import org.jeecg.tickets.ticket.view.CombinedTicketView;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tickets/union")
public class CombinedTicketController {

    private final CombinedTicketService combinedTicketService;

    public CombinedTicketController(CombinedTicketService combinedTicketService) {
        this.combinedTicketService = combinedTicketService;
    }

    @RequestMapping("/page")
    public Result page(String ticketName, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                       @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<CombinedTicket> page = combinedTicketService.page(ticketName, pageNo, pageSize);
        return Result.ok(page);
    }

    @RequestMapping("/detail")
    public Result detail(String ticketCode) {
        CombinedTicket combinedTicket = combinedTicketService.getTicketByCode(ticketCode);
        return Result.ok(combinedTicket);
    }

    @RequestMapping("/add")
    public Result add(@RequestBody CombinedTicketView combinedTicketView) {
        combinedTicketService.add(combinedTicketView);
        return Result.ok();
    }

    @RequestMapping("/edit")
    public Result edit(@RequestBody CombinedTicket combinedTicket) {
        combinedTicketService.edit(combinedTicket);
        return Result.ok();
    }
    @RequestMapping("/switch")
    public Result switchStatus(@RequestBody CombinedTicket combinedTicket) {
        combinedTicketService.switchStatus(combinedTicket);
        return Result.ok();
    }
    @RequestMapping("/get/sub/tickets")
    public Result getSubTickets(@RequestBody CombinedTicket combinedTicket) {
        return Result.ok(combinedTicketService.getSubTickets(combinedTicket));
    }
    @RequestMapping("/set/sub/tickets")
    public Result setSubTickets(@RequestBody CombinedTicketView combinedTicketView) {
        combinedTicketService.setSubTickets(combinedTicketView);
        return Result.ok();
    }
    @RequestMapping("/all/tickets")
    public Result allTickets(String ticketName) {
        return Result.ok(combinedTicketService.allTickets(ticketName));
    }

}
