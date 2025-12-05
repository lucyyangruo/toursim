package org.jeecg.tickets.lib;

import com.netsdk.demo.module.LoginModule;
import com.netsdk.lib.NetSDKLib;
import com.netsdk.lib.ToolKits;
import com.netsdk.lib.structure.NET_ACCESS_USER_INFO_EX2;
import com.sun.jna.Memory;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.entity.USER_INFO;
import org.jeecg.tickets.utils.DHUtils;
import org.jeecg.tickets.view.DHProperties;


import java.io.File;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

import static com.netsdk.demo.module.LoginModule.m_hLoginHandle;
import static com.netsdk.demo.module.LoginModule.netsdk;
import static com.netsdk.lib.enumeration.ENUMERROR.getErrorCode;


/**
 * 大华SDK包
 */
@Slf4j
public class DaHuaSDK {
    public static final NetSDKLib netSdk = NetSDKLib.NETSDK_INSTANCE;

    private static NetSDKLib.LLong lFindeHandle = new NetSDKLib.LLong(0);

    private static List<String> lastUserIds = new ArrayList<>();

    /**
     * 添加用户
     * @param ticketItem
     * @param properties
     * @return
     */
    public static String sendTicket(TicketItem ticketItem, DHProperties properties) {
        HashMap<String,Object> map = new HashMap<>();
        LoginModule.init(DHUtils.getDefaultDisConnect(),DHUtils.getDefaultHaveReConnect());
        Boolean b = LoginModule.login(properties.getIp(), properties.getPort(), properties.getUser(), properties.getPass());
        log.info("大华登录: {}",b);
        map.put("flag",b);
        NetSDKLib.LLong lFindHandle = null;
        if (b){
            DHUtils.resetSecret();
            List<USER_INFO> userInfos = new ArrayList<>();
            String[] identityCodeList = ticketItem.getUserId().split(SymbolConstant.COMMA);
            log.info("大华开始添加用户,identityCodeList: {}",identityCodeList);
            if (identityCodeList.length > 0){
                for (String identityCode : identityCodeList) {
                    USER_INFO userInfo = new USER_INFO();
                    userInfo.setUser(identityCode,"T_"+ticketItem.getUserId(),identityCode);
                    userInfos.add(userInfo);
                }
            }
            DHUtils.addUser(userInfos);
            try {
                DHUtils.addCard(userInfos,ticketItem.getTicketCode());
            }catch (Exception e){

            }

            LoginModule.logout();
            log.info("大华结束添加用户");
        }
        return "";
    }

    /**
     * 不按时间或卡号查询刷卡记录
     * 由于1202B-D性能问题, 不能按卡号或者时间条件过滤查询数据
     */
    public static void queryAllRecord() {
        final NetSDKLib.FIND_RECORD_ACCESSCTLCARDREC_CONDITION_EX  queryCondition = new NetSDKLib.FIND_RECORD_ACCESSCTLCARDREC_CONDITION_EX();
        queryAccessRecord(queryCondition);
    }

    /**
     * 查询门禁刷卡记录
     */
    public static void queryAccessRecord(NetSDKLib.FIND_RECORD_ACCESSCTLCARDREC_CONDITION_EX queryCondition) {

        /// 1202B-D 不支持该功能
        // System.out.println("Total Record Count: " + getTotalRecordCount(findRecordOut.lFindeHandle));

        final int nRecordCount = 10;  // 每次查询的最大个数, 1202B-D 最多支持10条
        ///门禁刷卡记录记录集信息
        NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARDREC[] records = new NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARDREC[nRecordCount];
        for(int i = 0; i < nRecordCount; i++) {
            records[i] = new NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARDREC();
        }

        queryRecord(queryCondition, records);
    }

    /**
     * 查询记录
     */
    public static void queryRecord(NetSDKLib.SdkStructure queryCondition, NetSDKLib.SdkStructure[] records) {

        if(!findRecord(queryCondition)) {
            return;
        }

        /// 1202B-D 不支持该功能
        // System.out.println("Total Record Count: " + getTotalRecordCount(lFindeHandle));

        findNextRecord(records);

        findRecordClose();
    }

    private static boolean findRecord(NetSDKLib.SdkStructure queryCondition) {
        int emType = getRecordType(queryCondition);
        if (emType == NetSDKLib.EM_NET_RECORD_TYPE.NET_RECORD_UNKNOWN) {
            System.err.println("the input query condition SdkStructure [" + queryCondition.getClass() + "] invalid!");
            return false;
        }

        ///CLIENT_FindRecord入参
        NetSDKLib.NET_IN_FIND_RECORD_PARAM findRecordIn = new NetSDKLib.NET_IN_FIND_RECORD_PARAM();
        findRecordIn.emType = emType;
        findRecordIn.pQueryCondition = queryCondition.getPointer();

        ///CLIENT_FindRecord出参
        NetSDKLib.NET_OUT_FIND_RECORD_PARAM findRecordOut = new NetSDKLib.NET_OUT_FIND_RECORD_PARAM();

        queryCondition.write();
        findRecordIn.write();
        findRecordOut.write();
        if (!netsdk.CLIENT_FindRecord(m_hLoginHandle, findRecordIn, findRecordOut, 5000)) {
            System.err.println("Find Record Failed." + getErrorCode());
            return false;
        }

        findRecordOut.read();

        lFindeHandle = findRecordOut.lFindeHandle;

        return true;
    }

    private static int getRecordType(NetSDKLib.SdkStructure object) {
        int type = NetSDKLib.EM_NET_RECORD_TYPE.NET_RECORD_UNKNOWN;

        if (object instanceof NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARD
                || object instanceof NetSDKLib.FIND_RECORD_ACCESSCTLCARD_CONDITION) {

            type = NetSDKLib.EM_NET_RECORD_TYPE.NET_RECORD_ACCESSCTLCARD;

        }else if (object instanceof NetSDKLib.NET_RECORD_ACCESSQRCODE_INFO) {

            type = NetSDKLib.EM_NET_RECORD_TYPE.NET_RECORD_ACCESSQRCODE;

        }else if (object instanceof NetSDKLib.NET_RECORDSET_ACCESS_CTL_PWD) {

            type = NetSDKLib.EM_NET_RECORD_TYPE.NET_RECORD_ACCESSCTLPWD;

        }else if (object instanceof NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARDREC
                || object instanceof NetSDKLib.FIND_RECORD_ACCESSCTLCARDREC_CONDITION_EX) {

            type = NetSDKLib.EM_NET_RECORD_TYPE.NET_RECORD_ACCESSCTLCARDREC_EX;

        }

        return type;
    }

    private static boolean findNextRecord(NetSDKLib.SdkStructure[] records) {

        boolean bRet = true;

        int nRecordCount = records.length;

        ///CLIENT_FindNextRecord入参
        NetSDKLib.NET_IN_FIND_NEXT_RECORD_PARAM findNextRecordIn = new NetSDKLib.NET_IN_FIND_NEXT_RECORD_PARAM();
        findNextRecordIn.lFindeHandle = lFindeHandle;
        findNextRecordIn.nFileCount = nRecordCount;  //想查询的记录条数

        ///CLIENT_FindNextRecord出参
        NetSDKLib.NET_OUT_FIND_NEXT_RECORD_PARAM findNextRecordOut = new NetSDKLib.NET_OUT_FIND_NEXT_RECORD_PARAM();
        findNextRecordOut.nMaxRecordNum = nRecordCount;
        findNextRecordOut.pRecordList = new Memory(records[0].size() * nRecordCount);
        findNextRecordOut.pRecordList.clear(records[0].size() * nRecordCount);

        // 将  native 数据初始化
        ToolKits.SetStructArrToPointerData(records, findNextRecordOut.pRecordList);

        int nLoop = 0;  //循环的次数
        int recordIndex = 1;
        while(true) {  //循环查询

            if(!netsdk.CLIENT_FindNextRecord(findNextRecordIn, findNextRecordOut, 5000) )  {
                System.err.println("FindNextRecord Failed" + getErrorCode());
                bRet = false;
                break;
            }

            /// 将 native 数据转为 java 数据
            ToolKits.GetPointerDataToStructArr(findNextRecordOut.pRecordList, records);
            for(int i = 0; i < findNextRecordOut.nRetRecordNum; i++) {
                recordIndex = i + nLoop * nRecordCount;
                System.out.println("----------------[" + recordIndex + "]----------------" );
                output(records[i]);
            }

            if (findNextRecordOut.nRetRecordNum < nRecordCount)	{
                break;
            }
            nLoop++;
        }

//    		long peer = Pointer.nativeValue(findNextRecordOut.pRecordList);
//    		Pointer.nativeValue(findNextRecordOut.pRecordList, 0);
//    		Native.free(peer);

        return bRet;
    }

    private static void output(NetSDKLib.SdkStructure record) { // 具体输出在上层定义

        if (record instanceof NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARDREC) {

            printRecord((NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARDREC)record);

        }else if(record instanceof NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARD) {

            printRecord((NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARD)record);

        }
    }

    private static void printRecord(NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARD record) {
        System.out.println("记录集编号:" + record.nRecNo);
        System.out.println("卡号:" + new String(record.szCitizenIDNo).trim());
        System.out.println("用户ID:" + new String(record.szUserID).trim());
        System.out.println("开始时间:" + record.stuValidStartTime.toStringTime());
        System.out.println("结束时间:" + record.stuValidEndTime.toStringTime());
        try {
            System.out.println("卡命名:" + new String(record.szCardName, "GBK").trim());
            System.out.println("角色:" + new String(record.szRole, "GBK").trim());
            System.out.println("项目编号:" + new String(record.szProjectNo).trim());
            System.out.println("项目名称:" + new String(record.szProjectName, "GBK").trim());
            System.out.println("施工单位全称:" + new String(record.szBuilderName, "GBK").trim());
            System.out.println("工种名称:" + new String(record.szWorkerTypeName, "GBK").trim());
        }catch(UnsupportedEncodingException e) {
            System.err.println("...UnsupportedEncodingException...");
        }
    }

    private static void printRecord(NetSDKLib.NET_RECORDSET_ACCESS_CTL_CARDREC record) {
        try {
            System.out.println("刷卡时间:" + record.stuTime.toStringTime()
                    + "\n" + "卡号:" + new String(record.szCitizenIDNo).trim()
                    + "\n" + "用戶id:" + new String(record.szUserID).trim()
                    + "\n" + "卡类型:" + record.emCardType
                    + "\n" + "门号:" + record.nDoor
                    + "\n" + "密码:" + new String(record.szPwd).trim()
                    + "\n" + "开门方式:" + record.emMethod
                    + "\n" + "开门结果：" + (record.bStatus == 1 ? "成功" : "失败")
                    + "\n" + "角色:" + new String(record.szRole, "GBK").trim()
                    + "\n" + "项目编号:" + new String(record.szProjectNo).trim()
                    + "\n" + "项目名称:" + new String(record.szProjectName, "GBK").trim()
                    + "\n" + "施工单位全称:" + new String(record.szBuilderName, "GBK").trim()
                    + "\n" + "工种名称:" + new String(record.szWorkerTypeName, "GBK").trim()
            );
            if (record.bStatus == 1) {
                String userId = new String(record.szUserID).trim();
                if (userId != null && !userId.isEmpty()) {
                    if (!lastUserIds.contains(userId)) {
                        lastUserIds.add(userId);
                    }
                }
            }

        }catch(UnsupportedEncodingException e) {
            System.err.println("...UnsupportedEncodingException...");
        }
    }

    private static void findRecordClose() {
        if  (!netsdk.CLIENT_FindRecordClose(lFindeHandle)) {
            System.err.println("Find Record Failed." + getErrorCode());
        }
    }

    /**
     * 按时间查询刷卡记录
     * 由于1202B-D性能问题, 不能按卡号或者时间条件过滤查询数据
     */
    public static void queryRecordByTime() {
        final NetSDKLib.FIND_RECORD_ACCESSCTLCARDREC_CONDITION_EX  queryCondition = new NetSDKLib.FIND_RECORD_ACCESSCTLCARDREC_CONDITION_EX();
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        queryCondition.bTimeEnable = 1;
        queryCondition.stStartTime.setTime(year, month, day, 00, 00, 00);
        queryCondition.stEndTime.setTime(year, month, day, 23, 59, 59);

        queryAccessRecord(queryCondition);
    }

    /**
     * 打开 sdk log
     */
    private static void enableLog() {
        // 判断log是否打开
        boolean bLogOpen = false;
        NetSDKLib.LOG_SET_PRINT_INFO setLog = new NetSDKLib.LOG_SET_PRINT_INFO();
        File path = new File("sdklog/");
        if (!path.exists())
            path.mkdir();

        // 这里的log保存地址依据实际情况自己调整
        String logPath = path.getAbsoluteFile().getParent() + "\\sdklog\\" + "sdklog" + ".log";
        setLog.nPrintStrategy = 4;
        setLog.bSetFilePath = 1;
        System.arraycopy(logPath.getBytes(), 0, setLog.szLogFilePath, 0, logPath.getBytes().length);
        System.out.println(logPath);
        setLog.bSetPrintStrategy = 4;
        bLogOpen = netsdk.CLIENT_LogOpen(setLog);
        if (!bLogOpen)
            System.err.println("Failed to open NetSDK log");
    }

    /**
     * 删除用户
     * @param ticketItem
     * @param test
     * @return
     */
    public static void removeDhUser(TicketItem ticketItem, DHProperties test) {
        HashMap<String,Object> map = new HashMap<>();
        LoginModule.init(DHUtils.getDefaultDisConnect(),DHUtils.getDefaultHaveReConnect());
        Boolean b = LoginModule.login(test.getIp(), test.getPort(), test.getUser(), test.getPass());
        map.put("flag",b);
        if (b){
            DHUtils.resetSecret();
            DHUtils.deleteUser(ticketItem.getUserId());
            LoginModule.logout();
        }
    }

    public static List<String> queryVerifyUserIds() {
        return lastUserIds;
    }
    public static void clearLastUserIds() {
        lastUserIds.clear();
    }
}
