package org.jeecg.shop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.shop.entity.CmLiveOrdersServe;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.vo.CancelServeOrderVo;
import org.jeecg.shop.vo.ServeFinishedVo;
import org.jeecg.shop.vo.ServeStartVo;

/**
 * @Description: 服务单信息
 * @Author: jeecg-boot
 * @Date:   2024-09-14
 * @Version: V1.0
 */
public interface ICmLiveOrdersServeService extends IService<CmLiveOrdersServe> {

    void allocation(String serceId, String userId, String serveUserId);

    void cancelByProvider(CancelServeOrderVo cancelServeOrderVo, String userId);

    void serveStart(ServeStartVo serveStartVo, String userId);

    void serveFinished(ServeFinishedVo serveFinishedVo, String userId);

    IPage<CmLiveOrdersServe> pageList(Page<CmLiveOrdersServe> page, CmLiveOrdersServe cmLiveOrdersServe, String userId);
}
