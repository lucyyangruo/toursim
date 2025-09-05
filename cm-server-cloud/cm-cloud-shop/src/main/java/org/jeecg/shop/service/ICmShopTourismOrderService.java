package org.jeecg.shop.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.entity.CmShopTourismOrder;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.vo.OrderPayVo;
import org.jeecg.shop.vo.SupplierBuyVo;
import org.jeecg.shop.vo.TourismParam;

import java.util.List;
import java.util.Map;


public interface ICmShopTourismOrderService extends IService<CmShopTourismOrder> {

    List<String> saveShopTourismOrder(JSONObject jsonObject);

    IPage<CmShopTourismOrder> queryPageList(Page<CmShopTourismOrder> page, QueryWrapper<CmShopTourismOrder> queryWrapper);

    Map<String, Object> shopTourismOrderPay(OrderPayVo orderPayVo, LoginUser sysUser);

    JSONObject settlement(List<SupplierBuyVo> supplierData, TourismParam orderBuyParam);
}
