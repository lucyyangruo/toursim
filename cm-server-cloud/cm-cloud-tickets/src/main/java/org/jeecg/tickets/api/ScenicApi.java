package org.jeecg.tickets.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.tickets.scenic.entity.ScenicSpot;
import org.jeecg.tickets.scenic.entity.ScenicTicket;
import org.jeecg.tickets.scenic.service.ScenicSpotService;
import org.jeecg.tickets.scenic.service.ScenicTicketService;
import org.jeecg.tickets.scenic.view.ScenicTicketView;
import org.jeecg.tickets.scenic.view.ScenicView;
import org.jeecg.tickets.ticket.entity.CombinedTicket;
import org.jeecg.tickets.ticket.service.CombinedTicketService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequestMapping("tickets/api/scenic")
@RestController
public class ScenicApi extends TicketsApi {
    private final ScenicSpotService scenicSpotService;
    private final ScenicTicketService scenicTicketService;
    private final CombinedTicketService combinedTicketService;

    public ScenicApi(ScenicSpotService scenicSpotService, ScenicTicketService scenicTicketService, CombinedTicketService combinedTicketService) {
        this.scenicSpotService = scenicSpotService;
        this.scenicTicketService = scenicTicketService;
        this.combinedTicketService = combinedTicketService;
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

    /***
     * 获取景区详情
     * @param scenicId
     * @return
     */
    @RequestMapping("/detail")
    public Result scenicDetail(String scenicId) {
        ScenicView view = new ScenicView();
        ScenicSpot scenicSpot = scenicSpotService.detail(scenicId);
        view.setIntro(scenicSpotService.getIntro(scenicId));
        view.setScenicSpot(scenicSpot);
        return Result.ok(view);
    }

    /***
     * 通过景区ID获取景区票列表
     * @param scenicId
     * @return
     */
    @RequestMapping("/tickets")
    public Result scenicTickets(String scenicId) {
        List<ScenicTicketView> scenicTicketList = scenicTicketService.list(scenicId);
        Map<String,Object> map = new HashMap<>();
        for (ScenicTicketView scenicTicketView : scenicTicketList) {
            if (!map.containsKey(scenicTicketView.getTicketCategory())) {
                map.put(scenicTicketView.getTicketCategory(),new ArrayList<ScenicTicketView>());
            }
            ((List)map.get(scenicTicketView.getTicketCategory())).add(scenicTicketView);
        }
        List<CombinedTicket> combinedTickets = combinedTicketService.getCombinedTickets(scenicId);
        map.put("union",combinedTickets);
        return Result.ok(map);
    }

    /***
     * 通过景区ID获取景区新闻
     * @param scenicId
     * @return
     */
    @RequestMapping("/news")
    public Result scenicNews(String scenicId) {
        Result result = new Result();
        return result;
    }

    /***
     * 通过景区ID获取景区图库
     * @param scenicId
     * @return
     */
    @RequestMapping("/pics")
    public Result scenicPics(String scenicId) {
        Result result = new Result();
        return result;
    }

    /***
     * 通过景区ID获取景区评价
     * @param scenicId
     * @return
     */
    @RequestMapping("/comments")
    public Result scenicComments(String scenicId) {
        Result result = new Result();
        return result;
    }

    /***
     * 通过景区ID获取景区路线
     * @param scenicId
     * @return
     */
    @RequestMapping("/guides")
    public Result scenicGuides(String scenicId) {
        Result result = new Result();
        return result;
    }
    /***
     * 获取管理景区
     * @return
     */
    @RequestMapping("/manage/scenic")
    public Result Managescenic() {
        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<String> scenicIds = scenicSpotService.checkUserManager(loginUser.getId());
        return Result.ok(scenicIds);
    }
}
