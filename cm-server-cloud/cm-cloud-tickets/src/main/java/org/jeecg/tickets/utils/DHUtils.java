package org.jeecg.tickets.utils;


import com.netsdk.common.Base64;
import com.netsdk.common.Res;

import com.netsdk.lib.NetSDKLib;
import com.netsdk.lib.ToolKits;
import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.common.util.DateUtils;

import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.tickets.ticket.entity.USER_INFO;
import org.jeecg.tickets.ticket.service.TicketItemService;
import org.jeecg.tickets.ticket.service.TicketVerificationService;

import javax.swing.*;

import java.io.UnsupportedEncodingException;
import java.security.Security;
import java.time.LocalDate;
import java.util.List;

import static com.netsdk.demo.module.AttendanceModule.TIME_OUT;
import static com.netsdk.demo.module.LoginModule.*;
import static com.netsdk.lib.NetSDKLib.EM_NET_RECORD_TYPE.NET_RECORD_ACCESSCTLCARD;
import static com.netsdk.lib.NetSDKLib.NET_DEVSTATE_DEV_RECORDSET_EX;
import static com.netsdk.lib.enumeration.ENUMERROR.getErrorCode;
import static org.jeecg.tickets.utils.DHLoginManager.AES256_KEY;

@Slf4j
public class DHUtils {

    /**
     * 批量添加/修改用户
     */
    public static void addUser(List<USER_INFO> userInfos, Integer port) {

        // 用户操作类型
        // 添加用户
        int emtype = NetSDKLib.NET_EM_ACCESS_CTL_USER_SERVICE.NET_EM_ACCESS_CTL_USER_SERVICE_INSERT;

        // 添加的用户个数
        int nMaxNum = userInfos.size();

        /**
         * 用户信息数组
         */
        // 先初始化用户信息数组
        NetSDKLib.NET_ACCESS_USER_INFO[] users = new NetSDKLib.NET_ACCESS_USER_INFO[nMaxNum];
        // 初始化返回的失败信息数组
        NetSDKLib.FAIL_CODE[] failCodes = new NetSDKLib.FAIL_CODE[nMaxNum];

        for (int i = 0; i < nMaxNum; i++) {
            users[i] = new NetSDKLib.NET_ACCESS_USER_INFO();
            failCodes[i] = new NetSDKLib.FAIL_CODE();
        }

        /**
         * 用户信息赋值
         */
        for (int i = 0; i < nMaxNum; i++) {
            // 用户ID, 用于后面的添加卡、人脸、信息
            System.arraycopy(userInfos.get(i).userId.getBytes(), 0,
                    users[i].szUserID, 0, userInfos.get(i).userId.getBytes().length);

            // 用户ID, 用于后面的添加卡、人脸、信息
            System.arraycopy(userInfos.get(i).identityCode.getBytes(), 0,
                    users[i].szCitizenIDNo, 0, userInfos.get(i).identityCode.getBytes().length);

            // 用户名称
            try {
                System.arraycopy(userInfos.get(i).userName.getBytes("GBK"), 0,
                        users[i].szName, 0,
                        userInfos.get(i).userName.getBytes("GBK").length);
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }

            // 用户类型
            users[i].emUserType = NetSDKLib.NET_ENUM_USER_TYPE.NET_ENUM_USER_TYPE_NORMAL;

            // 来宾卡的通行次数
            users[i].nUserTime = 1;

            // 有效门数, 门个数 表示双门控制器
            users[i].nDoorNum = 1;

            // 有权限的门序号, 表示第一个门有权限
            users[i].nDoors[0] = 0;

            // 与门数对应
            users[i].nTimeSectionNum = 1;

            // 表示第一个门全天有效
            users[i].nTimeSectionNo[0] = 255;

            // 开始有效期
            users[i].stuValidBeginTime.setTime(DateUtils.getYear(), DateUtils.getMonth() + 1, DateUtils.getDay(), 1, 0, 0);

            // 结束有效期
            users[i].stuValidEndTime.setTime(DateUtils.getYear(), DateUtils.getMonth() + 1, DateUtils.getDay(), 23, 59, 59);
        }

        // /////////////////////////// 以下固定写法
        // /////////////////////////////////////
        /**
         * 入参
         */
        NetSDKLib.NET_IN_ACCESS_USER_SERVICE_INSERT stIn = new NetSDKLib.NET_IN_ACCESS_USER_SERVICE_INSERT();
        stIn.nInfoNum = nMaxNum;
        stIn.pUserInfo = new Memory(users[0].size() * nMaxNum); // 申请内存
        stIn.pUserInfo.clear(users[0].size() * nMaxNum);

        // 将用户信息传给指针
        ToolKits.SetStructArrToPointerData(users, stIn.pUserInfo);

        /**
         * 出参
         */
        NetSDKLib.NET_OUT_ACCESS_USER_SERVICE_INSERT stOut = new NetSDKLib.NET_OUT_ACCESS_USER_SERVICE_INSERT();
        stOut.nMaxRetNum = nMaxNum;
        stOut.pFailCode = new Memory(failCodes[0].size() * nMaxNum); // 申请内存
        stOut.pFailCode.clear(failCodes[0].size() * nMaxNum);

        ToolKits.SetStructArrToPointerData(failCodes, stOut.pFailCode);

        stIn.write();
        stOut.write();
        if (netsdk.CLIENT_OperateAccessUserService(DHLoginManager.getLoginHandle(port), emtype,
                stIn.getPointer(), stOut.getPointer(), TIME_OUT)) {
            // 将指针转为具体的信息
            ToolKits.GetPointerDataToStructArr(stOut.pFailCode, failCodes);



            /**
             * 具体的打印信息
             */
            for (int i = 0; i < nMaxNum; i++) {
                System.out.println("[" + i + "]添加用户结果："
                        + failCodes[i].nFailCode);
            }
        } else {
            System.err.println("添加用户失败, " + getErrorCode());
        }

        stIn.read();
        stOut.read();
    }

    /**
     * 添加卡
     */
    public static void addCard(List<USER_INFO> userInfos, String verificationCode, Integer port) {
        String cardNo = verificationCode.substring(5,13).toUpperCase();
        System.err.println("添加卡片" + cardNo);
        USER_INFO userInfo = userInfos.get(0);
        // 用户操作类型
        // 添加用户
        int emtype = NetSDKLib.NET_EM_ACCESS_CTL_CARD_SERVICE.NET_EM_ACCESS_CTL_CARD_SERVICE_INSERT;

        // 添加的卡个数
        int nMaxNum = 1;

        /**
         * 用户信息数组
         */
        // 先初始化用户信息数组
        NetSDKLib.NET_ACCESS_CARD_INFO cardInfo = new NetSDKLib.NET_ACCESS_CARD_INFO();
        // 初始化返回的失败信息数组
        NetSDKLib.FAIL_CODE failCodes = new NetSDKLib.FAIL_CODE();
        /**
         * 卡信息赋值
         */
        System.arraycopy(cardNo.getBytes(), 0,
                cardInfo.szCardNo, 0, cardNo.getBytes().length);
        System.arraycopy(userInfo.userId.getBytes(), 0,
                cardInfo.szUserID, 0, userInfo.userId.getBytes().length);
        cardInfo.emType = 0;

        // /////////////////////////// 以下固定写法
        // /////////////////////////////////////
        /**
         * 入参
         */
        NetSDKLib.NET_IN_ACCESS_USER_SERVICE_INSERT stIn = new NetSDKLib.NET_IN_ACCESS_USER_SERVICE_INSERT();
        stIn.nInfoNum = nMaxNum;
        stIn.pUserInfo = new Memory(cardInfo.size() * nMaxNum); // 申请内存
        stIn.pUserInfo.clear(cardInfo.size() * nMaxNum);

        // 将用户信息传给指针
        ToolKits.SetStructDataToPointer(cardInfo, stIn.pUserInfo, 0);

        /**
         * 出参
         */
        NetSDKLib.NET_OUT_ACCESS_CARD_SERVICE_INSERT stOut = new NetSDKLib.NET_OUT_ACCESS_CARD_SERVICE_INSERT();
        stOut.nMaxRetNum = nMaxNum;
        stOut.pFailCode = new Memory(failCodes.size() * nMaxNum); // 申请内存
        stOut.pFailCode.clear(failCodes.size() * nMaxNum);

        ToolKits.SetStructDataToPointer(failCodes, stOut.pFailCode, 0);

        stIn.write();
        stOut.write();
        if (netsdk.CLIENT_OperateAccessCardService(DHLoginManager.getLoginHandle(port), emtype,
                stIn.getPointer(), stOut.getPointer(), TIME_OUT)) {
            // 将指针转为具体的信息
            ToolKits.GetPointerDataToStruct(stOut.pFailCode, 0, failCodes);

            /**
             * 具体的打印信息
             */
            for (int i = 0; i < nMaxNum; i++) {
                System.out.println("[" + i + "]添加卡片结果："
                        + failCodes.nFailCode);
            }
            //更新数据库code
            // 二维码值
            final String QRCode = encryptCard(cardNo);
            TicketItemService ticketItemService =  SpringContextUtils.getBean(TicketItemService.class);
            ticketItemService.updateVerifyCode(verificationCode,QRCode);
            TicketVerificationService ticketVerificationService =  SpringContextUtils.getBean(TicketVerificationService.class);
            ticketVerificationService.updateVerifyCode(verificationCode,QRCode);
//            insertQRPassword(userInfos,cardNo,verificationCode,port);

        } else {
            System.err.println("添加卡片失败, " + getErrorCode());
        }

        stIn.read();
        stOut.read();
    }
//    /**
//     * 插入二维码    1202B-D 不支持该接口. 参考发卡, 二维码和卡号等值
//     */
//    public static void insertQRPassword(List<USER_INFO> userInfos, String cardNo, String verificationCode,Integer port ) {
//        NetSDKLib.NET_RECORD_ACCESSQRCODE_INFO qrcodeInsert = new NetSDKLib.NET_RECORD_ACCESSQRCODE_INFO();
//
//        // 有效次数: 该二维码可以使用多少次
//        qrcodeInsert.nLeftTimes = userInfos.size();
//
//
//        System.arraycopy(QRCode.getBytes(), 0, qrcodeInsert.szQRCode, 0, QRCode.getBytes().length);
//        System.arraycopy(userInfos.get(0).userId.getBytes(), 0,
//                qrcodeInsert.szUserID, 0, userInfos.get(0).userId.getBytes().length);
//        /// 全天有效如何设置
//        // 有效开始时间\
//        LocalDate date = LocalDate.now();
//        qrcodeInsert.stuStartTime.dwYear = date.getYear();
//        qrcodeInsert.stuStartTime.dwMonth = date.getMonth().getValue();
//        qrcodeInsert.stuStartTime.dwDay = date.getDayOfMonth();
//        qrcodeInsert.stuStartTime.dwHour = 0;
//        qrcodeInsert.stuStartTime.dwMinute = 0;
//        qrcodeInsert.stuStartTime.dwSecond = 0;
//
//        // 有效结束时间
//        qrcodeInsert.stuStartTime.dwYear = date.getYear();
//        qrcodeInsert.stuStartTime.dwMonth = date.getMonth().getValue();
//        qrcodeInsert.stuStartTime.dwDay = date.getDayOfMonth();
//        qrcodeInsert.stuEndTime.dwHour = 23;
//        qrcodeInsert.stuEndTime.dwMinute = 59;
//        qrcodeInsert.stuEndTime.dwSecond = 59;
//
//        NetSDKLib.NET_CTRL_RECORDSET_INSERT_PARAM insert = new NetSDKLib.NET_CTRL_RECORDSET_INSERT_PARAM();
//        insert.stuCtrlRecordSetInfo.emType = NetSDKLib.EM_NET_RECORD_TYPE.NET_RECORD_ACCESSQRCODE;    // 记录集信息类型
//        insert.stuCtrlRecordSetInfo.pBuf = qrcodeInsert.getPointer();
//
//        insert.write();
//        qrcodeInsert.write();
//        boolean result = netsdk.CLIENT_ControlDevice(DHLoginManager.getLoginHandle(port),
//                NetSDKLib.CtrlType.CTRLTYPE_CTRL_RECORDSET_INSERT, insert.getPointer(), 5000);
//        qrcodeInsert.read();
//        insert.read();
//
//        if(!result){
//            System.err.printf("Insert QR Failed. %x \n", netsdk.CLIENT_GetLastError());
//        }else{
//            System.out.println("QR nRecNo : " + insert.stuCtrlRecordSetResult.nRecNo);
//        }
//
//
//    }


    public static String encryptCard(String cardNo){
        System.err.println("卡号加密" + cardNo);
        Security.setProperty("crypto.policy", "unlimited");
        /*
         * 入参
         */
        NetSDKLib.NET_IN_ENCRYPT_STRING stIn = new NetSDKLib.NET_IN_ENCRYPT_STRING();

        System.arraycopy(cardNo.getBytes(), 0, stIn.szCard, 0, cardNo.getBytes().length);

        // 秘钥, 必须32位，要跟SetQrcode()里的密钥一样

        System.arraycopy(AES256_KEY.getBytes(), 0, stIn.szKey, 0, AES256_KEY.getBytes().length);

        /*
         * 出参
         */
        NetSDKLib.NET_OUT_ENCRYPT_STRING stOut = new NetSDKLib.NET_OUT_ENCRYPT_STRING();
        if (netsdk.CLIENT_EncryptString(stIn,stOut,10000)){
            String result = new String(stOut.szEncryptString).trim();
            System.err.println("加密后的卡号为" + result );
            return result;
        }
        return cardNo;
    }

    /**
     * 删除指定用户ID的用户
     */
    public static void deleteUser(String userids, Integer port) {
        String[] userIDs = userids.split(SymbolConstant.COMMA);

        // 删除的用户个数
        int nMaxNum = userIDs.length;

        // 删除用户
        int emtype = NetSDKLib.NET_EM_ACCESS_CTL_USER_SERVICE.NET_EM_ACCESS_CTL_USER_SERVICE_REMOVE;
        // 初始化返回的失败信息数组
        NetSDKLib.FAIL_CODE[] failCodes = new NetSDKLib.FAIL_CODE[nMaxNum];
        for (int i = 0; i < nMaxNum; i++) {
            failCodes[i] = new NetSDKLib.FAIL_CODE();
        }

        /**
         * 入参
         */
        NetSDKLib.NET_IN_ACCESS_USER_SERVICE_REMOVE stIn = new NetSDKLib.NET_IN_ACCESS_USER_SERVICE_REMOVE();
        // 用户ID个数
        stIn.nUserNum = userIDs.length;

        // 用户ID
        for (int i = 0; i < userIDs.length; i++) {
            System.arraycopy(userIDs[i].getBytes(), 0,
                    stIn.szUserIDs[i].szUserID, 0, userIDs[i].getBytes().length);
        }

        /**
         * 出参
         */
        NetSDKLib.NET_OUT_ACCESS_USER_SERVICE_REMOVE stOut = new NetSDKLib.NET_OUT_ACCESS_USER_SERVICE_REMOVE();
        stOut.nMaxRetNum = nMaxNum;

        stOut.pFailCode = new Memory(failCodes[0].size() * nMaxNum); // 申请内存
        stOut.pFailCode.clear(failCodes[0].size() * nMaxNum);

        ToolKits.SetStructArrToPointerData(failCodes, stOut.pFailCode);

        stIn.write();
        stOut.write();
        if (netsdk.CLIENT_OperateAccessUserService(DHLoginManager.getLoginHandle(port), emtype,
                stIn.getPointer(), stOut.getPointer(), TIME_OUT)) {
            // 将指针转为具体的信息
            ToolKits.GetPointerDataToStructArr(stOut.pFailCode, failCodes);
            /**
             * 打印具体的信息
             */
            for (int i = 0; i < nMaxNum; i++) {
                System.out.println("[" + i + "]删除用户结果："
                        + failCodes[i].nFailCode);
            }
        } else {
            System.err.println("删除用户失败, " + getErrorCode());
        }
        stIn.read();
        stOut.read();
    }

    /**
     * 删除卡信息
     *
     * @param recNo
     * @return
     */
    public boolean deleteCard(int recNo,Integer port) {

        NetSDKLib.NET_CTRL_RECORDSET_PARAM remove = new NetSDKLib.NET_CTRL_RECORDSET_PARAM();
        remove.emType = NET_RECORD_ACCESSCTLCARD;
        remove.pBuf = new IntByReference(1232141).getPointer();

        remove.write();
        boolean result = netsdk.CLIENT_ControlDevice(DHLoginManager.getLoginHandle(port),
                NetSDKLib.CtrlType.CTRLTYPE_CTRL_RECORDSET_REMOVE, remove.getPointer(), 5000);
        remove.read();

        if (!result) {
            System.err.println("操作失败");
        }
        return result;
    }

}
