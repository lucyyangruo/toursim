package org.jeecg.tickets.utils;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.netsdk.common.Base64;
import com.netsdk.common.Res;
import com.netsdk.demo.module.AttendanceModule;
import com.netsdk.demo.module.GateModule;
import com.netsdk.demo.module.LoginModule;
import com.netsdk.lib.NetSDKLib;
import com.netsdk.lib.ToolKits;
import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import org.jeecg.tickets.ticket.entity.TicketItem;

import javax.swing.*;

import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;

import static com.netsdk.lib.NetSDKLib.EM_NET_RECORD_TYPE.NET_RECORD_ACCESSCTLCARD;
import static com.netsdk.lib.NetSDKLib.NET_DEVSTATE_DEV_RECORDSET_EX;
import static com.netsdk.lib.NetSDKLib.NET_EM_ACCESS_CTL_USER_SERVICE.NET_EM_ACCESS_CTL_USER_SERVICE_INSERT;

public class DHUtils {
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
        boolean re = LoginModule.netsdk.CLIENT_QueryDevState(LoginModule.m_hLoginHandle, NET_DEVSTATE_DEV_RECORDSET_EX, pointer, inp.size(), new IntByReference(0), 5000);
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
            LoginModule.netsdk.CLIENT_FindRecordClose(lFindHandle);
            lFindHandle = null;
        }

        //开始查询记录
        NetSDKLib.NET_IN_FIND_RECORD_PARAM inParam = new NetSDKLib.NET_IN_FIND_RECORD_PARAM();
        NetSDKLib.NET_OUT_FIND_RECORD_PARAM outParam = new NetSDKLib.NET_OUT_FIND_RECORD_PARAM();
        //门禁卡
        inParam.emType = NET_RECORD_ACCESSCTLCARD;

        boolean bRet = LoginModule.netsdk.CLIENT_FindRecord(LoginModule.m_hLoginHandle, inParam, outParam, 10000);
        if (!bRet) {
            JOptionPane.showMessageDialog(null, ToolKits.getErrorCodeShow(), Res.string().getErrorMessage(),
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        lFindHandle = outParam.lFindeHandle;
        //Query查询所有数据
        queryData();
        //结束查询
        boolean success = LoginModule.netsdk.CLIENT_FindRecordClose(lFindHandle);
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
            boolean result = LoginModule.netsdk.CLIENT_FindNextRecord(inParam, outParam, 10000);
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
                System.out.println(card.nRecNo+","+new String(card.szUserID).trim()+","+new String(card.szCardNo).trim()+","+fingerPrint.trim());
            }
            //当前查询数与最大查询数不同,则查询结束
            if (outParam.nRetRecordNum != outParam.nMaxRecordNum || (outParam.nRetRecordNum == 0 && outParam.nMaxRecordNum == 0)) {
                break;
            }
        }

    }

    /**
     * 添加卡信息
     */
    public static Boolean addCard(TicketItem ticketItem) {
        return GateModule.insertCard(ticketItem.getVerificationCode(),ticketItem.getUserId(),"门票"+ticketItem.getUserId(),"",
                NetSDKLib.NET_ACCESSCTLCARD_STATE.NET_ACCESSCTLCARD_STATE_NORMAL, NetSDKLib.NET_ACCESSCTLCARD_TYPE.NET_ACCESSCTLCARD_TYPE_GENERAL,
                1,0,0,new SimpleDateFormat("yyyy-MM-dd").format(ticketItem.getVerificationDate()) + " 00:00:00",
                new SimpleDateFormat("yyyy-MM-dd").format(ticketItem.getVerificationDate()) + " 23:59:59");
    }

    public static boolean addIdCard(TicketItem ticketItem) {
        return GateModule.insertCard(ticketItem.getIdentityCode(), IdWorker.getIdStr(),"门票"+ticketItem.getUserId(),"",
                NetSDKLib.NET_ACCESSCTLCARD_STATE.NET_ACCESSCTLCARD_STATE_NORMAL, NetSDKLib.NET_ACCESSCTLCARD_TYPE.NET_ACCESSCTLCARD_TYPE_GENERAL,
                1,0,0,new SimpleDateFormat("yyyy-MM-dd").format(ticketItem.getVerificationDate()) + " 00:00:00",
                new SimpleDateFormat("yyyy-MM-dd").format(ticketItem.getVerificationDate()) + " 23:59:59");
    }

    public static void resetSecret() {

    }
    public static boolean addIdCardUser(TicketItem ticketItem) {
        NetSDKLib.NET_ACCESS_USER_INFO userInfo = new NetSDKLib.NET_ACCESS_USER_INFO();
        String id = IdWorker.getIdStr();
        try {
        userInfo.szUserID = id.getBytes("GBK");

            userInfo.szName = ("门票"+id).getBytes("GBK");

        userInfo.szCitizenIDNo = ticketItem.getIdentityCode().getBytes("GBK");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
        NetSDKLib.NET_IN_ACCESS_USER_SERVICE_INSERT insert = new NetSDKLib.NET_IN_ACCESS_USER_SERVICE_INSERT();
        NetSDKLib.NET_ACCESS_USER_INFO[] infos = new NetSDKLib.NET_ACCESS_USER_INFO[1];
        infos[0] = userInfo;
        insert.pUserInfo =userInfo.getPointer();
        insert.dwSize = userInfo.size();
        userInfo.write();
        insert.write();
        NetSDKLib.NET_OUT_ACCESS_USER_SERVICE_INSERT out = new NetSDKLib.NET_OUT_ACCESS_USER_SERVICE_INSERT();
        return LoginModule.netsdk.CLIENT_OperateAccessUserService(LoginModule.m_hLoginHandle,NET_EM_ACCESS_CTL_USER_SERVICE_INSERT,insert.getPointer(),out.getPointer(),5000);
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
        remove.pBuf = new IntByReference(recNo).getPointer();

        remove.write();
        boolean result = LoginModule.netsdk.CLIENT_ControlDevice(LoginModule.m_hLoginHandle,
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

    /////////////////面板///////////////////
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




}
