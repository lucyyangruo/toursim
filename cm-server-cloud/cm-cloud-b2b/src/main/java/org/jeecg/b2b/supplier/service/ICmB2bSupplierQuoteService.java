package org.jeecg.b2b.supplier.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.b2b.supplier.entity.CmB2bSupplierQuote;
import org.jeecg.b2b.supplier.vo.QuoteSubmitVO;

import java.util.List;
import java.util.Map;

public interface ICmB2bSupplierQuoteService extends IService<CmB2bSupplierQuote> {

    Map<String, Object> submit(QuoteSubmitVO vo);

    void review(String id, Integer status, String reviewRemark);

    void withdraw(String id);

    void adminWithdraw(String id, String reviewRemark);

    List<Map<String, Object>> listWithTiers(String supplierId, Integer status);
}
