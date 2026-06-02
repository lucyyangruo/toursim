package org.jeecg.b2b.merchant.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.b2b.common.service.B2bMerchantAccessService;
import org.jeecg.b2b.merchant.entity.CmB2bMerchantUser;
import org.jeecg.b2b.merchant.service.ICmB2bMerchantUserService;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.jeecg.b2b.store.entity.CmB2bStore;
import org.jeecg.b2b.store.service.ICmB2bStoreService;
import org.jeecg.b2b.supplier.entity.CmB2bSupplier;
import org.jeecg.b2b.supplier.service.ICmB2bSupplierService;

import java.util.LinkedHashMap;
import java.util.Map;

@Api(tags = "B2B-商户用户")
@RestController
@RequestMapping("/b2b/merchant/user")
public class CmB2bMerchantUserController {

    @Autowired
    private ICmB2bMerchantUserService merchantUserService;

    @Autowired
    private ICmB2bSupplierService supplierService;

    @Autowired
    private ICmB2bStoreService storeService;

    @Autowired
    private B2bMerchantAccessService accessService;

    @ApiOperation(value = "查询当前用户入驻申请状态")
    @GetMapping("/application-status")
    public Result<Map<String, Object>> applicationStatus() {
        LoginUser loginUser = accessService.currentUser();

        CmB2bMerchantUser supplier = merchantUserService.getApplicationStatus(
                ICmB2bMerchantUserService.MERCHANT_TYPE_SUPPLIER, loginUser.getId(), loginUser.getPhone());
        CmB2bMerchantUser store = merchantUserService.getApplicationStatus(
                ICmB2bMerchantUserService.MERCHANT_TYPE_STORE, loginUser.getId(), loginUser.getPhone());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("supplier", toStatusMap(supplier));
        result.put("store", toStatusMap(store));
        return Result.OK(result);
    }

    private Map<String, Object> toStatusMap(CmB2bMerchantUser m) {
        Map<String, Object> map = new LinkedHashMap<>();
        if (m == null) {
            map.put("applied", false);
            map.put("bindStatus", null);
            map.put("merchantId", null);
        } else {
            map.put("applied", true);
            map.put("bindStatus", m.getBindStatus());
            map.put("merchantId", m.getMerchantId());
            map.put("memberRole", m.getMemberRole());
            fillMerchantStatus(m, map);
        }
        return map;
    }

    private void fillMerchantStatus(CmB2bMerchantUser m, Map<String, Object> map) {
        String merchantId = m.getMerchantId();
        if (merchantId == null || merchantId.trim().isEmpty()) {
            return;
        }
        String merchantType = m.getMerchantType();
        if (ICmB2bMerchantUserService.MERCHANT_TYPE_SUPPLIER.equals(merchantType)) {
            CmB2bSupplier supplier = supplierService.getById(merchantId);
            if (supplier != null) {
                map.put("status", supplier.getStatus());
                map.put("reviewStatus", supplier.getReviewStatus());
                map.put("operationStatus", supplier.getOperationStatus());
            }
        } else if (ICmB2bMerchantUserService.MERCHANT_TYPE_STORE.equals(merchantType)) {
            CmB2bStore store = storeService.getById(merchantId);
            if (store != null) {
                map.put("status", store.getStatus());
                map.put("reviewStatus", store.getReviewStatus());
                map.put("operationStatus", store.getOperationStatus());
            }
        }
    }
}
