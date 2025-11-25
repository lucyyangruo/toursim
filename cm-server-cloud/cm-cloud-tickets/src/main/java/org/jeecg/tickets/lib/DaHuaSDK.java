package org.jeecg.tickets.lib;

import com.netsdk.demo.module.LoginModule;
import com.netsdk.lib.NetSDKLib;
import org.jeecg.tickets.ticket.entity.TicketItem;
import org.jeecg.tickets.utils.DHUtils;
import org.jeecg.tickets.view.DHTest;

import java.util.HashMap;

/**
 * 大华SDK包
 */
public class DaHuaSDK {
    public static final NetSDKLib netSdk = NetSDKLib.NETSDK_INSTANCE;


    public static String sendTicket(TicketItem ticketItem, DHTest test) {
        HashMap<String,Object> map = new HashMap<>();
        LoginModule.init(DHUtils.getDefaultDisConnect(),DHUtils.getDefaultHaveReConnect());
        Boolean b = LoginModule.login(test.getIp(), test.getPort(), test.getUser(), test.getPass());
        map.put("flag",b);
        NetSDKLib.LLong lFindHandle = null;
        if (b){
            DHUtils.resetSecret();
//            DHUtils.addCard(ticketItem);
//            DHUtils.addIdCard(ticketItem);
            DHUtils.addIdCardUser(ticketItem);
            LoginModule.logout();
        }
        return "";
    }

    public static void delTicket(){

    }

}
