package com.example.modules.auth.service;

import com.example.entity.system.SysRole;
import com.example.modules.auth.mapper.SysRoleMapper;
import com.example.modules.auth.mapper.SysUserMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UnifiedIdentityServiceTest {

    private final SysRoleMapper roleMapper = mock(SysRoleMapper.class);
    private final UnifiedIdentityService service = new UnifiedIdentityService(
            mock(SysUserMapper.class), roleMapper);

    @Test
    void webUsesAdministratorSelectedDefaultRole() {
        SysRole role = role("PROPERTY_MANAGER", UnifiedIdentityService.CLIENT_WEB);
        when(roleMapper.selectDefaultWebRole(7L)).thenReturn(role);
        assertTrue(service.resolveLoginRole(7L, UnifiedIdentityService.CLIENT_WEB) == role);
    }

    @Test
    void miniProgramsResolveTheirFixedRole() {
        SysRole role = role(UnifiedIdentityService.ROLE_NORMAL_USER,
                UnifiedIdentityService.CLIENT_USER_MINI_PROGRAM);
        when(roleMapper.selectActiveRolesByUserId(7L)).thenReturn(java.util.List.of(role));
        assertTrue(service.resolveLoginRole(7L, UnifiedIdentityService.CLIENT_USER_MINI_PROGRAM) == role);
    }

    @Test
    void webRoleCanUseWebClient() {
        SysRole role = role("ENGINEERING_MANAGER", "WEB");
        assertTrue(service.roleMatchesClient(role, UnifiedIdentityService.CLIENT_WEB));
    }

    @Test
    void workerRoleCanUseOnlyEmployeeMiniProgram() {
        SysRole role = role(UnifiedIdentityService.ROLE_INSPECTION_REPAIR_WORKER,
                UnifiedIdentityService.CLIENT_EMPLOYEE_MINI_PROGRAM);
        assertTrue(service.roleMatchesClient(role, UnifiedIdentityService.CLIENT_EMPLOYEE_MINI_PROGRAM));
        assertFalse(service.roleMatchesClient(role, UnifiedIdentityService.CLIENT_WEB));
        assertFalse(service.roleMatchesClient(role, UnifiedIdentityService.CLIENT_USER_MINI_PROGRAM));
    }

    @Test
    void normalUserRoleCanUseOnlyUserMiniProgram() {
        SysRole role = role(UnifiedIdentityService.ROLE_NORMAL_USER,
                UnifiedIdentityService.CLIENT_USER_MINI_PROGRAM);
        assertTrue(service.roleMatchesClient(role, UnifiedIdentityService.CLIENT_USER_MINI_PROGRAM));
        assertFalse(service.roleMatchesClient(role, UnifiedIdentityService.CLIENT_WEB));
    }

    @Test
    void nullRoleOrClientIsRejected() {
        assertFalse(service.roleMatchesClient(null, UnifiedIdentityService.CLIENT_WEB));
        assertFalse(service.roleMatchesClient(role("ENGINEERING_MANAGER", "WEB"), null));
    }

    private SysRole role(String code, String type) {
        SysRole role = new SysRole();
        role.setRoleCode(code);
        role.setRoleType(type);
        return role;
    }
}
