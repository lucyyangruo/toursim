package org.jeecg.b2b.supplier.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierProduct;
import org.jeecg.b2b.supplier.mapper.CmB2bSupplierProductMapper;
import org.jeecg.b2b.supplier.service.ICmB2bSupplierProductService;
import org.springframework.stereotype.Service;

@Service
public class CmB2bSupplierProductServiceImpl extends ServiceImpl<CmB2bSupplierProductMapper, CmB2bSupplierProduct>
        implements ICmB2bSupplierProductService {
}
