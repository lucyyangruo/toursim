package org.jeecg.tickets.utils;

import cn.hutool.core.util.RandomUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.util.Md5Util;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.tickets.lib.DaHuaSDK;
import org.jeecg.tickets.scenic.service.ScenicTicketService;
import org.jeecg.tickets.scenic.view.ScenicTicketView;
import org.jeecg.tickets.ticket.entity.*;
import org.jeecg.tickets.ticket.enums.TicketCategory;
import org.jeecg.tickets.ticket.enums.TicketItemStatus;
import org.jeecg.tickets.ticket.enums.TicketType;
import org.jeecg.tickets.ticket.enums.VerificationCategory;
import org.jeecg.tickets.ticket.service.CombinedTicketService;
import org.jeecg.tickets.ticket.service.TicketItemService;
import org.jeecg.tickets.ticket.service.TicketStubService;
import org.jeecg.tickets.ticket.service.TicketVerificationService;
import org.jeecg.tickets.view.DHProperties;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.jeecg.tickets.utils.safe.TOTP.generateSecretKey;

@Slf4j
public class TicketUtil {
    /**
     * 票根代码生成
     */
    public static String genTicketCode(TicketCategory ticketCategory) {
        switch (ticketCategory) {
            case TRAFFIC:
                return "T" + UUID.randomUUID().toString().replaceAll("-", "");
            case SCENIC:
                return "S" + UUID.randomUUID().toString().replaceAll("-", "");
            case SERVICE:
                return "V" + UUID.randomUUID().toString().replaceAll("-", "");
            case UNION:
                return "U" + UUID.randomUUID().toString().replaceAll("-", "");
            default:
                throw new JeecgBootException("无效的票务类型");
        }
    }

    /**
     * 实际票码生成
     */
    public static String genVerificationCode(TicketStub ticketStub, String userId) {
        VerificationCategory verificationCategory = VerificationCategory.getVerificationCategoryByCode(ticketStub.getVerificationCategory());
        if (verificationCategory == null) {
            throw new JeecgBootException("无效的校验类型");
        }
        switch (verificationCategory) {
            case ONCE:
            case TIMES:
                return Md5Util.md5Encode(ticketStub.getTicketCode() + userId + System.currentTimeMillis(), "UTF-8");
            case TERM:
                return generateSecretKey(ticketStub.getTicketCode() + userId);
        }
        return null;
    }

    public static void genTicket(TicketOrder order) {
        switch (TicketCategory.getTicketCategory(order.getTicketCategory())) {
            case TRAFFIC:
            case SERVICE:
            case SCENIC: {
                TicketItem ticketItem = new TicketItem();
                TicketStubService ticketStubService = SpringContextUtils.getBean(TicketStubService.class);
                TicketStub stub = ticketStubService.getStubByCode(order.getTicketCode());
                String verificationCode = genVerificationCode(stub, order.getUserId());
                ticketItem.setTicketStatus(TicketItemStatus.EFFECTIVE.code);
                VerificationCategory verificationCategory = VerificationCategory.getVerificationCategoryByCode(stub.getVerificationCategory());
                if (verificationCategory == null) {
                    throw new JeecgBootException("无效的校验类型");
                }
                ticketItem.setTicketCategory(stub.getTicketCategory());
                ticketItem.setTicketName(order.getTicketName());
                ticketItem.setVerificationCode(verificationCode);
                ticketItem.setVerificationCategory(stub.getVerificationCategory());
                ticketItem.setTicketCode(order.getTicketCode());
                ticketItem.setUserId(order.getUserId());
                ticketItem.setVerificationDate(order.getVerificationDate());
                ticketItem.setVerificationCode(verificationCode);
                ticketItem.setIdentityCode(order.getIdentityCode());
                TicketItemService ticketItemService = SpringContextUtils.getBean(TicketItemService.class);
                ticketItem.setItemId(order.getOrderCode());
                ticketItemService.save(ticketItem);
                TicketVerification verification = new TicketVerification();
                String ticketType = stub.getTicketType();
                for (String ticketTypeCode : ticketType.split(",")) {
                    if (TicketType.ID_CARD.code.equals(ticketTypeCode)) {
                        verification.setIdentityCode(order.getIdentityCode());
                    }
                }
                verification.setVerificationDate(order.getVerificationDate());
                verification.setVerificationCode(verificationCode);
                verification.setVerificationTimes(stub.getVerificationTimes() * (order.getIdentityCode().split(",").length));
                TicketVerificationService verificationService = SpringContextUtils.getBean(TicketVerificationService.class);

                switch (verificationCategory) {
                    case ONCE:
                    case TIMES:
                        verificationService.save(verification);
                }
                if (LocalDate.now().equals(order.getVerificationDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate())) { //当日票据
                    ScenicTicketService scenicTicketService = SpringContextUtils.getBean(ScenicTicketService.class);
                    ScenicTicketView scenicTicketView = scenicTicketService.detail(ticketItem.getTicketCode());
                    if ("1988521017515040769".equals(scenicTicketView.getScenicId())) {
                        log.info("开始推送票据,scenicId: {}",scenicTicketView.getScenicId());
                        TicketItem item =  new TicketItem();
                        item.setUserId(ticketItem.getUserId());
                        item.setTicketName(ticketItem.getUserId());
                        item.setIdentityCode(ticketItem.getIdentityCode());
                        item.setVerificationCode(verificationCode);
                        DaHuaSDK.sendTicket(item,52121);
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                        DaHuaSDK.sendTicket(item,52122);
                        log.info("结束推送票据");
                    }
                }

                break;
            }
            case UNION:
                CombinedTicketService combinedTicketService = SpringContextUtils.getBean(CombinedTicketService.class);
                CombinedTicket combinedTicket = combinedTicketService.getTicketByCode(order.getTicketCode());
                if (combinedTicket == null) {
                    throw new JeecgBootException("没有联票");
                }
                List<UnionTicketInfo> unionTicketInfoList = combinedTicketService.getCombinedInfo(combinedTicket.getTicketCode());
                int i = 1;
                for (UnionTicketInfo unionTicketInfo : unionTicketInfoList) {
                    switch (TicketCategory.getTicketCategory(unionTicketInfo.getTicketCategory())) {
                        case TRAFFIC:
                        case SERVICE:
                        case SCENIC: {
                            TicketItem ticketItem = new TicketItem();
                            TicketStubService ticketStubService = SpringContextUtils.getBean(TicketStubService.class);
                            TicketStub stub = ticketStubService.getStubByCode(unionTicketInfo.getTicketCode());
                            ScenicTicketService scenicTicketService = SpringContextUtils.getBean(ScenicTicketService.class);
                            ScenicTicketView scenicTicketView = scenicTicketService.detail(unionTicketInfo.getTicketCode());
                            String verificationCode = genVerificationCode(stub, order.getUserId());
                            ticketItem.setTicketStatus(TicketItemStatus.EFFECTIVE.code);
                            ticketItem.setTicketName(scenicTicketView.getTicketName());
                            ticketItem.setTicketCategory(stub.getTicketCategory());
                            ticketItem.setVerificationCode(verificationCode);
                            ticketItem.setVerificationCategory(stub.getVerificationCategory());
                            ticketItem.setTicketCode(unionTicketInfo.getTicketCode());
                            ticketItem.setUserId(order.getUserId());
                            ticketItem.setVerificationDate(order.getVerificationDate());
                            ticketItem.setVerificationCode(verificationCode);
                            ticketItem.setIdentityCode(order.getIdentityCode());
                            TicketItemService ticketItemService = SpringContextUtils.getBean(TicketItemService.class);
                            ticketItem.setItemId(order.getOrderCode() + "_" + i);
                            ticketItemService.save(ticketItem);
                            TicketVerification verification = new TicketVerification();
                            String ticketType = stub.getTicketType();
                            for (String ticketTypeCode : ticketType.split(",")) {
                                if (TicketType.ID_CARD.code.equals(ticketTypeCode)) {
                                    verification.setIdentityCode(order.getIdentityCode());
                                }
                            }
                            verification.setVerificationDate(order.getVerificationDate());
                            verification.setVerificationCode(verificationCode);
                            verification.setVerificationTimes(stub.getVerificationTimes() * (order.getIdentityCode().split(",").length));
                            TicketVerificationService verificationService = SpringContextUtils.getBean(TicketVerificationService.class);
                            VerificationCategory verificationCategory = VerificationCategory.getVerificationCategoryByCode(stub.getVerificationCategory());
                            if (verificationCategory == null) {
                                throw new JeecgBootException("无效的校验类型");
                            }
                            switch (verificationCategory) {
                                case ONCE:
                                case TIMES:
                                    verificationService.save(verification);
                            }
                            // 当日票据
                            if (LocalDate.now().equals(order.getVerificationDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate())) {
                                log.info("开始推送联票票据,scenicId: {}",scenicTicketView.getScenicId());
                                TicketItem item =  new TicketItem();
                                item.setUserId(order.getUserId());
                                item.setTicketName(order.getUserId());
                                item.setIdentityCode(order.getIdentityCode());
                                item.setVerificationCode(verificationCode);
                                DaHuaSDK.sendTicket(item,52121);
                                try {
                                    Thread.sleep(2000);
                                } catch (InterruptedException e) {
                                    throw new RuntimeException(e);
                                }
                                DaHuaSDK.sendTicket(item,52122);
                                log.info("结束推送票据");
                            }
                            break;
                        }
                    }
                    i++;
                }

        }
    }

    private static void sendTicket(TicketItem ticketItem) {


    }
}

