package org.jeecg.shop.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmShopOrder;
import org.jeecg.shop.entity.CmShopOrderSettled;
import org.jeecg.shop.entity.CmShopProduct;
import org.jeecg.shop.mapper.CmShopOrderMapper;
import org.jeecg.shop.mapper.CmShopOrderSettledMapper;
import org.jeecg.shop.service.ICmShopOrderService;
import org.jeecg.shop.service.ICmShopOrderSettledService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Service
public class CmShopOrderSettledServiceImpl extends ServiceImpl<CmShopOrderSettledMapper,CmShopOrderSettled> implements ICmShopOrderSettledService {

    @Autowired
    private CmShopOrderMapper orderMapper;

    @Override
    public IPage<CmShopOrderSettled> queryPageList(Integer pageNo, Integer pageSize, CmShopOrderSettled cmShopOrderSettled) {

        Page<CmShopOrderSettled> page = new Page<>(pageNo, pageSize);
        QueryWrapper<CmShopOrderSettled> wrapper = new QueryWrapper<>();
        QueryGenerator.installAuthMplus(wrapper, CmShopOrderSettled.class);

        if (oConvertUtils.isNotEmpty(cmShopOrderSettled.getSettledTime())) {
            String[] arr = cmShopOrderSettled.getSettledTime().split(",");
            wrapper.between("create_time", arr[0], arr[1]);
        }

        wrapper.eq("del_flag", CommonConstant.DEL_FLAG_0);
        wrapper.orderByDesc("create_time");

        IPage<CmShopOrderSettled> settledIPage = page(page, wrapper);
        List<CmShopOrderSettled> settledList = settledIPage.getRecords();
        if (!CollectionUtils.isEmpty(settledList)){
            for (CmShopOrderSettled settled : settledList) {
                CmShopOrder order = orderMapper.selectById(settled.getOrderId());
                if (oConvertUtils.isNotEmpty(order)) {
                    settled.setOrderNo(order.getOrderNo());
                }
            }
        }
        return settledIPage;
    }
}
