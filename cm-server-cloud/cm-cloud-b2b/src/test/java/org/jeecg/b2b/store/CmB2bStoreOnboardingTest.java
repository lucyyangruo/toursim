package org.jeecg.b2b.store;

import org.jeecg.b2b.merchant.entity.CmB2bMerchantUser;
import org.jeecg.b2b.merchant.service.ICmB2bMerchantUserService;
import org.jeecg.b2b.store.entity.CmB2bStore;
import org.jeecg.b2b.store.service.impl.CmB2bStoreServiceImpl;
import org.jeecg.b2b.store.vo.StoreApplyVO;
import org.jeecg.b2b.store.vo.StoreReviewVO;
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

class CmB2bStoreOnboardingTest {

    @Test
    void applyCreatesPendingStoreAndOwnerBindingForCurrentUser() {
        ICmB2bMerchantUserService merchantUserService = mock(ICmB2bMerchantUserService.class);
        TestStoreService service = new TestStoreService(loginUser());
        ReflectionTestUtils.setField(service, "merchantUserService", merchantUserService);

        StoreApplyVO vo = new StoreApplyVO();
        vo.setStoreName("太原兴和便利店");
        vo.setAuthType("MERCHANT");
        vo.setContactPerson("赵六");
        vo.setContactPhone("13600000000");
        vo.setAddress("太原市杏花岭区");
        vo.setBusinessLicense("file_002");

        Map<String, Object> result = service.apply(vo);

        assertEquals("STORE_ID", result.get("id"));
        assertEquals(0, result.get("reviewStatus"));
        assertEquals(0, result.get("operationStatus"));
        assertEquals("太原兴和便利店", service.savedStore.getStoreName());
        assertEquals(0, service.savedStore.getReviewStatus());
        assertEquals(0, service.savedStore.getOperationStatus());
        verify(merchantUserService).validateNoActiveOwnerApplication("STORE", "USER_ID");
        verify(merchantUserService).createPendingOwner("STORE", "STORE_ID", loginUser(), "13600000000");
    }

    @Test
    void reviewApprovalActivatesBindingAndAddsB2bStoreRoleWithoutCreatingUser() {
        ISysBaseAPI sysBaseAPI = mock(ISysBaseAPI.class);
        ICmB2bMerchantUserService merchantUserService = mock(ICmB2bMerchantUserService.class);
        CmB2bMerchantUser owner = new CmB2bMerchantUser();
        owner.setUserId("USER_ID");
        when(merchantUserService.getOwner("STORE", "STORE_ID")).thenReturn(owner);
        when(merchantUserService.activateOwner("STORE", "STORE_ID")).thenReturn(owner);

        TestStoreService service = new TestStoreService(loginUser());
        ReflectionTestUtils.setField(service, "sysBaseAPI", sysBaseAPI);
        ReflectionTestUtils.setField(service, "merchantUserService", merchantUserService);
        service.existingStore = new CmB2bStore();
        service.existingStore.setId("STORE_ID");
        service.existingStore.setStoreName("太原兴和便利店");
        service.existingStore.setReviewStatus(0);
        service.existingStore.setOperationStatus(0);
        service.existingStore.setStatus(0);

        StoreReviewVO vo = new StoreReviewVO();
        vo.setId("STORE_ID");
        vo.setStatus(1);

        Map<String, Object> result = service.review(vo);

        assertEquals(1, service.updatedStore.getReviewStatus());
        assertEquals(1, service.updatedStore.getOperationStatus());
        assertNull(service.updatedStore.getLoginAccount());
        assertEquals("USER_ID", result.get("userId"));
        assertEquals("b2b_store", result.get("roleCode"));
        verify(merchantUserService).activateOwner("STORE", "STORE_ID");
        verify(sysBaseAPI).addUserRole("USER_ID", "b2b_store");
        verify(sysBaseAPI, never()).addUser(any());
    }

    @Test
    void reviewApprovalForPublicStoreKeepsSubjectDisabledUntilClaimed() {
        ISysBaseAPI sysBaseAPI = mock(ISysBaseAPI.class);
        ICmB2bMerchantUserService merchantUserService = mock(ICmB2bMerchantUserService.class);
        CmB2bMerchantUser owner = new CmB2bMerchantUser();
        owner.setPhone("13600000000");
        when(merchantUserService.getOwner("STORE", "STORE_ID")).thenReturn(owner);

        TestStoreService service = new TestStoreService(loginUser());
        ReflectionTestUtils.setField(service, "sysBaseAPI", sysBaseAPI);
        ReflectionTestUtils.setField(service, "merchantUserService", merchantUserService);
        service.existingStore = new CmB2bStore();
        service.existingStore.setId("STORE_ID");
        service.existingStore.setReviewStatus(0);
        service.existingStore.setOperationStatus(0);
        service.existingStore.setStatus(0);
        service.existingStore.setApplySource("PUBLIC_FORM");

        StoreReviewVO vo = new StoreReviewVO();
        vo.setId("STORE_ID");
        vo.setStatus(1);

        Map<String, Object> result = service.review(vo);

        assertEquals(1, service.updatedStore.getReviewStatus());
        assertEquals(0, service.updatedStore.getOperationStatus());
        assertEquals(true, result.get("needClaim"));
        verify(merchantUserService, never()).activateOwner("STORE", "STORE_ID");
        verify(sysBaseAPI, never()).addUserRole(any(), any());
    }

    private LoginUser loginUser() {
        return new LoginUser().setId("USER_ID").setUsername("zhaoliu").setPhone("13600000000");
    }

    private static class TestStoreService extends CmB2bStoreServiceImpl {
        private final LoginUser loginUser;
        private CmB2bStore savedStore;
        private CmB2bStore updatedStore;
        private CmB2bStore existingStore;

        private TestStoreService(LoginUser loginUser) {
            this.loginUser = loginUser;
        }

        @Override
        protected LoginUser getCurrentLoginUser() {
            return loginUser;
        }

        @Override
        public boolean save(CmB2bStore entity) {
            entity.setId("STORE_ID");
            this.savedStore = entity;
            return true;
        }

        @Override
        public CmB2bStore getById(java.io.Serializable id) {
            return existingStore;
        }

        @Override
        public boolean updateById(CmB2bStore entity) {
            this.updatedStore = entity;
            return true;
        }
    }
}
