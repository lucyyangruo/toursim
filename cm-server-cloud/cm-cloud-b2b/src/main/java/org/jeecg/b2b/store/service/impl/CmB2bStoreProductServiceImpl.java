package org.jeecg.b2b.store.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.b2b.store.entity.CmB2bStoreProduct;
import org.jeecg.b2b.store.mapper.CmB2bStoreProductMapper;
import org.jeecg.b2b.store.service.ICmB2bStoreProductService;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CmB2bStoreProductServiceImpl extends ServiceImpl<CmB2bStoreProductMapper, CmB2bStoreProduct>
        implements ICmB2bStoreProductService {
}
