package org.jeecg.b2b.collective.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.b2b.collective.entity.CmB2bCollectiveOrder;
import org.jeecg.b2b.collective.vo.CollectiveDetailVO;
import org.jeecg.b2b.collective.vo.PendingOrderGroupVO;
import org.jeecg.b2b.collective.vo.SupplierConfirmVO;
import org.jeecg.b2b.collective.vo.TriggerVO;

import java.util.List;

public interface ICmB2bCollectiveOrderService extends IService<CmB2bCollectiveOrder> {

    List<PendingOrderGroupVO> getPendingOrders(String catalogId, String supplierId);

    List<CmB2bCollectiveOrder> trigger(TriggerVO vo);

    boolean hasActiveCollective(String supplierId, String catalogId);

    void checkAndAutoTrigger(String catalogId);

    void supplierConfirm(SupplierConfirmVO vo);

    CollectiveDetailVO detail(String id, boolean isAdmin);
}
