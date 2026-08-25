package com.example.modules.auth.service;

import com.example.modules.auth.mapper.SysPermissionMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RbacPermissionService {
    public static final String DATA_SCOPE_SELF = "SELF";
    public static final String DATA_SCOPE_ALL = "ALL";

    private final SysPermissionMapper permissionMapper;

    public RbacPermissionService(SysPermissionMapper permissionMapper) {
        this.permissionMapper = permissionMapper;
    }

    public List<PermissionGrant> grants(Long userId, String roleCode) {
        if (userId == null || roleCode == null || roleCode.isBlank()) return List.of();
        return permissionMapper.selectActiveGrants(userId, roleCode);
    }

    public boolean hasPermission(Long userId, String roleCode, String permissionCode) {
        if ("SUPER_ADMIN".equals(normalizeRole(roleCode))) return true;
        return grants(userId, roleCode).stream().anyMatch(grant -> grant.allows(permissionCode));
    }

    public String dataScope(Long userId, String roleCode, String permissionCode) {
        if ("SUPER_ADMIN".equals(normalizeRole(roleCode))) return DATA_SCOPE_ALL;
        return grants(userId, roleCode).stream()
                .filter(grant -> grant.allows(permissionCode))
                .map(PermissionGrant::dataScope)
                .filter(scope -> DATA_SCOPE_SELF.equals(scope) || DATA_SCOPE_ALL.equals(scope))
                .findFirst().orElse(null);
    }

    private String normalizeRole(String roleCode) {
        if (roleCode == null) return "";
        return roleCode.startsWith("ROLE_") ? roleCode.substring("ROLE_".length()) : roleCode;
    }
}
