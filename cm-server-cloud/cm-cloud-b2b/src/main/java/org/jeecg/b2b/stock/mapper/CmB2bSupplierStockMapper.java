package org.jeecg.b2b.stock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.b2b.stock.entity.CmB2bSupplierStock;

@Mapper
public interface CmB2bSupplierStockMapper extends BaseMapper<CmB2bSupplierStock> {

    CmB2bSupplierStock selectBySupplierProduct(@Param("supplierId") String supplierId,
                                                @Param("productId") String productId);
}
