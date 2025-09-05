package org.jeecg.shop.service;

import org.jeecg.shop.entity.CmLiveServeItem;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.vo.CmServeItem;

import java.util.List;


/**
 * @Description: cm_live_serve_item
 * @Author: jeecg-boot
 * @Date:   2024-09-05
 * @Version: V1.0
 */
public interface ICmLiveServeItemService extends IService<CmLiveServeItem> {

    List<CmServeItem> queryLiveServeList(String storeId,String supplierId);
    List<CmServeItem> queryLiveTwoServeList(String storeId,String supplierId);
}
