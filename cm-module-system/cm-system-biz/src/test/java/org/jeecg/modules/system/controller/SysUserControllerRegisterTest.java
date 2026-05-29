package org.jeecg.modules.system.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SysUserControllerRegisterTest {

    @Test
    void webRegisterWithoutOpenIdDoesNotNeedShopUserSync() {
        assertFalse(SysUserController.shouldSyncShopUserAfterRegister(null));
        assertFalse(SysUserController.shouldSyncShopUserAfterRegister(""));
        assertFalse(SysUserController.shouldSyncShopUserAfterRegister("   "));
    }

    @Test
    void wxRegisterWithOpenIdNeedsShopUserSync() {
        assertTrue(SysUserController.shouldSyncShopUserAfterRegister("wx-open-id"));
    }
}
