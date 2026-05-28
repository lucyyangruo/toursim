package org.jeecg.b2b.store.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.b2b.store.entity.CmB2bStore;
import org.jeecg.b2b.store.vo.StoreApplyVO;
import org.jeecg.b2b.store.vo.StoreReviewVO;

import java.util.Map;

public interface ICmB2bStoreService extends IService<CmB2bStore> {

    Map<String, Object> apply(StoreApplyVO vo);

    Map<String, Object> review(StoreReviewVO vo);

    void changeStatus(String id, Integer status, String remark);
}
