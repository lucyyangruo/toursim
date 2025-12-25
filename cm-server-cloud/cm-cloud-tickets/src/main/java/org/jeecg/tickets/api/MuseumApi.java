package org.jeecg.tickets.api;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.tickets.museum.entity.Museum;
import org.jeecg.tickets.museum.entity.MuseumReserve;
import org.jeecg.tickets.museum.entity.MuseumReserveTicket;
import org.jeecg.tickets.museum.param.MuseumReserveParam;
import org.jeecg.tickets.museum.service.MuseumReserveService;
import org.jeecg.tickets.museum.service.MuseumService;
import org.jeecg.tickets.museum.view.MuseumReserveView;
import org.jeecg.tickets.museum.view.MuseumView;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Date;

@RequestMapping("tickets/api/museum")
@RestController
public class MuseumApi extends TicketsApi {

    private final MuseumService museumService;
    private final MuseumReserveService museumReserveService;

    public MuseumApi(MuseumService museumService, MuseumReserveService museumReserveService) {
        this.museumService = museumService;
        this.museumReserveService = museumReserveService;
    }
    @RequestMapping("/page")
    public Result page(String museumName ,@RequestParam(defaultValue = "1") Integer current, @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Museum> page = museumService.page(museumName,current,pageSize);
        return Result.ok(page);
    }
    @RequestMapping("/detail/{museumId}")
    public Result detail(@PathVariable String museumId) {
        MuseumView view= museumService.detail(museumId);
        return Result.ok(view);
    }
    @RequestMapping("/get/available/date")
    public Result getInterval(String museumId) {
        return Result.ok(museumService.getAvailableDate(museumId));
    }
    @RequestMapping("/get/intervals")
    public Result getInterval(String museumId, @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        ;
        return Result.ok(museumService.getDateInterval(museumId,date));
    }
    /***
     * 票务二维码校验
     */
    @RequestMapping("/verify")
    public Result verifyReserve(String verificationCode, String museumId) {
        return Result.ok(museumReserveService.verifyReserve(verificationCode, museumId));
    }
    @RequestMapping("/arrive")
    public Result arriveReserve(String verificationCode, String identityCode) {
        museumReserveService.arrive(verificationCode, identityCode);
        return Result.ok();
    }

    @RequestMapping("/reserve")
    public Result reserve(@RequestBody MuseumReserveParam param) {
        LocalDate localDate =  LocalDate.now();
        if (localDate.getYear() < 2026) {
            throw new JeecgBootException("未到预约开放时间");
        }
        if (param.getFilePath() != null && !param.getFilePath().isEmpty()) {
            museumService.addGroupReserve(param);
        }else{
           museumService.addReserve(param);
        }

        return Result.ok();
    }
    @RequestMapping("/get/mine/reserves")
    public Result getMineReserves(@RequestParam(defaultValue = "1") Integer current, @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<MuseumReserveTicket> page = museumReserveService.getMineReserves(current,pageSize);
        return Result.ok(page);
    }

    @RequestMapping("/cancel/reserve")
    public Result cancelReserves(String verificationCode) {
       museumReserveService.cancelReserves(verificationCode);
        return Result.ok();
    }


}
