package org.jeecg.shop.service.impl;

import org.jeecg.shop.entity.CmLiveServeItem;
import org.jeecg.shop.mapper.CmLiveServeItemMapper;
import org.jeecg.shop.service.ICmLiveServeItemService;
import org.jeecg.shop.vo.CmServeItem;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: cm_live_serve_item
 * @Author: jeecg-boot
 * @Date:   2024-09-05
 * @Version: V1.0
 */
@Service
public class CmLiveServeItemServiceImpl extends ServiceImpl<CmLiveServeItemMapper, CmLiveServeItem> implements ICmLiveServeItemService {

    @Override
    public List<CmServeItem> queryLiveServeList(String storeId,String supplierId) {
        return baseMapper.queryLiveServeList(storeId,supplierId);
    }

    @Override
    public List<CmServeItem> queryLiveTwoServeList(String storeId, String supplierId) {
        return baseMapper.queryLiveTwoServeList(storeId,supplierId);
    }
}
