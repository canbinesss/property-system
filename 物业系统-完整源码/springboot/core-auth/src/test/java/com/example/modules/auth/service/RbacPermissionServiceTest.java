package com.example.modules.auth.service;

import com.example.modules.auth.mapper.SysPermissionMapper;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RbacPermissionServiceTest {
    @Test
    void resolvesPermissionAndDataScope() {
        SysPermissionMapper mapper = mock(SysPermissionMapper.class);
        when(mapper.selectActiveGrants(7L, "PROPERTY_MANAGER"))
                .thenReturn(List.of(new PermissionGrant("WORK_ORDER:READ_ALL", "ALL")));
        RbacPermissionService service = new RbacPermissionService(mapper);
        assertTrue(service.hasPermission(7L, "PROPERTY_MANAGER", "WORK_ORDER:READ_ALL"));
        assertEquals("ALL", service.dataScope(7L, "PROPERTY_MANAGER", "WORK_ORDER:READ_ALL"));
        assertFalse(service.hasPermission(7L, "PROPERTY_MANAGER", "WORK_ORDER:DELETE"));
    }
}
