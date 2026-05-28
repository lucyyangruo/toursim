package org.jeecg.b2b.store.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.b2b.store.entity.CmB2bStoreStock;
import org.jeecg.b2b.store.mapper.CmB2bStoreStockMapper;
import org.jeecg.b2b.store.service.ICmB2bStoreStockService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Slf4j
@Service
public class CmB2bStoreStockServiceImpl extends ServiceImpl<CmB2bStoreStockMapper, CmB2bStoreStock>
        implements ICmB2bStoreStockService {

    /** 按门店+商品维度查询门店库存记录，不存在时返回 null。 */
    @Override
    public CmB2bStoreStock getByStoreProduct(String storeId, String productId) {
        return baseMapper.selectByStoreProduct(storeId, productId);
    }

    /** 门店收货入库：库存记录不存在时自动创建，已存在则累加 availableQty，更新最后入库时间。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addInbound(String storeId, String productId, String catalogId, int qty) {
        CmB2bStoreStock stock = getByStoreProduct(storeId, productId);
        if (stock == null) {
            stock = new CmB2bStoreStock();
            stock.setStoreId(storeId);
            stock.setProductId(productId);
            stock.setCatalogId(catalogId);
            stock.setAvailableQty(qty);
            stock.setAlertQty(0);
            stock.setLastInTime(new Date());
            stock.setCreateTime(new Date());
            save(stock);
        } else {
            stock.setAvailableQty(stock.getAvailableQty() + qty);
            stock.setLastInTime(new Date());
            stock.setUpdateTime(new Date());
            updateById(stock);
        }
        log.info("门店库存入库：storeId={}, productId={}, qty={}", storeId, productId, qty);
    }
}
