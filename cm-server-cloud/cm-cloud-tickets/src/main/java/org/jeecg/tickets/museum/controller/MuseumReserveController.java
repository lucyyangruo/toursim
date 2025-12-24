package org.jeecg.tickets.museum.controller;

import org.jeecg.common.api.vo.Result;
import org.jeecg.tickets.museum.service.MuseumReserveService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tickets/museum/reserve")
public class MuseumReserveController {
    private final MuseumReserveService museumReserveService;

    public MuseumReserveController(MuseumReserveService museumReserveService) {
        this.museumReserveService = museumReserveService;
    }

    @RequestMapping("/page")
    public Result page(String museumId, String beginTime, String endTime, String identityCode, @RequestParam(defaultValue = "1") Integer pageNo, @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.ok(museumReserveService.adminPage(museumId, beginTime, endTime, identityCode, pageNo, pageSize));
    }
}
