package org.jeecg.tickets.scenic.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.tickets.scenic.entity.ScenicSpot;
import org.jeecg.tickets.scenic.entity.ScenicTicket;
import org.jeecg.tickets.scenic.service.ScenicTicketService;
import org.jeecg.tickets.scenic.view.ScenicTicketView;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tickets/scenic/ticket")
public class ScenicTicketController {
    private final ScenicTicketService scenicTicketService;

    public ScenicTicketController(ScenicTicketService scenicTicketService) {
        this.scenicTicketService = scenicTicketService;
    }

    @RequestMapping("/page")
    public Result page(String scenicId,String ticketName, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                       @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<ScenicTicketView> page = scenicTicketService.page(scenicId,ticketName, pageNo, pageSize);
        return Result.ok(page);
    }

    @RequestMapping("/add")
    public Result add(@RequestBody ScenicTicketView scenicTicketView) {
        scenicTicketService.add(scenicTicketView);
        return Result.ok();
    }

    @RequestMapping("/edit")
    public Result edit(@RequestBody ScenicTicket scenicTicket) {
        scenicTicketService.edit(scenicTicket);
        return Result.ok();
    }

    @RequestMapping("/detail")
    public Result detail(String ticketCode) {
        ScenicTicketView scenicTicketView = scenicTicketService.detail(ticketCode);
        return Result.ok(scenicTicketView);
    }
}
