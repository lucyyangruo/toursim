package org.jeecg.b2b.supplier;

import org.jeecg.b2b.merchant.entity.CmB2bMerchantUser;
import org.jeecg.b2b.merchant.service.ICmB2bMerchantUserService;
import org.jeecg.b2b.supplier.entity.CmB2bSupplier;
import org.jeecg.b2b.supplier.service.impl.CmB2bSupplierServiceImpl;
import org.jeecg.b2b.supplier.vo.SupplierApplyVO;
import org.jeecg.b2b.supplier.vo.SupplierReviewVO;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CmB2bSupplierOnboardingTest {

    @Test
    void applyCreatesPendingSupplierAndOwnerBindingForCurrentUser() {
        ICmB2bMerchantUserService merchantUserService = mock(ICmB2bMerchantUserService.class);
        TestSupplierService service = new TestSupplierService(loginUser());
        ReflectionTestUtils.setField(service, "merchantUserService", merchantUserService);

        SupplierApplyVO vo = new SupplierApplyVO();
        vo.setSupplierName("山西优选供应链有限公司");
        vo.setAuthType("MERCHANT");
        vo.setStoreType(3);
        vo.setContactPerson("张三");
        vo.setContactPhone("13800000000");
        vo.setAddress("太原市小店区");
        vo.setBusinessLicense("file_001");

        Map<String, Object> result = service.apply(vo);

        assertEquals("SUPPLIER_ID", result.get("id"));
        assertEquals(0, result.get("reviewStatus"));
        assertEquals(0, result.get("operationStatus"));
        assertEquals("山西优选供应链有限公司", service.savedSupplier.getSupplierName());
        assertEquals(3, service.savedSupplier.getStoreType());
        assertEquals(0, service.savedSupplier.getReviewStatus());
        assertEquals(0, service.savedSupplier.getOperationStatus());
        verify(merchantUserService).validateNoActiveOwnerApplication("SUPPLIER", "USER_ID");
        verify(merchantUserService).createPendingOwner("SUPPLIER", "SUPPLIER_ID", loginUser(), "13800000000");
    }

    @Test
    void reviewApprovalActivatesBindingAndAddsB2bSupplierRoleWithoutCreatingUser() {
        ISysBaseAPI sysBaseAPI = mock(ISysBaseAPI.class);
        ICmB2bMerchantUserService merchantUserService = mock(ICmB2bMerchantUserService.class);
        CmB2bMerchantUser owner = new CmB2bMerchantUser();
        owner.setUserId("USER_ID");
        when(merchantUserService.getOwner("SUPPLIER", "SUPPLIER_ID")).thenReturn(owner);
        when(merchantUserService.activateOwner("SUPPLIER", "SUPPLIER_ID")).thenReturn(owner);

        TestSupplierService service = new TestSupplierService(loginUser());
        ReflectionTestUtils.setField(service, "sysBaseAPI", sysBaseAPI);
        ReflectionTestUtils.setField(service, "merchantUserService", merchantUserService);
        service.existingSupplier = new CmB2bSupplier();
        service.existingSupplier.setId("SUPPLIER_ID");
        service.existingSupplier.setSupplierName("山西优选供应链有限公司");
        service.existingSupplier.setReviewStatus(0);
        service.existingSupplier.setOperationStatus(0);
        service.existingSupplier.setStatus(0);

        SupplierReviewVO vo = new SupplierReviewVO();
        vo.setId("SUPPLIER_ID");
        vo.setStatus(1);

        Map<String, Object> result = service.review(vo);

        assertEquals(1, service.updatedSupplier.getReviewStatus());
        assertEquals(1, service.updatedSupplier.getOperationStatus());
        assertNull(service.updatedSupplier.getLoginAccount());
        assertEquals("USER_ID", result.get("userId"));
        assertEquals("b2b_supplier", result.get("roleCode"));
        verify(merchantUserService).activateOwner("SUPPLIER", "SUPPLIER_ID");
        verify(sysBaseAPI).addUserRole("USER_ID", "b2b_supplier");
        verify(sysBaseAPI, never()).addUser(any());
    }

    @Test
    void reviewApprovalForPublicSupplierKeepsSubjectDisabledUntilClaimed() {
        ISysBaseAPI sysBaseAPI = mock(ISysBaseAPI.class);
        ICmB2bMerchantUserService merchantUserService = mock(ICmB2bMerchantUserService.class);
        CmB2bMerchantUser owner = new CmB2bMerchantUser();
        owner.setPhone("13800000000");
        when(merchantUserService.getOwner("SUPPLIER", "SUPPLIER_ID")).thenReturn(owner);

        TestSupplierService service = new TestSupplierService(loginUser());
        ReflectionTestUtils.setField(service, "sysBaseAPI", sysBaseAPI);
        ReflectionTestUtils.setField(service, "merchantUserService", merchantUserService);
        service.existingSupplier = new CmB2bSupplier();
        service.existingSupplier.setId("SUPPLIER_ID");
        service.existingSupplier.setReviewStatus(0);
        service.existingSupplier.setOperationStatus(0);
        service.existingSupplier.setStatus(0);
        service.existingSupplier.setApplySource("PUBLIC_FORM");

        SupplierReviewVO vo = new SupplierReviewVO();
        vo.setId("SUPPLIER_ID");
        vo.setStatus(1);

        Map<String, Object> result = service.review(vo);

        assertEquals(1, service.updatedSupplier.getReviewStatus());
        assertEquals(0, service.updatedSupplier.getOperationStatus());
        assertEquals(true, result.get("needClaim"));
        verify(merchantUserService, never()).activateOwner("SUPPLIER", "SUPPLIER_ID");
        verify(sysBaseAPI, never()).addUserRole(any(), any());
    }

    private LoginUser loginUser() {
        return new LoginUser().setId("USER_ID").setUsername("zhangsan").setPhone("13800000000");
    }

    private static class TestSupplierService extends CmB2bSupplierServiceImpl {
        private final LoginUser loginUser;
        private CmB2bSupplier savedSupplier;
        private CmB2bSupplier updatedSupplier;
        private CmB2bSupplier existingSupplier;

        private TestSupplierService(LoginUser loginUser) {
            this.loginUser = loginUser;
        }

        @Override
        protected LoginUser getCurrentLoginUser() {
            return loginUser;
        }

        @Override
        public boolean save(CmB2bSupplier entity) {
            entity.setId("SUPPLIER_ID");
            this.savedSupplier = entity;
            return true;
        }

        @Override
        public CmB2bSupplier getById(java.io.Serializable id) {
            return existingSupplier;
        }

        @Override
        public boolean updateById(CmB2bSupplier entity) {
            this.updatedSupplier = entity;
            return true;
        }
    }
}
