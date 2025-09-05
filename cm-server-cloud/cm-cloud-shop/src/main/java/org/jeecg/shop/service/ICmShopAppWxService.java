package org.jeecg.shop.service;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.shop.entity.CmShopAppWx;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: cm_shop_app_wx
 * @Author: jeecg-boot
 * @Date:   2024-09-03
 * @Version: V1.0
 */
public interface ICmShopAppWxService extends IService<CmShopAppWx> {

    Boolean saveShopAppWx(JSONObject jsonData);

    JSONObject getShopAppWx();
}
