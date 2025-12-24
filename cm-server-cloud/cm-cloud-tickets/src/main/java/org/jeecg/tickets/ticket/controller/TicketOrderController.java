package org.jeecg.tickets.ticket.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.tickets.ticket.entity.TicketOrder;
import org.jeecg.tickets.ticket.entity.TicketRefundInfo;
import org.jeecg.tickets.ticket.service.TicketOrderService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequestMapping("/ticket/order")
public class TicketOrderController {
    private final TicketOrderService ticketOrderService;

    public TicketOrderController(TicketOrderService ticketOrderService) {
        this.ticketOrderService = ticketOrderService;
    }

    @RequestMapping("/page")
    public Result page(@DateTimeFormat(pattern = "yyyy-MM-dd") Date date, @RequestParam(defaultValue = "1") Integer pageNo, @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.ok(ticketOrderService.adminPage(date, pageNo, pageSize));
    }

    @RequestMapping("/count_sale")
    public Result countSale(@DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        return Result.ok(ticketOrderService.countSale(date));
    }
    @RequestMapping("/count_sale_pie")
    public Result countSalePie(@DateTimeFormat(pattern = "yyyy-MM-dd") Date beginDate, @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endDate) {
        return Result.ok(ticketOrderService.countSaleDetails(beginDate, endDate));
    }

    @RequestMapping("/count_sale_days")
    public Result countSaleDays(@DateTimeFormat(pattern = "yyyy-MM-dd") Date date) {
        List<Map<String, Object>> mapList = ticketOrderService.countSaleDays(date);
        Map<String, List<Map<String, Object>>> result = new HashMap<>();
        for (Map<String, Object> map : mapList) {
            map.put("number", new BigDecimal(map.get("number").toString()).intValue());
            String key = map.get("ticket_name").toString();
            if (!result.containsKey(key)) {
                result.put(key, new ArrayList<>());
            }

            result.get(key).add(map);
        }
        for (List<Map<String, Object>> list: result.values()) {
            zeroPadding(list,date);
        }
        return Result.ok(result);
    }

    private void zeroPadding(List<Map<String, Object>> list, Date paramDate) {
        if (list == null || list.isEmpty()) {
            return;
        }
        LocalDate date = LocalDate.now();
        LocalDate moveDate = LocalDate.now();
        if (paramDate != null) {
           date = paramDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
           moveDate = paramDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }


        Set<String> set = new HashSet<>();
        while (date.plusDays(-7).isBefore(moveDate)) {
            set.add(moveDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            moveDate = moveDate.plusDays(-1);

        }
        for (String key : set) {
            boolean flag = true;
            for (Map<String, Object> map : list) {
                if (map.get("date").toString().equals(key)) {
                    flag = false;
                    break;
                }
            }
            if (flag) {
                Map<String, Object> map = new HashMap<>();
                map.put("date", key);
                map.put("number", 0);
                map.put("ticket_name", list.get(0).get("ticket_name").toString());
                list.add(map);
            }
        }
    }

}
