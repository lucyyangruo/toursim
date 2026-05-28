package org.jeecg.b2b.store.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.b2b.store.entity.CmB2bStoreOrder;
import org.jeecg.b2b.store.vo.ConfirmReceiveVO;
import org.jeecg.b2b.store.vo.StoreOrderCreateVO;
import org.jeecg.b2b.store.vo.StoreOrderDetailVO;

public interface ICmB2bStoreOrderService extends IService<CmB2bStoreOrder> {

    StoreOrderDetailVO create(StoreOrderCreateVO vo);

    void cancel(String id, String cancelReason);

    void confirmReceive(ConfirmReceiveVO vo);

    StoreOrderDetailVO detail(String id);

    IPage<CmB2bStoreOrder> listByStore(String storeId, Integer orderStatus, Page<CmB2bStoreOrder> page);
}
