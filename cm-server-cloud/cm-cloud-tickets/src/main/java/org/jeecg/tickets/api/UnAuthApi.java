package org.jeecg.tickets.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.tickets.scenic.entity.ScenicSpot;
import org.jeecg.tickets.scenic.service.ScenicSpotService;
import org.jeecg.tickets.scenic.service.ScenicTicketService;
import org.jeecg.tickets.scenic.view.ScenicTicketView;
import org.jeecg.tickets.scenic.view.ScenicView;
import org.jeecg.tickets.ticket.service.TicketVerificationService;
import org.jeecg.tickets.veiw.PayResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequestMapping("/tickets/un_auth/api")
@RestController
public class UnAuthApi extends TicketsApi {
    private final ScenicSpotService scenicSpotService;
    private final ScenicTicketService scenicTicketService;
    private final TicketVerificationService ticketVerificationService;

    public UnAuthApi(ScenicSpotService scenicSpotService, ScenicTicketService scenicTicketService, TicketVerificationService ticketVerificationService) {
        this.scenicSpotService = scenicSpotService;
        this.scenicTicketService = scenicTicketService;
        this.ticketVerificationService = ticketVerificationService;
    }

    @RequestMapping("/CheckCode")
    @IgnoreAuth
    public Map<String,Object> CheckCode(@RequestParam("CodeVal") String CodeVal,String CodeType,String BrushTime){
        boolean success = ticketVerificationService.checkHDTicket(CodeVal);
        Map<String, Object> map = new HashMap<>();
        if (success) {
            map.put("Status", 1);
            return map;
        }
        map.put("Status", 0);
        map.put("StatusDesc","校验失败");
        return map;
    }
    @RequestMapping("/QueryCmd")
    @IgnoreAuth
    public Map<String,Object> QueryCmd(){
        Map<String, Object> map = new HashMap<>();
        map.put("CmdID", 124567890);
        map.put("CmdCode", 0);
        return map;
    }
    @RequestMapping("/payStatus")
    @IgnoreAuth
    public Map<String,Object> payStatus(@RequestBody PayResult payResult){

        return new HashMap<>();
    }

    /***
     * 获取景区列表
     * @param scenicName 景区名称 模糊查询
     * @return
     */
    @RequestMapping("/list")
    public Result scenicList(String scenicName,String currentCoordinate ,@RequestParam(defaultValue = "1") Integer current, @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ScenicSpot> page = scenicSpotService.apiPage(scenicName, currentCoordinate,current, pageSize);
        return Result.ok(page);
    }
}
