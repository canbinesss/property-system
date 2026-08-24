package com.example.modules.auth.service;

import com.example.entity.system.SysUser;
import com.example.exception.CustomException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Password and terminal-role validation for the unified subject model.
 * Token issuance is intentionally kept separate until the session service
 * supports sys_user token versions.
 */
@Service
public class UnifiedAuthenticationService {

    private final UnifiedIdentityService identityService;
    private final PasswordEncoder passwordEncoder;

    public UnifiedAuthenticationService(UnifiedIdentityService identityService,
                                         PasswordEncoder passwordEncoder) {
        this.identityService = identityService;
        this.passwordEncoder = passwordEncoder;
    }

    public SysUser authenticate(String usernameOrPhone, String password, String clientType) {
        if (usernameOrPhone == null || usernameOrPhone.isBlank() || password == null) {
            throw new CustomException("400", "账号和密码不能为空");
        }
        SysUser user = identityService.findByUsername(usernameOrPhone);
        if (user == null) user = identityService.findByPhone(usernameOrPhone);
        if (user == null) throw new CustomException("401", "账号不存在");
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new CustomException("403", "账号已停用");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new CustomException("401", "密码错误");
        }
        if (!identityService.canUseClient(user.getUserId(), clientType)) {
            throw new CustomException("403", "当前账号无权使用该终端");
        }
        return user;
    }
}
