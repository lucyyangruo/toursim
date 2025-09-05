package org.jeecg.shop.service;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.shop.entity.CmShopApp;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: cm_shop_app
 * @Author: jeecg-boot
 * @Date:   2024-09-03
 * @Version: V1.0
 */
public interface ICmShopAppService extends IService<CmShopApp> {


    boolean saveApp(CmShopApp cmShopApp);

    CmShopApp getShopApp(String key);

    List<String>  getPayType(String paySource);
}
