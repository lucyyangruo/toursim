package org.jeecg.tickets.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.config.shiro.IgnoreAuth;
import org.jeecg.tickets.museum.entity.MuseumMachine;
import org.jeecg.tickets.scenic.entity.ScenicSpot;
import org.jeecg.tickets.scenic.service.ScenicSpotService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RequestMapping("/iclock")
@RestController
public class MuseumMachineApi {
    private final ScenicSpotService scenicSpotService;

    public MuseumMachineApi(ScenicSpotService scenicSpotService) {
        this.scenicSpotService = scenicSpotService;
    }

    @IgnoreAuth
    @RequestMapping(value = "/cdata",produces = "application/push")
    public Map<String,Object> cdata(String SN){
        System.out.println("MACHINE:"+SN);
        MuseumMachine machine = getMachine(SN);
        return new HashMap<String,Object>();
    }

    private MuseumMachine getMachine(String sn) {
       return  new MuseumMachine();
    }
    @IgnoreAuth
    @RequestMapping(value = "/registry",produces = "application/push")
    public Map<String,Object> registry(String SN, @RequestBody String data){
        System.out.println("MACHINE:"+SN);
        System.out.println(data);
        return null;
    }
    /***
     * 获取景区列表 别删除 影响IgnoreAuth
     * @param scenicName 景区名称 模糊查询
     * @return
     */
    @RequestMapping("/list")
    public Result scenicList(String scenicName,String currentCoordinate ,@RequestParam(defaultValue = "1") Integer current, @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ScenicSpot> page = scenicSpotService.apiPage(scenicName, currentCoordinate,current, pageSize);
        return Result.ok(page);
    }
}
