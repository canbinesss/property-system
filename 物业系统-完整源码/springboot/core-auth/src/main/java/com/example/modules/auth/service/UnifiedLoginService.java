package com.example.modules.auth.service;

import com.example.entity.SessionTokens;
import com.example.entity.system.SysRole;
import com.example.entity.system.SysUser;
import com.example.exception.CustomException;
import org.springframework.stereotype.Service;

/** Issues a session for the unified subject after terminal and role checks. */
@Service
public class UnifiedLoginService {
    private final UnifiedAuthenticationService authenticationService;
    private final UnifiedIdentityService identityService;
    private final TokenSessionService tokenSessionService;

    public UnifiedLoginService(UnifiedAuthenticationService authenticationService,
                               UnifiedIdentityService identityService,
                               TokenSessionService tokenSessionService) {
        this.authenticationService = authenticationService;
        this.identityService = identityService;
        this.tokenSessionService = tokenSessionService;
    }

    public UnifiedLoginResult login(String usernameOrPhone, String password, String clientType,
                                    String deviceSessionId) {
        SysUser user = authenticationService.authenticate(usernameOrPhone, password, clientType);
        SysRole role = identityService.resolveLoginRole(user.getUserId(), clientType);
        if (role == null) throw new CustomException("403", "当前账号没有可用的登录角色");
        int tokenVersion = user.getTokenVersion() == null ? 0 : user.getTokenVersion();
        String username = user.getUsername() == null ? user.getPhone() : user.getUsername();
        SessionTokens tokens = tokenSessionService.issue(user.getUserId(), username,
                role.getRoleCode(), tokenVersion, deviceSessionId);
        return new UnifiedLoginResult(user.getUserId(), user.getUsername(), user.getPhone(), role.getRoleCode(), tokens);
    }

    public record UnifiedLoginResult(Long userId, String username, String phone,
                                     String roleCode, SessionTokens tokens) {}
}
