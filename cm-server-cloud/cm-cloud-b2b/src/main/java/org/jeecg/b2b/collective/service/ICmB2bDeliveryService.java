package org.jeecg.b2b.collective.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.b2b.collective.entity.CmB2bDelivery;
import org.jeecg.b2b.collective.vo.ShipVO;

import java.util.List;

public interface ICmB2bDeliveryService extends IService<CmB2bDelivery> {

    void ship(ShipVO vo);

    List<CmB2bDelivery> listByCollective(String collectiveOrderId);

    List<CmB2bDelivery> listByStore(String storeId);

    CmB2bDelivery detail(String id);

    void markException(String id, String remark);
}
