package org.jeecg.shop.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.common.api.vo.Result;
import org.jeecg.shop.entity.CmShopUserAddress;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 用户收货地址信息
 * @Author: jeecg-boot
 * @Date:   2024-09-18
 * @Version: V1.0
 */
public interface ICmShopUserAddressService extends IService<CmShopUserAddress> {

    List<CmShopUserAddress> queryUserAddressList();

    Result<String> addOrEditUserAddress(JSONObject jsonObject);

    CmShopUserAddress queryUserAddressById(String id);
}
