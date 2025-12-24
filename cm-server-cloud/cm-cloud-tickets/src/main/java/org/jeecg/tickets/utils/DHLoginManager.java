package org.jeecg.tickets.utils;

import com.netsdk.demo.module.LoginModule;
import com.netsdk.lib.NetSDKLib;
import com.netsdk.lib.ToolKits;
import com.netsdk.lib.structure.BYTE_32;
import com.netsdk.lib.structure.NET_DEV_EVENT_USERMANAGER_FOR_TWSDK_INFO;
import com.netsdk.lib.structure.NET_TIME_EX;
import com.netsdk.lib.structure.NET_USERMANAGER_IMAGE_INFO;
import com.sun.jna.Pointer;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static com.netsdk.demo.module.LoginModule.m_hLoginHandle;
import static com.netsdk.demo.module.LoginModule.netsdk;
import static com.netsdk.lib.NetSDKLib.NET_EM_ACCESS_CTL_MANAGER.NET_EM_ACCESS_CTL_SET_QRCODEDECODE_INFO;
import static com.netsdk.lib.Utils.getOsPrefix;
import static com.netsdk.lib.enumeration.ENUMERROR.getErrorCode;
@Component
public class DHLoginManager {
    public static final String AES256_KEY = "0223454789ABCDEA0123456789ABDDEF";
    private final static Map<String, NetSDKLib.LLong> pool = new HashMap<>();
    static {
        LoginModule.init(new DisConnect(),new HaveReConnect());
        login(52121);
        resetSecret(52121);
        realLoadPicture(52121);
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        login(52122);
        resetSecret(52122);
        realLoadPicture(52122);
    }

    private static void login(Integer port){
        Boolean b = LoginModule.login("cm.dnsall.cn",port,"admin","admin123");
        pool.put(port.toString(), m_hLoginHandle);
    }
    /// //////////////面板///////////////////
    // 设备断线回调: 通过 CLIENT_Init 设置该回调函数，当设备出现断线时，SDK会调用该函数
    private static class DisConnect implements NetSDKLib.fDisConnect {
        public void invoke(NetSDKLib.LLong m_hLoginHandle, String pchDVRIP, int nDVRPort, Pointer dwUser) {
            System.out.printf("Device[%s] Port[%d] DisConnect!\n", pchDVRIP, nDVRPort);
            login(nDVRPort);
            realLoadPicture(nDVRPort);
        }
    }

    // 网络连接恢复，设备重连成功回调
    // 通过 CLIENT_SetAutoReconnect 设置该回调函数，当已断线的设备重连成功时，SDK会调用该函数
    private static class HaveReConnect implements NetSDKLib.fHaveReConnect {
        public void invoke(NetSDKLib.LLong m_hLoginHandle, String pchDVRIP, int nDVRPort, Pointer dwUser) {
            System.out.printf("ReConnect Device[%s] Port[%d]\n", pchDVRIP, nDVRPort);
        }
    }


    /**
     * 订阅
     */
    public static void realLoadPicture(Integer port) {
        int bNeedPicture = 1; // 是否需要图片
        int ChannelId = -1; // -1代表全通道
        NetSDKLib.LLong m_hAttachHandle = netsdk.CLIENT_RealLoadPictureEx(pool.get(port.toString()),
                ChannelId, NetSDKLib.EVENT_IVS_ALL, bNeedPicture,
                fAnalyzerDataCB.getInstance(port), null, null);
        if (m_hAttachHandle.longValue() != 0) {
            LogUtil.log("智能订阅成功.",port);
        } else {
            LogUtil.log("智能订阅失败." + getErrorCode(),port);
            return;
        }
    }

    /**
     * 智能报警事件回调
     */
    public static class fAnalyzerDataCB implements NetSDKLib.fAnalyzerDataCallBack {
        static int count = 0;
        int port = 0;
        // 编码格式
        public static String encode;
        private static Map<String,fAnalyzerDataCB> map = new HashMap<>();
        static {
            String osPrefix = getOsPrefix();
            if (osPrefix.toLowerCase().startsWith("win32-amd64")) {
                encode = "GBK";
            } else if (osPrefix.toLowerCase().startsWith("linux-amd64")) {
                encode = "UTF-8";
            }
            map.put("52121",new fAnalyzerDataCB(52121));
            map.put("52122",new fAnalyzerDataCB(52122));
        }

        private fAnalyzerDataCB() {
        }
        private fAnalyzerDataCB(Integer port) {
            this.port = port;
        }

        private static class fAnalyzerDataCBHolder {
            private static final fAnalyzerDataCB instance = new fAnalyzerDataCB();
        }

        public static fAnalyzerDataCB getInstance(Integer port) {
            return map.get(port.toString());
        }

        @Override
        public int invoke(NetSDKLib.LLong lAnalyzerHandle, int dwAlarmType,
                          Pointer pAlarmInfo, Pointer pBuffer, int dwBufSize,
                          Pointer dwUser, int nSequence, Pointer reserved) {
            LogUtil.log("-----------开始事件处理-----------",this.port);
            LogUtil.log("dwAlarmType:" + dwAlarmType,this.port);

            File path = new File("/data/server/AccessPicture/");
            if (!path.exists()) {
                path.mkdir();
            }

            switch (dwAlarmType) {
                case NetSDKLib.EVENT_IVS_ACCESS_CTL: // /< 门禁事件
                {
                    NetSDKLib.DEV_EVENT_ACCESS_CTL_INFO msg = new NetSDKLib.DEV_EVENT_ACCESS_CTL_INFO();
                    ToolKits.GetPointerData(pAlarmInfo, msg);

                    LogUtil.log("事件名称 :" + new String(msg.szName).trim(),this.port);
                    if (msg.emEventType == 1) {
                        LogUtil.log("门禁事件类型 : 进门！",this.port);
                    } else if (msg.emEventType == 2) {
                        LogUtil.log("门禁事件类型 : 出门！",this.port);
                    }

                    if (msg.bStatus == 1) {
                        LogUtil.log("刷卡结果 : 成功！",this.port);
                    } else if (msg.bStatus == 0) {
                        LogUtil.log("刷卡结果 : 失败！",this.port);
                    }

                    LogUtil.log("卡类型：" + msg.emCardType,this.port);
                    LogUtil.log("开门方式：" + msg.emOpenMethod,this.port);
                    LogUtil.log("卡号 :" + new String(msg.szCardNo).trim(),this.port);
                    LogUtil.log("开门用户 :" + new String(msg.szUserID).trim(),this.port);
                    LogUtil.log("开门失败原因错误码：" + msg.nErrorCode,this.port);
                    LogUtil.log("考勤状态：" + msg.emAttendanceState,this.port);
                    LogUtil.log("卡命名 :" + new String(msg.szCardName).trim(),this.port);
                    LogUtil.log("相似度：" + msg.uSimilarity,this.port);
                    LogUtil.log("证件号："
                            + new String(msg.szCitizenIDNo).trim(),this.port);

                    LogUtil.log("当前事件是否为采集卡片：" + msg.emCardState,this.port);

                    LogUtil.log("szSN："
                            + new String(msg.szSN).trim(),this.port);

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
                                LogUtil.log("人脸图保存路径：" + facePicPath,this.port);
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
                    LogUtil.log("count:" + count,this.port);
                    Date date1 = cal.getTime();
                    LogUtil.log("start:" + new SimpleDateFormat("yyyy/MM/dd-HH:mm:ss:SSS").format(date1),this.port);
                    break;
                    //LogUtil.log("人的运动速度 :" + msg.stuObject.Speed);
                }
                case NetSDKLib.EVENT_IVS_USERMANAGER_FOR_TWSDK: { // 用户信息上报事件(对应 NET_DEV_EVENT_USERMANAGER_FOR_TWSDK_INFO)
                    LogUtil.log("用户信息上报事件",this.port);
                    NET_DEV_EVENT_USERMANAGER_FOR_TWSDK_INFO msg = new NET_DEV_EVENT_USERMANAGER_FOR_TWSDK_INFO();

                    ToolKits.GetPointerData(pAlarmInfo, msg);

                    NET_TIME_EX stuUTC = msg.stuUTC;

                    LogUtil.log("事件发生的时间:" + stuUTC.toStringTime(),this.port);

                    byte[] szUserID = msg.szUserID;

                    byte[] szUserName = msg.szUserName;

                    try {
                        LogUtil.log("用户ID:" + new String(szUserID, encode),this.port);

                        LogUtil.log("用户名:" + new String(szUserName, encode),this.port);

                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }

                    int nType = msg.nType;
                    /**
                     * 消息类型 0: 未知 1: 人员新增消息 2: 人员修改消息 3:人员删除消息（删除时仅UserID有效）
                     */
                    LogUtil.log("消息类型:" + nType,this.port);

                    int nCardListNum = msg.nCardListNum;
                    LogUtil.log("卡片数量:" + nCardListNum,this.port);
                    BYTE_32[] szCardList = msg.szCardList;

                    for (int i = 0; i < nCardListNum; i++) {
                        try {
                            LogUtil.log("卡片[:" + i + "]" + new String(szCardList[i].SN_32, encode),this.port);
                        } catch (UnsupportedEncodingException e) {
                            e.printStackTrace();
                        }
                    }

                    int nUserCount = msg.nUserCount;

                    LogUtil.log("用户总数量:" + nUserCount,this.port);

                    int nFingerCount = msg.nFingerCount;

                    LogUtil.log("信息总数量:" + nFingerCount,this.port);

                    int nFaceCount = msg.nFaceCount;

                    LogUtil.log("目标总数量:" + nFaceCount,this.port);

                    int nCardCount = msg.nCardCount;

                    LogUtil.log("卡片总数量:" + nCardCount,this.port);
                    /**
                     * 用户信息图片信息
                     */
                    NET_USERMANAGER_IMAGE_INFO[] stuImageInfo = msg.stuImageInfo;

                    int nImageInfoCount = msg.nImageInfoCount;
                    LogUtil.log("用户信息图片信息个数:" + nImageInfoCount,this.port);

                    for (int i = 0; i < nImageInfoCount; i++) {

                        String picture = path + "/" + System.currentTimeMillis() + "ImageInfo.jpg";
                        LogUtil.log("[" + i + "]nOffset:" + stuImageInfo[i].nOffset + "nLength:" + stuImageInfo[i].nLength,this.port);
                        try {
                            ToolKits.savePicture(pBuffer, stuImageInfo[i].nOffset, stuImageInfo[i].nLength, picture);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }

                    break;
                }

                default:
                    LogUtil.log("other--",this.port);
                    break;
            }
            LogUtil.log("-----------结束事件处理-----------",this.port);
            return 0;
        }
    }


    private static void resetSecret(Integer port) {
        int emtype = NET_EM_ACCESS_CTL_SET_QRCODEDECODE_INFO;
        NetSDKLib.NET_IN_SET_QRCODE_DECODE_INFO inParam = new NetSDKLib.NET_IN_SET_QRCODE_DECODE_INFO();
        inParam.emCipher = NetSDKLib.NET_ENUM_QRCODE_CIPHER.NET_ENUM_QRCODE_CIPHER_AES256;
        System.arraycopy(AES256_KEY.getBytes(), 0,
                inParam.szKey, 0, AES256_KEY.getBytes().length);
        NetSDKLib.NET_OUT_SET_QRCODE_DECODE_INFO outParam = new NetSDKLib.NET_OUT_SET_QRCODE_DECODE_INFO();
        inParam.write();
        outParam.write();
        boolean flag =  netsdk.CLIENT_OperateAccessControlManager(pool.get(port.toString()),emtype,inParam.getPointer(),outParam.getPointer(),1000);
        if (flag){
            System.err.println("重置二维码加密方式完成");
        }
    }

    public static NetSDKLib.LLong getLoginHandle(Integer port) {
        return pool.get(port.toString());
    }

}
