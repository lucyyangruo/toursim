package org.jeecg.tickets.lib;

import com.netsdk.demo.module.LoginModule;
import com.netsdk.lib.NetSDKLib;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.ticket.entity.USER_INFO;
import org.jeecg.tickets.utils.DHUtils;
import org.jeecg.tickets.view.DHTest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 大华SDK包
 */
public class DaHuaSDK {
    public static final NetSDKLib netSdk = NetSDKLib.NETSDK_INSTANCE;


    /**
     * 添加用户
     * @param ticketItem
     * @param test
     * @return
     */
    public static String sendTicket(TicketItem ticketItem, DHTest test) {
        HashMap<String,Object> map = new HashMap<>();
        LoginModule.init(DHUtils.getDefaultDisConnect(),DHUtils.getDefaultHaveReConnect());
        Boolean b = LoginModule.login(test.getIp(), test.getPort(), test.getUser(), test.getPass());
        map.put("flag",b);
        NetSDKLib.LLong lFindHandle = null;
        if (b){
            DHUtils.resetSecret();
            List<USER_INFO> userInfos = new ArrayList<>();
            USER_INFO userInfo = new USER_INFO();
            userInfo.setUser(ticketItem.getUserId(),ticketItem.getTicketName(),ticketItem.getIdentityCode());
            userInfos.add(userInfo);
            DHUtils.addUser(userInfos);
            LoginModule.logout();
        }
        return "";
    }

    /**
     * 删除用户
     * @param ticketItem
     * @param test
     * @return
     */
    public static void removeDhUser(TicketItem ticketItem, DHTest test) {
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

}
