package org.jeecg.b2b.payment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.b2b.payment.entity.CmB2bPayment;
import org.jeecg.b2b.payment.vo.ManualConfirmVO;
import org.jeecg.b2b.payment.vo.PaymentPendingVO;
import org.jeecg.b2b.payment.vo.PaymentQueryVO;

import java.util.Map;

public interface ICmB2bPaymentService extends IService<CmB2bPayment> {

    CmB2bPayment createPayment(String storeOrderId);

    Map<String, Object> manualConfirm(ManualConfirmVO vo);

    CmB2bPayment queryByOrderNo(String orderNo);

    IPage<PaymentPendingVO> pendingList(PaymentQueryVO query, Page<PaymentPendingVO> page);
}
