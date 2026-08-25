package com.example.modules.auth.controller;

import com.example.common.Result;
import com.example.exception.CustomException;
import com.example.modules.auth.service.UnifiedIdentityService;
import com.example.modules.auth.service.UnifiedLoginService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth/unified")
public class UnifiedAuthController {
    private final UnifiedLoginService loginService;

    public UnifiedAuthController(UnifiedLoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping("/login")
    public Result login(@RequestBody LoginRequest request) {
        if (request == null || request.usernameOrPhone() == null || request.usernameOrPhone().isBlank()
                || request.password() == null || request.password().isBlank()
                || request.clientType() == null || request.clientType().isBlank()) {
            throw new CustomException("400", "账号、密码和终端类型不能为空");
        }
        if (!UnifiedIdentityService.CLIENT_WEB.equals(request.clientType())
                && !UnifiedIdentityService.CLIENT_EMPLOYEE_MINI_PROGRAM.equals(request.clientType())
                && !UnifiedIdentityService.CLIENT_USER_MINI_PROGRAM.equals(request.clientType())) {
            throw new CustomException("400", "终端类型不合法");
        }
        return Result.success(loginService.login(request.usernameOrPhone(), request.password(),
                request.clientType(), request.deviceSessionId()));
    }

    public record LoginRequest(String usernameOrPhone, String password, String clientType,
                               String deviceSessionId) {}
}
