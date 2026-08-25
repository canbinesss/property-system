package com.example.modules.auth.service;

import com.example.modules.auth.mapper.SysPermissionMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RbacPermissionServiceTest {
    @Test
    void readsPermissionOnlyFromActiveRoleGrant() {
        SysPermissionMapper mapper = mock(SysPermissionMapper.class);
        when(mapper.selectActiveGrants(7L, "PROPERTY_MANAGER"))
                .thenReturn(List.of(new PermissionGrant("WORK_ORDER_READ", "ALL")));
        RbacPermissionService service = new RbacPermissionService(mapper);
        assertTrue(service.hasPermission(7L, "PROPERTY_MANAGER", "WORK_ORDER_READ"));
        assertEquals("ALL", service.dataScope(7L, "PROPERTY_MANAGER", "WORK_ORDER_READ"));
        assertFalse(service.hasPermission(7L, "PROPERTY_MANAGER", "WORK_ORDER_ASSIGN"));
    }

    @Test
    void invalidInputsHaveNoPermission() {
        RbacPermissionService service = new RbacPermissionService(mock(SysPermissionMapper.class));
        assertFalse(service.hasPermission(null, "PROPERTY_MANAGER", "WORK_ORDER_READ"));
        assertNull(service.dataScope(7L, "PROPERTY_MANAGER", "UNKNOWN"));
    }
}
