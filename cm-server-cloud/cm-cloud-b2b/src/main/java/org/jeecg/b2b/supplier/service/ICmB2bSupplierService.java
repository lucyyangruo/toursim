package org.jeecg.b2b.supplier.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.b2b.supplier.entity.CmB2bSupplier;
import org.jeecg.b2b.supplier.vo.SupplierApplyVO;
import org.jeecg.b2b.supplier.vo.SupplierReviewVO;

import java.util.Map;

public interface ICmB2bSupplierService extends IService<CmB2bSupplier> {

    Map<String, Object> apply(SupplierApplyVO vo);

    Map<String, Object> review(SupplierReviewVO vo);

    void changeStatus(String id, Integer status, String remark);
}
