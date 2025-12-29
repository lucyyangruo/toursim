package org.jeecg.tickets.museum.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.AES;
import org.jeecg.common.util.Md5Util;
import org.jeecg.tickets.museum.entity.*;
import org.jeecg.tickets.museum.enums.MuseumStatus;
import org.jeecg.tickets.museum.mapper.MuseumIntervalMapper;
import org.jeecg.tickets.museum.mapper.MuseumMapper;
import org.jeecg.tickets.museum.mapper.MuseumReserveMapper;
import org.jeecg.tickets.museum.param.MuseumReserveParam;
import org.jeecg.tickets.museum.param.Reserve;
import org.jeecg.tickets.museum.view.MuseumIntervalNode;
import org.jeecg.tickets.museum.view.MuseumIntervalView;
import org.jeecg.tickets.museum.view.MuseumReserveView;
import org.jeecg.tickets.museum.view.MuseumView;
import org.jeecg.tickets.utils.DHUtils;
import org.jeecg.tickets.utils.TicketUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class MuseumService {
    @Resource
    MuseumMapper museumMapper;
    @Resource
    MuseumIntervalMapper museumIntervalMapper;
    @Resource
    MuseumReserveMapper museumReserveMapper;
    @Resource
    TicketCommandService ticketCommandService;

    private final List<String> DEVICE_CODE = Arrays.asList("123456","147258","456789");

    public Page<Museum> page(String museumName, Integer pageNo, Integer pageSize) {
        Page<Museum> page = new Page<>(pageNo, pageSize);
        Integer count = museumMapper.count(museumName);
        List<Museum> museums = museumMapper.page(museumName, (pageNo - 1) * pageSize, pageSize);
        page.setRecords(museums);
        page.setTotal(count);
        return page;
    }

    public void save(Museum museum) {
        museum.setMuseumId(IdWorker.getIdStr());
        museum.setStatus(MuseumStatus.OPENING.code);
        museumMapper.save(museum);
    }

    public void edit(Museum museum) {
        museumMapper.edit(museum);
    }

    public void setInterval(MuseumIntervalView intervalView) {
        List<MuseumInterval> intervalList = intervalView.getIntervals();
        for (MuseumInterval museumInterval : intervalList) {
            museumInterval.setMuseumId(intervalView.getMuseumId());
        }
        if (intervalView.getIntervals().size() == 0) {
            throw new JeecgBootException("至少需要一个有效时段");
        }
        museumIntervalMapper.clearInterval(intervalView.getMuseumId());
        museumIntervalMapper.batchSave(intervalList);
    }

    public List<MuseumInterval> getIntervals(String museumId) {
        return museumIntervalMapper.getIntervals(museumId);
    }

    public List<MuseumReserve> getReserve(String museumId) {
        return museumReserveMapper.getReserve(museumId);
    }

    @Transactional
    public void addReserve(MuseumReserveParam param) {

        MuseumReserveTicket ticket = new MuseumReserveTicket();
        ticket.setMuseumId(param.getMuseumId());
        ticket.setBeginTime(param.getBeginTime());
        ticket.setEndTime(param.getEndTime());
        ticket.setMuseumName(museumMapper.detail(param.getMuseumId()).getMuseumName());
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userId = loginUser.getId();
        if (param.getUserId() != null && !param.getUserId().equals("")) {
            userId = param.getUserId();
        }
        String verificationCode = genMuseumCode(param.getMuseumId(), userId, param.getBeginTime(), param.getEndTime());
        ticket.setVerificationCode(verificationCode);
        ticket.setUserId(userId);
        museumReserveMapper.saveTicket(ticket);


        List<MuseumReserve> museumReserveList = new ArrayList<>();
        Set<String> identitySet = new HashSet<>();
        for (Reserve reserve : param.getReserveList()) {

            if (identitySet.contains(reserve.getIdentityCode())) {
                throw new JeecgBootException("该身份证重复预约：" + reserve.getIdentityCode());
            }
            identitySet.add(reserve.getIdentityCode());
            Integer number = museumReserveMapper.checkReserve(param.getMuseumId(), param.getBeginTime(), param.getEndTime(), reserve.getIdentityCode());
            if (number > 0) {
                throw new JeecgBootException("该身份证已于当前时段预约：" + reserve.getIdentityCode());
            }
            if (!checkIdentityCode(reserve.getIdentityCode())){
                throw new JeecgBootException("该身份证不合法：" + reserve.getIdentityCode());
            }
            MuseumReserve museumReserve = new MuseumReserve();
            museumReserve.setMuseumId(param.getMuseumId());
            museumReserve.setBeginTime(param.getBeginTime());
            museumReserve.setEndTime(param.getEndTime());
            museumReserve.setName(reserve.getName());
            museumReserve.setIdentityCode(reserve.getIdentityCode());
            museumReserve.setReserveStatus("reserve");
            museumReserve.setVerificationCode(verificationCode);
            museumReserveList.add(museumReserve);
        }


        museumReserveMapper.saveBatch(museumReserveList);
    }

    private String genMuseumCode(String museumId, String userId, Date beginTime, Date endTime) {
        String museumCode = Md5Util.md5Encode(museumId + userId + System.currentTimeMillis(), "UTF-8");
        String cardNo = museumCode.substring(5, 13).toUpperCase();
        //生成闸机命令
        String sNo = DHUtils.encryptCard(cardNo);
        // 解析有效期
        LocalDateTime localBeginTime = beginTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime localEndTime = endTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        int newBeginTime = OldEncodeTime(localBeginTime.getYear(), localBeginTime.getMonthValue(), localBeginTime.getDayOfMonth(), localBeginTime.getHour(), localBeginTime.getMinute(), localBeginTime.getSecond());
        int newEndTime = OldEncodeTime(localEndTime.getYear(), localEndTime.getMonthValue(), localEndTime.getDayOfMonth(), localEndTime.getHour(), localEndTime.getMinute(), localEndTime.getSecond());
        // 保存命令
        List<TicketCommand> commandList = new ArrayList<>();
        for (String deviceCode : DEVICE_CODE) {
            TicketCommand ticketCommand = new TicketCommand();
            // 下发用户信息命令
            String command = "DATA UPDATE user CardNo=\tPin=" + IdWorker.getIdStr() + "\tPassword=\tGroup=\tStartTime=" + newBeginTime + "\tEndTime=" + newEndTime + "\tName=T\tPrivilege=0";
            ticketCommand.setCommand(command);
            ticketCommand.setSnCode(deviceCode);
            commandList.add(ticketCommand);
            // 下发用户门禁权限命令
//            TicketCommand ticket = new TicketCommand();
            // 下发用户信息命令
//            String command1 = "DATA UPDATE userauthorize Pin=" + IdWorker.getIdStr() + "\tAuthorizeTimezoneId=\tAuthorizeDoorId=\tDevID=" + newBeginTime;
//            ticket.setCommand(command1);
//            ticket.setSnCode(deviceCode);
        }
        ticketCommandService.batchSave(commandList);
        return sNo;
    }

    private int OldEncodeTime(int year, int mon, int day, int hour, int min, int sec) {
        int tt;
        tt = ((year - 2000) * 12 * 31 + ((mon - 1) * 31) + day - 1) * (24 * 60 * 60)
                +(hour * 60 + min) * 60 + sec;
        return tt;
    }

    public void importReserve(MultipartFile file, String museumId) {
        List<MuseumReserve> museumReserveList = readFile(file);
        for (MuseumReserve museumReserve : museumReserveList) {
            museumReserve.setMuseumId(museumId);
        }
        museumReserveMapper.saveBatch(museumReserveList);
    }

    private List<MuseumReserve> readFile(MultipartFile file) {
        try {
            Workbook workbook = new XSSFWorkbook(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
            //TODO 解析

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    public MuseumView detail(String museumId) {
        return this.museumMapper.detail(museumId);
    }

    public List<String> getAvailableDate(String museumId) {
        MuseumView museumView = this.museumMapper.detail(museumId);
        Set<Integer> weekDays = new HashSet<>();
        for (String day : museumView.getOpeningDays().split(",")) {
            weekDays.add(Integer.valueOf(day));
        }
        LocalDate today = LocalDate.now();
        List<String> list = new ArrayList<>();
        int i = 0;
        while (i < 4) {
            if (!weekDays.contains(today.getDayOfWeek().getValue())) {
                today = today.plusDays(1);
                continue;
            } else {
                list.add(today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                i++;
            }
            today = today.plusDays(1);

        }
        return list;
    }

    public List<MuseumIntervalNode> getDateInterval(String museumId, Date date) {
        List<MuseumInterval> intervalList = this.museumIntervalMapper.getIntervals(museumId);
        List<MuseumIntervalNode> result = new ArrayList<>();
        for (MuseumInterval museumInterval : intervalList) {
            String beginTime = DateTimeFormatter.ofPattern("yyyy-MM-dd").format(date.toInstant().atZone(ZoneId.systemDefault())) + " " + museumInterval.getBeginTime();
            String endTime = DateTimeFormatter.ofPattern("yyyy-MM-dd").format(date.toInstant().atZone(ZoneId.systemDefault())) + " " + museumInterval.getEndTime();
            MuseumIntervalNode node = new MuseumIntervalNode();
            node.setBeginTime(beginTime);
            node.setEndTime(endTime);
            String label = museumInterval.getBeginTime() + " - " + museumInterval.getEndTime();
            if (museumInterval.getLimitNumber() == 0) {
                node.setNumber(9999);
                label = label + "(无限制)";
            } else {
                Integer number = museumReserveMapper.getReserveNumber(museumId, beginTime, endTime);
                Integer surplus = museumInterval.getLimitNumber() - number;
                if (surplus < 0) {
                    surplus = 0;
                }
                node.setNumber(surplus);
                label = label + "(可预约人数" + surplus + ")";
            }
            node.setLabel(label);
            result.add(node);
        }

        return result;
    }

    @Transactional
    public void addGroupReserve(MuseumReserveParam param) {
        List<MuseumReserve> museumReserves = new ArrayList<>();
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userId = loginUser.getId();
        String verificationCode = genMuseumCode(param.getMuseumId(), userId, param.getBeginTime(), param.getEndTime());
        ;
        String filePath = param.getFilePath();
        try {
            URI file = new URI(filePath);
            Workbook workbook = new HSSFWorkbook(file.toURL().openStream());
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.rowIterator();
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                if (row.getRowNum() == 0) { // 标题行跳过
                    continue;
                }
                Cell cell = row.getCell(0);
                String name = cell.getStringCellValue();
                cell = row.getCell(2);
                String identityCode = cell.getStringCellValue();
                MuseumReserve museumReserve = new MuseumReserve();
                museumReserve.setMuseumId(param.getMuseumId());
                museumReserve.setBeginTime(param.getBeginTime());
                museumReserve.setEndTime(param.getEndTime());
                museumReserve.setName(name);
                museumReserve.setIdentityCode(identityCode);
                museumReserve.setReserveStatus("reserve");
                museumReserve.setVerificationCode(verificationCode);
                museumReserves.add(museumReserve);
            }
            Set<String> identitySet = new HashSet<>();
            for (MuseumReserve reserve : museumReserves) {

                if (identitySet.contains(reserve.getIdentityCode())) {
                    throw new JeecgBootException("该身份证重复预约：" + reserve.getIdentityCode());
                }
                identitySet.add(reserve.getIdentityCode());
                Integer number = museumReserveMapper.checkReserve(param.getMuseumId(), param.getBeginTime(), param.getEndTime(), reserve.getIdentityCode());
                if (number > 0) {
                    throw new JeecgBootException("该身份证已于当前时段预约：" + reserve.getIdentityCode());
                }
                if (!checkIdentityCode(reserve.getIdentityCode())){
                    throw new JeecgBootException("该身份证不合法：" + reserve.getIdentityCode());
                }
            }
            if (museumReserves.size() == 0) {
                throw new JeecgBootException("未解析到预约信息");
            }
            museumReserveMapper.saveBatch(museumReserves);
            MuseumReserveTicket ticket = new MuseumReserveTicket();
            ticket.setMuseumId(param.getMuseumId());
            ticket.setBeginTime(param.getBeginTime());
            ticket.setEndTime(param.getEndTime());
            ticket.setMuseumName(museumMapper.detail(param.getMuseumId()).getMuseumName());
            if (param.getUserId() != null && !param.getUserId().equals("")) {
                userId = param.getUserId();
            }
            ticket.setVerificationCode(verificationCode);
            ticket.setUserId(userId);
            museumReserveMapper.saveTicket(ticket);
            MuseumReserveGroup group = new MuseumReserveGroup();
            group.setGroupAdmin(param.getGroupAdmin());
            group.setGroupName(param.getGroupName());
            group.setGroupContact(param.getGroupContact());
            group.setVerificationCode(verificationCode);
            museumReserveMapper.saveGroup(group);
        } catch (URISyntaxException | MalformedURLException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) {
        MuseumReserveParam param = new MuseumReserveParam();
        param.setFilePath("https://ly.shuzhishehui.cn/doc/group.xls");
        String filePath = param.getFilePath();
        try {
            URI file = new URI(filePath);

            Workbook workbook = new HSSFWorkbook(file.toURL().openStream());
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.rowIterator();
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                if (row.getRowNum() == 0) { // 标题行跳过

                }
            }
        } catch (URISyntaxException | MalformedURLException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    private boolean checkIdentityCode(String identityCode) {
        if (identityCode == null || identityCode.length() < 18) {
            return false;
        }
        identityCode = identityCode.toUpperCase(); //将末尾可能存在的x转成X
        //检验码
        if (identityCode.charAt(17) != getLastChar(identityCode)){
            return false;
        }

        return true;
    }


    //根据身份证号码的前17位计算校验码
    public char getLastChar(String idNum) //由于这个功能比较独立，就分离出来
    {
        final int[] w = {0, 7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
        final char[] ch = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'}; //这就是为什么一开始将末尾可能存在的x转成X的原因
        int res = 0;
        for (int i = 0; i < 17; i++) {
            int t = idNum.charAt(i) - '0';
            res += (t * w[i + 1]);
        }
        return ch[res % 11];
    }
}
