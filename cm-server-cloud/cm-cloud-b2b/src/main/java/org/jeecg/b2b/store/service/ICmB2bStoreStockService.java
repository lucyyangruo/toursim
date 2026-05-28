package org.jeecg.b2b.store.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.b2b.store.entity.CmB2bStoreStock;

public interface ICmB2bStoreStockService extends IService<CmB2bStoreStock> {

    CmB2bStoreStock getByStoreProduct(String storeId, String productId);

    void addInbound(String storeId, String productId, String catalogId, int qty);
}
