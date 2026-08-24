package com.example.modules.auth.service;

import com.example.entity.system.SysUser;
import com.example.exception.CustomException;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UnifiedAuthenticationServiceTest {

    private final UnifiedIdentityService identity = mock(UnifiedIdentityService.class);
    private final UnifiedAuthenticationService service = new UnifiedAuthenticationService(
            identity, new BCryptPasswordEncoder());

    @Test
    void authenticatesByPhoneWhenRoleAllowsClient() {
        SysUser user = user();
        when(identity.findByUsername("13800000000")).thenReturn(null);
        when(identity.findByPhone("13800000000")).thenReturn(user);
        when(identity.canUseClient(7L, UnifiedIdentityService.CLIENT_WEB)).thenReturn(true);

        assertEquals(user, service.authenticate("13800000000", "secret",
                UnifiedIdentityService.CLIENT_WEB));
    }

    @Test
    void rejectsDisabledUser() {
        SysUser user = user();
        user.setStatus(0);
        when(identity.findByUsername("operator")).thenReturn(user);
        assertThrows(CustomException.class, () -> service.authenticate("operator", "secret",
                UnifiedIdentityService.CLIENT_WEB));
    }

    @Test
    void rejectsTerminalWithoutRole() {
        SysUser user = user();
        when(identity.findByUsername("operator")).thenReturn(user);
        when(identity.canUseClient(7L, UnifiedIdentityService.CLIENT_WEB)).thenReturn(false);
        assertThrows(CustomException.class, () -> service.authenticate("operator", "secret",
                UnifiedIdentityService.CLIENT_WEB));
    }

    private SysUser user() {
        SysUser user = new SysUser();
        user.setUserId(7L);
        user.setStatus(1);
        user.setPassword(new BCryptPasswordEncoder().encode("secret"));
        return user;
    }
}
