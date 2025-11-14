package org.jeecg.exterior.api.impl;

import org.jeecg.exterior.api.ICmPaymentApi;
import org.jeecg.exterior.config.CmPaymentConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CmPaymentApiImpl implements ICmPaymentApi {

    @Autowired
    private CmPaymentConfig paymentConfig;

}
