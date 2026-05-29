package org.jeecg.b2b.onboarding;

import org.jeecg.b2b.merchant.entity.CmB2bMerchantUser;
import org.jeecg.b2b.merchant.service.ICmB2bMerchantUserService;
import org.jeecg.b2b.onboarding.service.impl.CmB2bPublicOnboardingServiceImpl;
import org.jeecg.b2b.onboarding.vo.PublicClaimVO;
import org.jeecg.b2b.onboarding.vo.PublicOnboardingApplyVO;
import org.jeecg.b2b.store.entity.CmB2bStore;
import org.jeecg.b2b.store.service.ICmB2bStoreService;
import org.jeecg.b2b.supplier.entity.CmB2bSupplier;
import org.jeecg.b2b.supplier.service.ICmB2bSupplierService;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CmB2bPublicOnboardingServiceTest {

    @Test
    void publicApplyCreatesPendingSupplierAndUnclaimedOwnerBinding() {
        ICmB2bSupplierService supplierService = mock(ICmB2bSupplierService.class);
        ICmB2bMerchantUserService merchantUserService = mock(ICmB2bMerchantUserService.class);
        TestPublicOnboardingService service = new TestPublicOnboardingService(loginUser());
        ReflectionTestUtils.setField(service, "supplierService", supplierService);
        ReflectionTestUtils.setField(service, "merchantUserService", merchantUserService);

        PublicOnboardingApplyVO vo = supplierApplyVO();

        Map<String, Object> result = service.apply(vo);

        assertEquals("SUPPLIER", result.get("merchantType"));
        assertEquals("SUPPLIER_ID", result.get("merchantId"));
        assertEquals(0, result.get("reviewStatus"));
        assertEquals("山西优选供应链有限公司", service.savedSupplier.getSupplierName());
        assertEquals("PUBLIC_FORM", service.savedSupplier.getApplySource());
        assertEquals(0, service.savedSupplier.getReviewStatus());
        assertEquals(0, service.savedSupplier.getOperationStatus());
        verify(merchantUserService).createPendingOwnerForPublic("SUPPLIER", "SUPPLIER_ID", "13800000000");
    }

    @Test
    void claimSupplierActivatesUnclaimedOwnerAndGrantsRole() {
        ICmB2bSupplierService supplierService = mock(ICmB2bSupplierService.class);
        ICmB2bMerchantUserService merchantUserService = mock(ICmB2bMerchantUserService.class);
        ISysBaseAPI sysBaseAPI = mock(ISysBaseAPI.class);
        CmB2bSupplier supplier = new CmB2bSupplier();
        supplier.setId("SUPPLIER_ID");
        supplier.setReviewStatus(1);
        supplier.setOperationStatus(0);
        CmB2bMerchantUser owner = unclaimedOwner("SUPPLIER", "SUPPLIER_ID", "13800000000");
        when(supplierService.getById("SUPPLIER_ID")).thenReturn(supplier);
        when(merchantUserService.getOwner("SUPPLIER", "SUPPLIER_ID")).thenReturn(owner);

        TestPublicOnboardingService service = new TestPublicOnboardingService(loginUser());
        ReflectionTestUtils.setField(service, "supplierService", supplierService);
        ReflectionTestUtils.setField(service, "merchantUserService", merchantUserService);
        ReflectionTestUtils.setField(service, "sysBaseAPI", sysBaseAPI);

        PublicClaimVO vo = new PublicClaimVO();
        vo.setMerchantType("SUPPLIER");
        vo.setMerchantId("SUPPLIER_ID");

        Map<String, Object> result = service.claim(vo);

        assertEquals("SUPPLIER_ID", result.get("merchantId"));
        assertEquals(1, result.get("operationStatus"));
        verify(merchantUserService).claimOwner("SUPPLIER", "SUPPLIER_ID", loginUser());
        verify(supplierService).updateById(supplier);
        verify(sysBaseAPI).addUserRole("USER_ID", "b2b_supplier");
    }

    @Test
    void publicApplyCreatesPendingStoreAndUnclaimedOwnerBinding() {
        ICmB2bStoreService storeService = mock(ICmB2bStoreService.class);
        ICmB2bMerchantUserService merchantUserService = mock(ICmB2bMerchantUserService.class);
        TestPublicOnboardingService service = new TestPublicOnboardingService(loginUser());
        ReflectionTestUtils.setField(service, "storeService", storeService);
        ReflectionTestUtils.setField(service, "merchantUserService", merchantUserService);

        PublicOnboardingApplyVO vo = storeApplyVO();

        Map<String, Object> result = service.apply(vo);

        assertEquals("STORE", result.get("merchantType"));
        assertEquals("STORE_ID", result.get("merchantId"));
        assertEquals(0, result.get("reviewStatus"));
        assertEquals("太原兴和便利店", service.savedStore.getStoreName());
        assertEquals("PUBLIC_FORM", service.savedStore.getApplySource());
        assertEquals(0, service.savedStore.getReviewStatus());
        assertEquals(0, service.savedStore.getOperationStatus());
        verify(merchantUserService).createPendingOwnerForPublic("STORE", "STORE_ID", "13800000000");
    }

    @Test
    void claimStoreActivatesUnclaimedOwnerAndGrantsRole() {
        ICmB2bStoreService storeService = mock(ICmB2bStoreService.class);
        ICmB2bMerchantUserService merchantUserService = mock(ICmB2bMerchantUserService.class);
        ISysBaseAPI sysBaseAPI = mock(ISysBaseAPI.class);
        CmB2bStore store = new CmB2bStore();
        store.setId("STORE_ID");
        store.setReviewStatus(1);
        store.setOperationStatus(0);
        CmB2bMerchantUser owner = unclaimedOwner("STORE", "STORE_ID", "13800000000");
        when(storeService.getById("STORE_ID")).thenReturn(store);
        when(merchantUserService.getOwner("STORE", "STORE_ID")).thenReturn(owner);

        TestPublicOnboardingService service = new TestPublicOnboardingService(loginUser());
        ReflectionTestUtils.setField(service, "storeService", storeService);
        ReflectionTestUtils.setField(service, "merchantUserService", merchantUserService);
        ReflectionTestUtils.setField(service, "sysBaseAPI", sysBaseAPI);

        PublicClaimVO vo = new PublicClaimVO();
        vo.setMerchantType("STORE");
        vo.setMerchantId("STORE_ID");

        Map<String, Object> result = service.claim(vo);

        assertEquals("STORE_ID", result.get("merchantId"));
        assertEquals(1, result.get("operationStatus"));
        verify(merchantUserService).claimOwner("STORE", "STORE_ID", loginUser());
        verify(storeService).updateById(store);
        verify(sysBaseAPI).addUserRole("USER_ID", "b2b_store");
    }

    private PublicOnboardingApplyVO supplierApplyVO() {
        PublicOnboardingApplyVO vo = baseApplyVO();
        vo.setMerchantType("SUPPLIER");
        vo.setName("山西优选供应链有限公司");
        return vo;
    }

    private PublicOnboardingApplyVO storeApplyVO() {
        PublicOnboardingApplyVO vo = baseApplyVO();
        vo.setMerchantType("STORE");
        vo.setName("太原兴和便利店");
        return vo;
    }

    private PublicOnboardingApplyVO baseApplyVO() {
        PublicOnboardingApplyVO vo = new PublicOnboardingApplyVO();
        vo.setAuthType("MERCHANT");
        vo.setBusinessLicense("file_001");
        vo.setMainCategory("生鲜类");
        vo.setStoreType(1);
        vo.setContactPerson("张三");
        vo.setContactPhone("13800000000");
        vo.setAddress("太原市小店区示例路 1 号");
        return vo;
    }

    private LoginUser loginUser() {
        return new LoginUser().setId("USER_ID").setUsername("zhangsan").setPhone("13800000000");
    }

    private CmB2bMerchantUser unclaimedOwner(String merchantType, String merchantId, String phone) {
        CmB2bMerchantUser owner = new CmB2bMerchantUser();
        owner.setMerchantType(merchantType);
        owner.setMerchantId(merchantId);
        owner.setPhone(phone);
        owner.setMemberRole("OWNER");
        owner.setBindStatus(0);
        assertNull(owner.getUserId());
        return owner;
    }

    private static class TestPublicOnboardingService extends CmB2bPublicOnboardingServiceImpl {
        private final LoginUser loginUser;
        private CmB2bSupplier savedSupplier;
        private CmB2bStore savedStore;

        private TestPublicOnboardingService(LoginUser loginUser) {
            this.loginUser = loginUser;
        }

        @Override
        protected LoginUser getCurrentLoginUser() {
            return loginUser;
        }

        @Override
        protected void saveSupplier(CmB2bSupplier supplier) {
            supplier.setId("SUPPLIER_ID");
            savedSupplier = supplier;
        }

        @Override
        protected void saveStore(CmB2bStore store) {
            store.setId("STORE_ID");
            savedStore = store;
        }
    }
}
