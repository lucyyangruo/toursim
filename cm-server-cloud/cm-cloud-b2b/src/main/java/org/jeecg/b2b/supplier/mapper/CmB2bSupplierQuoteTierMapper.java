package org.jeecg.b2b.supplier.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierQuoteTier;

import java.util.List;

public interface CmB2bSupplierQuoteTierMapper extends BaseMapper<CmB2bSupplierQuoteTier> {

    List<CmB2bSupplierQuoteTier> selectByQuoteId(String quoteId);

    List<CmB2bSupplierQuoteTier> selectByQuoteIds(List<String> quoteIds);
}
