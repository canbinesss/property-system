package com.example.modules.auth.service;

import com.example.entity.system.SysRole;
import com.example.entity.system.SysUser;
import com.example.modules.auth.mapper.SysRoleMapper;
import com.example.modules.auth.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Read-only unified identity facade. Login endpoints are migrated separately
 * so the legacy authentication flow remains available during the transition.
 */
@Service
public class UnifiedIdentityService {

    public static final String CLIENT_WEB = "WEB";
    public static final String CLIENT_EMPLOYEE_MINI_PROGRAM = "EMPLOYEE_MINI_PROGRAM";
    public static final String CLIENT_USER_MINI_PROGRAM = "USER_MINI_PROGRAM";

    public static final String ROLE_INSPECTION_REPAIR_WORKER = "INSPECTION_REPAIR_WORKER";
    public static final String ROLE_NORMAL_USER = "NORMAL_USER";

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;

    public UnifiedIdentityService(SysUserMapper userMapper, SysRoleMapper roleMapper) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
    }

    public SysUser findById(Long userId) {
        return userId == null ? null : userMapper.selectById(userId);
    }

    public SysUser findByUsername(String username) {
        return username == null || username.isBlank() ? null : userMapper.selectByUsername(username);
    }

    public SysUser findByPhone(String phone) {
        return phone == null || phone.isBlank() ? null : userMapper.selectByPhone(phone);
    }

    public List<SysRole> activeRoles(Long userId) {
        return userId == null ? List.of() : roleMapper.selectActiveRolesByUserId(userId);
    }

    public boolean canUseClient(Long userId, String clientType) {
        if (clientType == null || clientType.isBlank()) return false;
        return activeRoles(userId).stream().anyMatch(role -> roleMatchesClient(role, clientType));
    }

    public SysRole resolveLoginRole(Long userId, String clientType) {
        if (userId == null || clientType == null || clientType.isBlank()) return null;
        if (CLIENT_WEB.equals(clientType)) return roleMapper.selectDefaultWebRole(userId);
        String roleCode = CLIENT_EMPLOYEE_MINI_PROGRAM.equals(clientType)
                ? ROLE_INSPECTION_REPAIR_WORKER
                : CLIENT_USER_MINI_PROGRAM.equals(clientType) ? ROLE_NORMAL_USER : null;
        if (roleCode == null) return null;
        return activeRoles(userId).stream()
                .filter(role -> roleCode.equals(role.getRoleCode()) && clientType.equals(role.getRoleType()))
                .findFirst().orElse(null);
    }

    public boolean roleMatchesClient(SysRole role, String clientType) {
        if (role == null || clientType == null) return false;
        return clientType.equals(role.getRoleType())
                && (CLIENT_EMPLOYEE_MINI_PROGRAM.equals(clientType)
                ? ROLE_INSPECTION_REPAIR_WORKER.equals(role.getRoleCode())
                : CLIENT_USER_MINI_PROGRAM.equals(clientType)
                ? ROLE_NORMAL_USER.equals(role.getRoleCode())
                : CLIENT_WEB.equals(clientType));
    }
}
