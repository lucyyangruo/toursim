package org.jeecg.b2b.supplier.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierQuote;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CmB2bSupplierQuoteMapper extends BaseMapper<CmB2bSupplierQuote> {

    List<CmB2bSupplierQuote> selectBySupplierIdWithStatus(@Param("supplierId") String supplierId,
                                                           @Param("status") Integer status);
}
