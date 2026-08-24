package com.example.modules.auth.service;

import com.example.entity.SessionTokens;
import com.example.entity.system.SysRole;
import com.example.entity.system.SysUser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class UnifiedLoginServiceTest {
    @Test
    void issuesSessionWithResolvedRoleAndPhoneFallback() {
        UnifiedAuthenticationService auth = mock(UnifiedAuthenticationService.class);
        UnifiedIdentityService identity = mock(UnifiedIdentityService.class);
        TokenSessionService sessions = mock(TokenSessionService.class);
        UnifiedLoginService service = new UnifiedLoginService(auth, identity, sessions);
        SysUser user = new SysUser(); user.setUserId(7L); user.setPhone("13800000000"); user.setTokenVersion(2);
        SysRole role = new SysRole(); role.setRoleCode("NORMAL_USER");
        SessionTokens tokens = new SessionTokens("a", "r", "s", 1, 2);
        when(auth.authenticate("13800000000", "pw", UnifiedIdentityService.CLIENT_USER_MINI_PROGRAM)).thenReturn(user);
        when(identity.resolveLoginRole(7L, UnifiedIdentityService.CLIENT_USER_MINI_PROGRAM)).thenReturn(role);
        when(sessions.issue(7L, "13800000000", "NORMAL_USER", 2, "device")).thenReturn(tokens);

        UnifiedLoginService.UnifiedLoginResult result = service.login("13800000000", "pw", UnifiedIdentityService.CLIENT_USER_MINI_PROGRAM, "device");
        assertEquals(tokens, result.tokens());
        assertEquals(7L, result.userId());
        assertEquals("NORMAL_USER", result.roleCode());
        verify(sessions).issue(7L, "13800000000", "NORMAL_USER", 2, "device");
    }
}
