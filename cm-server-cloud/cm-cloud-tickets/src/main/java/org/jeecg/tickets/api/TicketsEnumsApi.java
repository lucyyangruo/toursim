package org.jeecg.tickets.api;

import org.jeecg.common.api.vo.Result;
import org.jeecg.tickets.scenic.enums.DeviceBrand;
import org.jeecg.tickets.scenic.enums.DeviceCategory;
import org.jeecg.tickets.scenic.enums.ScenicLevel;
import org.jeecg.tickets.scenic.enums.ScenicStatus;
import org.jeecg.tickets.ticket.enums.*;
import org.jeecg.tickets.view.SelectNode;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/tickets/enum")
public class TicketsEnumsApi{
    @RequestMapping("/scenic/level")
    public Result<List<SelectNode>> getScenicLevel() {
        List<SelectNode> selectNodes = new ArrayList<>();
        for (ScenicLevel scenicLevel : ScenicLevel.values()) {
            SelectNode selectNode = new SelectNode(scenicLevel.value, scenicLevel.code);
            selectNodes.add(selectNode);
        }
        return Result.ok(selectNodes);
    }

    @RequestMapping("/scenic/status")
    public Result getScenicStatus() {
        List<SelectNode> selectNodes = new ArrayList<>();
        for (ScenicStatus enumItem : ScenicStatus.values()) {
            SelectNode selectNode = new SelectNode(enumItem.value, enumItem.code);
            selectNodes.add(selectNode);
        }
        return Result.ok(selectNodes);
    }

    @RequestMapping("/ticket/category")
    public Result getTicketCategory() {
        List<SelectNode> selectNodes = new ArrayList<>();
        for (TicketCategory enumItem : TicketCategory.values()) {
            SelectNode selectNode = new SelectNode(enumItem.value, enumItem.code);
            selectNodes.add(selectNode);
        }
        return Result.ok(selectNodes);
    }

    @RequestMapping("/ticket/type")
    public Result getTicketType() {
        List<SelectNode> selectNodes = new ArrayList<>();
        for (TicketType enumItem : TicketType.values()) {
            SelectNode selectNode = new SelectNode(enumItem.value, enumItem.code);
            selectNodes.add(selectNode);
        }
        return Result.ok(selectNodes);
    }
    @RequestMapping("/ticket/status")
    public Result getTicketStatus() {
        List<SelectNode> selectNodes = new ArrayList<>();
        for (TicketStatus enumItem : TicketStatus.values()) {
            SelectNode selectNode = new SelectNode(enumItem.value, enumItem.code.toString());
            selectNodes.add(selectNode);
        }
        return Result.ok(selectNodes);
    }

    @RequestMapping("/verification/category")
    public Result getVerificationCategory() {
        List<SelectNode> selectNodes = new ArrayList<>();
        for (VerificationCategory enumItem : VerificationCategory.values()) {
            SelectNode selectNode = new SelectNode(enumItem.value, enumItem.code);
            selectNodes.add(selectNode);
        }
        return Result.ok(selectNodes);
    }

    @RequestMapping("/verification/chanel")
    public Result getVerificationChannel() {
        List<SelectNode> selectNodes = new ArrayList<>();
        for (VerificationChannel enumItem : VerificationChannel.values()) {
            SelectNode selectNode = new SelectNode(enumItem.value, enumItem.code);
            selectNodes.add(selectNode);
        }
        return Result.ok(selectNodes);
    }
    @RequestMapping("/device/brand")
    public Result getDeviceBrand() {
        List<SelectNode> selectNodes = new ArrayList<>();
        for (DeviceBrand enumItem : DeviceBrand.values()) {
            SelectNode selectNode = new SelectNode(enumItem.value, enumItem.code);
            selectNodes.add(selectNode);
        }
        return Result.ok(selectNodes);
    }
    @RequestMapping("/device/category")
    public Result getDeviceCategory() {
        List<SelectNode> selectNodes = new ArrayList<>();
        for (DeviceCategory enumItem : DeviceCategory.values()) {
            SelectNode selectNode = new SelectNode(enumItem.value, enumItem.code);
            selectNodes.add(selectNode);
        }
        return Result.ok(selectNodes);
    }

}
