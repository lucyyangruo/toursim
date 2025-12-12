package org.jeecg.tickets.utils;


import com.netsdk.common.Base64;
import com.netsdk.common.Res;

import com.netsdk.lib.NetSDKLib;
import com.netsdk.lib.ToolKits;
import com.netsdk.lib.structure.*;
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

import javax.imageio.ImageIO;
import javax.swing.*;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.Security;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static com.netsdk.demo.module.AttendanceModule.TIME_OUT;
import static com.netsdk.demo.module.LoginModule.m_hLoginHandle;
import static com.netsdk.demo.module.LoginModule.netsdk;
import static com.netsdk.demo.module.TrafficEventModule.m_hAttachHandle;
import static com.netsdk.lib.NetSDKLib.EM_NET_RECORD_TYPE.NET_RECORD_ACCESSCTLCARD;
import static com.netsdk.lib.NetSDKLib.NET_DEVSTATE_DEV_RECORDSET_EX;
import static com.netsdk.lib.NetSDKLib.NET_EM_ACCESS_CTL_MANAGER.NET_EM_ACCESS_CTL_SET_QRCODEDECODE_INFO;
import static com.netsdk.lib.Utils.getOsPrefix;
import static com.netsdk.lib.enumeration.ENUMERROR.getErrorCode;

@Slf4j
public class DHUtils {
    public static final String AES256_KEY = "KrGBR+s/fRDutOvmbDEoqp2cifBEnmdt";
    private static NetSDKLib.LLong lFindHandle;


    /**
     * 获取信息数据信息
     *
     * @param card
     * @return
     */
    public static String getFingerPrint(NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARD card) {
        NetSDKLib.NET_CTRL_RECORDSET_PARAM inp = new NetSDKLib.NET_CTRL_RECORDSET_PARAM();
        inp.emType = NET_RECORD_ACCESSCTLCARD;
        inp.pBuf = new Memory(card.size());
        ToolKits.SetStructDataToPointer(card, inp.pBuf, 0);
        inp.nBufLen = card.size();
        Pointer pointer = new Memory(inp.size());
        ToolKits.SetStructDataToPointer(inp, pointer, 0);
        boolean re = netsdk.CLIENT_QueryDevState(m_hLoginHandle, NET_DEVSTATE_DEV_RECORDSET_EX, pointer, inp.size(), new IntByReference(0), 5000);
        if (re) {
            //提取信息数据
            ToolKits.GetPointerDataToStruct(pointer, 0, inp);
            //获取门禁卡信息
            ToolKits.GetPointerData(inp.pBuf, card);
            byte[] fpData = new byte[card.stuFingerPrintInfoEx.nRealPacketLen];
            card.stuFingerPrintInfoEx.pPacketData.read(0, fpData, 0, fpData.length);
            //转成base64编码
            return Base64.getEncoder().encodeToString(fpData);

        } else {
            /*JOptionPane.showMessageDialog(null, ToolKits.getErrorCodeShow(), Res.string().getErrorMessage(),
                    JOptionPane.ERROR_MESSAGE);*/
            System.out.println("Get Finger print data error.there is no data");
        }
        return "";
    }

    /**
     * 查询卡数据
     */
    public static void search() {
        if (lFindHandle != null && lFindHandle.longValue() != 0) {
            netsdk.CLIENT_FindRecordClose(lFindHandle);
            lFindHandle = null;
        }

        //开始查询记录
        NetSDKLib.NET_IN_FIND_RECORD_PARAM inParam = new NetSDKLib.NET_IN_FIND_RECORD_PARAM();
        NetSDKLib.NET_OUT_FIND_RECORD_PARAM outParam = new NetSDKLib.NET_OUT_FIND_RECORD_PARAM();
        //门禁卡
        inParam.emType = NET_RECORD_ACCESSCTLCARD;

        boolean bRet = netsdk.CLIENT_FindRecord(m_hLoginHandle, inParam, outParam, 10000);
        if (!bRet) {
            JOptionPane.showMessageDialog(null, ToolKits.getErrorCodeShow(), Res.string().getErrorMessage(),
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        lFindHandle = outParam.lFindeHandle;
        //Query查询所有数据
        queryData();
        //结束查询
        boolean success = netsdk.CLIENT_FindRecordClose(lFindHandle);
    }

    /**
     * 循环遍历获取卡数据
     */
    public static void queryData() {

        while (true) {
            int max = 20;
            //query the next batch of data 查询下一组数据
            NetSDKLib.NET_IN_FIND_NEXT_RECORD_PARAM inParam = new NetSDKLib.NET_IN_FIND_NEXT_RECORD_PARAM();
            NetSDKLib.NET_OUT_FIND_NEXT_RECORD_PARAM outParam = new NetSDKLib.NET_OUT_FIND_NEXT_RECORD_PARAM();

            NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARD[] cards = new NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARD[max];
            for (int i = 0; i < max; i++) {
                cards[i] = new NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARD();
            }

            outParam.pRecordList = new Memory(cards[0].size() * max);
            outParam.nMaxRecordNum = max;
            inParam.lFindeHandle = lFindHandle;
            inParam.nFileCount = max;
            ToolKits.SetStructArrToPointerData(cards, outParam.pRecordList);
            boolean result = netsdk.CLIENT_FindNextRecord(inParam, outParam, 10000);
            //获取数据
            ToolKits.GetPointerDataToStructArr(outParam.pRecordList, cards);
            NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARD card;
            for (int i = 0; i < outParam.nRetRecordNum; i++) {
                //获取到卡数据
                card = cards[i];
                //有信息信息,则获取信息数据
                String fingerPrint = "";
                card.bEnableExtended = 1;
                card.stuFingerPrintInfoEx.nPacketLen = 2048;
                card.stuFingerPrintInfoEx.pPacketData = new Memory(2048);
                //获取信息信息
                fingerPrint = getFingerPrint(card);

                //更新table数据显示
                System.out.println(card.nRecNo + "," + new String(card.szUserID).trim() + "," + new String(card.szCardNo).trim() + "," + fingerPrint.trim());
            }
            //当前查询数与最大查询数不同,则查询结束
            if (outParam.nRetRecordNum != outParam.nMaxRecordNum || (outParam.nRetRecordNum == 0 && outParam.nMaxRecordNum == 0)) {
                break;
            }
        }

    }


    public static void resetSecret() {
        int emtype = NET_EM_ACCESS_CTL_SET_QRCODEDECODE_INFO;
        NetSDKLib.NET_IN_SET_QRCODE_DECODE_INFO inParam = new NetSDKLib.NET_IN_SET_QRCODE_DECODE_INFO();
        inParam.emCipher = NetSDKLib.NET_ENUM_QRCODE_CIPHER.NET_ENUM_QRCODE_CIPHER_AES256;
        System.arraycopy(AES256_KEY.getBytes(), 0,
                inParam.szKey, 0, AES256_KEY.getBytes().length);
        NetSDKLib.NET_OUT_SET_QRCODE_DECODE_INFO outParam = new NetSDKLib.NET_OUT_SET_QRCODE_DECODE_INFO();
        inParam.write();
        outParam.write();
        boolean flag =  netsdk.CLIENT_OperateAccessControlManager(m_hLoginHandle,emtype,inParam.getPointer(),outParam.getPointer(),1000);
        if (flag){
            System.err.println("重置二维码加密方式完成");
        }
    }

    /**
     * 批量添加/修改用户
     */
    public static void addUser(List<USER_INFO> userInfos) {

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

//            // 表示第一个门全天有效
//            users[i].nTimeSectionNo[0] = 255;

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
        if (netsdk.CLIENT_OperateAccessUserService(m_hLoginHandle, emtype,
                stIn.getPointer(), stOut.getPointer(), TIME_OUT)) {
            // 将指针转为具体的信息
            ToolKits.GetPointerDataToStructArr(stOut.pFailCode, failCodes);
            realLoadPicture();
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
    public static void addCard(List<USER_INFO> userInfos, String verificationCode) {
        System.err.println("添加卡片" + verificationCode);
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
        System.arraycopy(verificationCode.getBytes(), 0,
                cardInfo.szCardNo, 0, verificationCode.getBytes().length);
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
        if (netsdk.CLIENT_OperateAccessCardService(m_hLoginHandle, emtype,
                stIn.getPointer(), stOut.getPointer(), TIME_OUT)) {
            // 将指针转为具体的信息
            ToolKits.GetPointerDataToStruct(stOut.pFailCode, 0, failCodes);
            realLoadPicture();
            /**
             * 具体的打印信息
             */
            for (int i = 0; i < nMaxNum; i++) {
                System.out.println("[" + i + "]添加卡片结果："
                        + failCodes.nFailCode);
            }
            insertQRPassword(userInfos,verificationCode);

        } else {
            System.err.println("添加卡片失败, " + getErrorCode());
        }

        stIn.read();
        stOut.read();
    }
    /**
     * 插入二维码    1202B-D 不支持该接口. 参考发卡, 二维码和卡号等值
     */
    public static void insertQRPassword(List<USER_INFO> userInfos, String verificationCode) {
        NetSDKLib.NET_RECORD_ACCESSQRCODE_INFO qrcodeInsert = new NetSDKLib.NET_RECORD_ACCESSQRCODE_INFO();

        // 有效次数: 该二维码可以使用多少次
        qrcodeInsert.nLeftTimes = userInfos.size();

        // 二维码值
        final String QRCode = encryptCard(verificationCode);
        System.arraycopy(QRCode.getBytes(), 0, qrcodeInsert.szQRCode, 0, QRCode.getBytes().length);
        System.arraycopy(userInfos.get(0).userId.getBytes(), 0,
                qrcodeInsert.szUserID, 0, userInfos.get(0).userId.getBytes().length);
        /// 全天有效如何设置
        // 有效开始时间\
        LocalDate date = LocalDate.now();
        qrcodeInsert.stuStartTime.dwYear = date.getYear();
        qrcodeInsert.stuStartTime.dwMonth = date.getMonth().getValue();
        qrcodeInsert.stuStartTime.dwDay = date.getDayOfMonth();
        qrcodeInsert.stuStartTime.dwHour = 0;
        qrcodeInsert.stuStartTime.dwMinute = 0;
        qrcodeInsert.stuStartTime.dwSecond = 0;

        // 有效结束时间
        qrcodeInsert.stuStartTime.dwYear = date.getYear();
        qrcodeInsert.stuStartTime.dwMonth = date.getMonth().getValue();
        qrcodeInsert.stuStartTime.dwDay = date.getDayOfMonth();
        qrcodeInsert.stuEndTime.dwHour = 23;
        qrcodeInsert.stuEndTime.dwMinute = 59;
        qrcodeInsert.stuEndTime.dwSecond = 59;

        NetSDKLib.NET_CTRL_RECORDSET_INSERT_PARAM insert = new NetSDKLib.NET_CTRL_RECORDSET_INSERT_PARAM();
        insert.stuCtrlRecordSetInfo.emType = NetSDKLib.EM_NET_RECORD_TYPE.NET_RECORD_ACCESSQRCODE;    // 记录集信息类型
        insert.stuCtrlRecordSetInfo.pBuf = qrcodeInsert.getPointer();

        insert.write();
        qrcodeInsert.write();
        boolean result = netsdk.CLIENT_ControlDevice(m_hLoginHandle,
                NetSDKLib.CtrlType.CTRLTYPE_CTRL_RECORDSET_INSERT, insert.getPointer(), 5000);
        qrcodeInsert.read();
        insert.read();

        if(!result){
            System.err.printf("Insert QR Failed. %x \n", netsdk.CLIENT_GetLastError());
            return;
        }

        System.out.println("QR nRecNo : " + insert.stuCtrlRecordSetResult.nRecNo);

        //更新数据库code
       TicketItemService ticketItemService =  SpringContextUtils.getBean(TicketItemService.class);
       ticketItemService.updateVerifyCode(verificationCode,QRCode);
       TicketVerificationService ticketVerificationService =  SpringContextUtils.getBean(TicketVerificationService.class);
        ticketVerificationService.updateVerifyCode(verificationCode,QRCode);
    }


    public static String encryptCard(String cardNo){
        System.err.println("卡号加密" + cardNo);
        Security.setProperty("crypto.policy", "unlimited");
        NetSDKLib.NET_IN_ENCRYPT_STRING netInEncryptString = new NetSDKLib.NET_IN_ENCRYPT_STRING();

        System.arraycopy(cardNo.getBytes(), 0,
                netInEncryptString.szCard, 0, cardNo.getBytes().length);
        NetSDKLib.NET_OUT_ENCRYPT_STRING outEncryptString = new NetSDKLib.NET_OUT_ENCRYPT_STRING();
        if (netsdk.CLIENT_EncryptString(netInEncryptString,outEncryptString,1000)){
            String result = new String(outEncryptString.szEncryptString).trim();
            System.err.println("加密后的卡号为" + result );
            return result;
        }
        return cardNo;
    }

    /**
     * 删除指定用户ID的用户
     */
    public static void deleteUser(String userids) {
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
        if (netsdk.CLIENT_OperateAccessUserService(m_hLoginHandle, emtype,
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
    public boolean deleteCard(int recNo) {

        NetSDKLib.NET_CTRL_RECORDSET_PARAM remove = new NetSDKLib.NET_CTRL_RECORDSET_PARAM();
        remove.emType = NET_RECORD_ACCESSCTLCARD;
        remove.pBuf = new IntByReference(1232141).getPointer();

        remove.write();
        boolean result = netsdk.CLIENT_ControlDevice(m_hLoginHandle,
                NetSDKLib.CtrlType.CTRLTYPE_CTRL_RECORDSET_REMOVE, remove.getPointer(), 5000);
        remove.read();

        if (!result) {
            System.err.println("操作失败");
        }
        return result;
    }


    public static NetSDKLib.fDisConnect getDefaultDisConnect() {
        return new DisConnect();
    }

    public static NetSDKLib.fHaveReConnect getDefaultHaveReConnect() {
        return new HaveReConnect();
    }

    /// //////////////面板///////////////////
    // 设备断线回调: 通过 CLIENT_Init 设置该回调函数，当设备出现断线时，SDK会调用该函数
    private static class DisConnect implements NetSDKLib.fDisConnect {
        public void invoke(NetSDKLib.LLong m_hLoginHandle, String pchDVRIP, int nDVRPort, Pointer dwUser) {
            System.out.printf("Device[%s] Port[%d] DisConnect!\n", pchDVRIP, nDVRPort);
            // 断线提示
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    System.err.println("断线");
                }
            });
        }
    }

    // 网络连接恢复，设备重连成功回调
    // 通过 CLIENT_SetAutoReconnect 设置该回调函数，当已断线的设备重连成功时，SDK会调用该函数
    private static class HaveReConnect implements NetSDKLib.fHaveReConnect {
        public void invoke(NetSDKLib.LLong m_hLoginHandle, String pchDVRIP, int nDVRPort, Pointer dwUser) {
            System.out.printf("ReConnect Device[%s] Port[%d]\n", pchDVRIP, nDVRPort);

            // 重连提示
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    System.err.println("重连");
                }
            });
        }
    }

    /**
     * 订阅
     */
    public static void realLoadPicture() {
        int bNeedPicture = 1; // 是否需要图片
        int ChannelId = -1; // -1代表全通道
        m_hAttachHandle = netsdk.CLIENT_RealLoadPictureEx(m_hLoginHandle,
                ChannelId, NetSDKLib.EVENT_IVS_ALL, bNeedPicture,
                fAnalyzerDataCB.getInstance(), null, null);
        if (m_hAttachHandle.longValue() != 0) {
            System.out.println("智能订阅成功.");
        } else {
            System.err.println("智能订阅失败." + getErrorCode());
            return;
        }
    }

    /**
     * 智能报警事件回调
     */
    public static class fAnalyzerDataCB implements NetSDKLib.fAnalyzerDataCallBack {
        static int count = 0;
        // 编码格式
        public static String encode;

        static {
            String osPrefix = getOsPrefix();
            if (osPrefix.toLowerCase().startsWith("win32-amd64")) {
                encode = "GBK";
            } else if (osPrefix.toLowerCase().startsWith("linux-amd64")) {
                encode = "UTF-8";
            }
        }

        private fAnalyzerDataCB() {
        }

        private static class fAnalyzerDataCBHolder {
            private static final fAnalyzerDataCB instance = new fAnalyzerDataCB();
        }

        public static fAnalyzerDataCB getInstance() {
            return fAnalyzerDataCBHolder.instance;
        }

        @Override
        public int invoke(NetSDKLib.LLong lAnalyzerHandle, int dwAlarmType,
                          Pointer pAlarmInfo, Pointer pBuffer, int dwBufSize,
                          Pointer dwUser, int nSequence, Pointer reserved) {
            System.out.println("dwAlarmType:" + dwAlarmType);

            File path = new File("./AccessPicture/");
            if (!path.exists()) {
                path.mkdir();
            }

            switch (dwAlarmType) {
                case NetSDKLib.EVENT_IVS_ACCESS_CTL: // /< 门禁事件
                {
                    NetSDKLib.DEV_EVENT_ACCESS_CTL_INFO msg = new NetSDKLib.DEV_EVENT_ACCESS_CTL_INFO();
                    ToolKits.GetPointerData(pAlarmInfo, msg);

                    System.out.println("事件名称 :" + new String(msg.szName).trim());
                    if (msg.emEventType == 1) {
                        System.out.println("门禁事件类型 : 进门！");
                    } else if (msg.emEventType == 2) {
                        System.out.println("门禁事件类型 : 出门！");
                    }

                    if (msg.bStatus == 1) {
                        System.out.println("刷卡结果 : 成功！");
                    } else if (msg.bStatus == 0) {
                        System.out.println("刷卡结果 : 失败！");
                    }

                    System.out.println("卡类型：" + msg.emCardType);
                    System.out.println("开门方式：" + msg.emOpenMethod);
                    System.out.println("卡号 :" + new String(msg.szCardNo).trim());
                    System.out.println("开门用户 :" + new String(msg.szUserID).trim());
                    System.out.println("开门失败原因错误码：" + msg.nErrorCode);
                    System.out.println("考勤状态：" + msg.emAttendanceState);
                    System.out.println("卡命名 :" + new String(msg.szCardName).trim());
                    System.out.println("相似度：" + msg.uSimilarity);
                    System.out.println("证件号："
                            + new String(msg.szCitizenIDNo).trim());

                    System.out.println("当前事件是否为采集卡片：" + msg.emCardState);

                    System.out.println("szSN："
                            + new String(msg.szSN).trim());

                    String facePicPath = "";
                    for (int i = 0; i < msg.nImageInfoCount; i++) {
                        facePicPath = path + "\\" + System.currentTimeMillis()
                                + "人脸图.jpg"; // 保存图片地址

                        byte[] faceBuf = pBuffer.getByteArray(
                                msg.stuImageInfo[i].nOffSet,
                                msg.stuImageInfo[i].nLength);

                        ByteArrayInputStream byteArrInputFace = new ByteArrayInputStream(
                                faceBuf);

                        try {
                            BufferedImage bufferedImage = ImageIO
                                    .read(byteArrInputFace);
                            if (bufferedImage != null) {
                                ImageIO.write(bufferedImage, "jpg", new File(
                                        facePicPath));
                                System.out.println("人脸图保存路径：" + facePicPath);
                            }
                        } catch (IOException e2) {
                            e2.printStackTrace();
                        }
                    }

                    break;
                }
                case NetSDKLib.EVENT_IVS_CITIZEN_PICTURE_COMPARE: {
                    NetSDKLib.DEV_EVENT_ACCESS_CTL_INFO msg = new NetSDKLib.DEV_EVENT_ACCESS_CTL_INFO();
                    ToolKits.GetPointerData(pAlarmInfo, msg);
                }
                case NetSDKLib.EVENT_IVS_FACEDETECT: {        // 目标检测事件
                    NetSDKLib.DEV_EVENT_FACEDETECT_INFO msg = new NetSDKLib.DEV_EVENT_FACEDETECT_INFO();
                    ToolKits.GetPointerData(pAlarmInfo, msg);
                    Calendar cal = Calendar.getInstance();
                    count++;
                    System.out.println("count:" + count);
                    Date date1 = cal.getTime();
                    System.out.println("start:" + new SimpleDateFormat("yyyy/MM/dd-HH:mm:ss:SSS").format(date1));
                    break;
                    //System.out.println("人的运动速度 :" + msg.stuObject.Speed);
                }
                case NetSDKLib.EVENT_IVS_USERMANAGER_FOR_TWSDK: { // 用户信息上报事件(对应 NET_DEV_EVENT_USERMANAGER_FOR_TWSDK_INFO)
                    System.out.println("用户信息上报事件");
                    NET_DEV_EVENT_USERMANAGER_FOR_TWSDK_INFO msg = new NET_DEV_EVENT_USERMANAGER_FOR_TWSDK_INFO();

                    ToolKits.GetPointerData(pAlarmInfo, msg);

                    NET_TIME_EX stuUTC = msg.stuUTC;

                    System.out.println("事件发生的时间:" + stuUTC.toStringTime());

                    byte[] szUserID = msg.szUserID;

                    byte[] szUserName = msg.szUserName;

                    try {
                        System.out.println("用户ID:" + new String(szUserID, encode));

                        System.out.println("用户名:" + new String(szUserName, encode));

                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }

                    int nType = msg.nType;
                    /**
                     * 消息类型 0: 未知 1: 人员新增消息 2: 人员修改消息 3:人员删除消息（删除时仅UserID有效）
                     */
                    System.out.println("消息类型:" + nType);

                    int nCardListNum = msg.nCardListNum;
                    System.out.println("卡片数量:" + nCardListNum);
                    BYTE_32[] szCardList = msg.szCardList;

                    for (int i = 0; i < nCardListNum; i++) {
                        try {
                            System.out.println("卡片[:" + i + "]" + new String(szCardList[i].SN_32, encode));
                        } catch (UnsupportedEncodingException e) {
                            e.printStackTrace();
                        }
                    }

                    int nUserCount = msg.nUserCount;

                    System.out.println("用户总数量:" + nUserCount);

                    int nFingerCount = msg.nFingerCount;

                    System.out.println("信息总数量:" + nFingerCount);

                    int nFaceCount = msg.nFaceCount;

                    System.out.println("目标总数量:" + nFaceCount);

                    int nCardCount = msg.nCardCount;

                    System.out.println("卡片总数量:" + nCardCount);
                    /**
                     * 用户信息图片信息
                     */
                    NET_USERMANAGER_IMAGE_INFO[] stuImageInfo = msg.stuImageInfo;

                    int nImageInfoCount = msg.nImageInfoCount;
                    System.out.println("用户信息图片信息个数:" + nImageInfoCount);

                    for (int i = 0; i < nImageInfoCount; i++) {

                        String picture = path + "/" + System.currentTimeMillis() + "ImageInfo.jpg";
                        System.out.println("[" + i + "]nOffset:" + stuImageInfo[i].nOffset + "nLength:" + stuImageInfo[i].nLength);
                        try {
                            ToolKits.savePicture(pBuffer, stuImageInfo[i].nOffset, stuImageInfo[i].nLength, picture);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }

                    break;
                }

                default:
                    System.out.println("other--");
                    break;
            }
            return 0;
        }
    }

}
