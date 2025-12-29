package org.jeecg.tickets.api;


import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.jeecg.tickets.museum.entity.MuseumReserve;
import org.jeecg.tickets.museum.entity.TicketCommand;
import org.jeecg.tickets.museum.enums.CommandStatus;
import org.jeecg.tickets.museum.enums.MuseumStatus;
import org.jeecg.tickets.museum.service.MuseumReserveService;
import org.jeecg.tickets.museum.service.TicketCommandService;
import org.jeecg.tickets.utils.DHUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RequestMapping("/iclock")
@RestController
public class MuseumMachineApi {
    private String data = "";
    public static final String AES256_KEY = "0223454789ABCDEA0123456789ABDDEF";

    @Resource
    private TicketCommandService ticketCommandService;
    @Resource
    private MuseumReserveService museumReserveService;

    @RequestMapping(value = "/cdata", produces = "application/push", method = RequestMethod.GET)
    public String cdata(String SN) {
        System.out.println("cdata MACHINE:" + SN);
        return "OK";
    }
    @RequestMapping(value = "/ping", produces = "application/push", method = RequestMethod.GET)
    public String ping(String SN) {
        System.out.println("ping MACHINE:" + SN);
        return "OK";
    }
    @RequestMapping(value = "/getrequest", produces = "application/push", method = RequestMethod.GET)
    public String getrequest(String SN) {
        System.out.println("getrequest MACHINE:" + SN);
        return ticketCommandService.queryCommandBySnCode(SN);
    }

    @RequestMapping(value = "/devicecmd", produces = "application/push", method = RequestMethod.POST)
    public String devicecmd(String SN, String DataRecord) {
        // 定义正则表达式来匹配每行的格式
        Pattern pattern = Pattern.compile("ID=(.*)&Return=(.*)");

        // 按换行符分割字符串
        String[] lines = DataRecord.split("\n");

        List<TicketCommand> ticketCommands = new ArrayList<>();

        for (String line : lines) {
            line = line.trim();
            if (!line.isEmpty()) {
                Matcher matcher = pattern.matcher(line);
                if (matcher.matches()) {
                    String id = matcher.group(1);
                    String returnVal = matcher.group(2);

                    TicketCommand ticketCommand = ticketCommandService.queryById(Integer.parseInt(id));

                    if (Integer.parseInt(returnVal) >= 0) {
                        ticketCommand.setState(CommandStatus.EXECUTED.value);
                    }else {
                        ticketCommand.setFailReason(returnVal);
                        ticketCommand.setRetryNum(ticketCommand.getRetryNum() + 1);
                    }
                    ticketCommands.add(ticketCommand);
                }
            }
        }

        //修改命令执行状态
        ticketCommandService.batchUpdate(ticketCommands);

        return "OK";
    }

    @RequestMapping(value = "/cdata", produces = "application/push", method = RequestMethod.POST)
    public String cdata(String SN, String table, @RequestBody String DataRecord) {
        System.out.println("cdata MACHINE:" + SN);
        System.out.println("cdata Table:" + table);
        switch (table) {
            case "transaction":{ //事件处理
                // 定义正则表达式来提取pin、cardno和event的值
                String pinPattern = "pin=([^\\t]+)";
                String cardnoPattern = "cardno=([^\\t]+)";
                String eventPattern = "event=([^\\t]+)";

                // 提取pin值
                Pattern pinPat = Pattern.compile(pinPattern);
                Matcher pinMatcher = pinPat.matcher(DataRecord);
                String pin = pinMatcher.find() ? pinMatcher.group(1) : null;

                // 提取cardno值
                Pattern cardnoPat = Pattern.compile(cardnoPattern);
                Matcher cardnoMatcher = cardnoPat.matcher(DataRecord);
                String cardNo = cardnoMatcher.find() ? cardnoMatcher.group(1) : null;

                // 提取event值
                Pattern eventPat = Pattern.compile(eventPattern);
                Matcher eventMatcher = eventPat.matcher(DataRecord);
                String event = eventMatcher.find() ? eventMatcher.group(1) : null;

                if (Integer.parseInt(event) == 0 ||Integer.parseInt(event) == 14 ||Integer.parseInt(event) == 17 ){
                    // 核销二维码
                    List<MuseumReserve> museumReserveList = museumReserveService.queryByCodeAndState(DHUtils.encryptCard(cardNo));
                    if (museumReserveList != null && museumReserveList.size() > 0) {
                        MuseumReserve museumReserve = museumReserveList.get(0);
                        museumReserveService.arrive(DHUtils.encryptCard(cardNo), museumReserve.getIdentityCode());
                    }

                    List<MuseumReserve> reserveByCode = museumReserveService.queryByCodeAndState(DHUtils.encryptCard(cardNo));
                    if (reserveByCode == null || reserveByCode.size() == 0) {
                        // 闸机删除用户门禁权限
                        List<TicketCommand> ticketCommandList = new ArrayList<>();
                        TicketCommand ticketCommand = new TicketCommand();
                        String command = "DATA DELETE userauthorize Pin=" + pin;
                        ticketCommand.setCommand(command);
                        ticketCommand.setSnCode(SN);
                        ticketCommandList.add(ticketCommand);
                        // 闸机删除用户信息
                        TicketCommand ticketCommand1 = new TicketCommand();
                        String command1 = "DATA DELETE user Pin=" + pin;
                        ticketCommand1.setCommand(command1);
                        ticketCommand1.setSnCode(SN);
                        ticketCommandList.add(ticketCommand1);
                        ticketCommandService.batchSave(ticketCommandList);
                    }
                }
            }
        }
        return "OK";
    }

    @RequestMapping(value = "/registry", produces = "application/push")
    public String registry(String SN, @RequestBody String data) {
        System.out.println("registry MACHINE:" + SN);
        System.out.println(data);
        return "RegistryCode=1";
    }

    @RequestMapping(value = "/push", produces = "application/push")
    public String push(String SN) {
        System.out.println("push MACHINE:" + SN);
        this.data = "ServerName=MuseumServer\nServerVersion=0.0.1\nRequestDelay=2\nQRCodeDecryptType=2\nQRCodeDecryptKey="+AES256_KEY+"\n";
        return data;
    }

}
