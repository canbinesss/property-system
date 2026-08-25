package com.example.modules.auth.controller;

import com.example.common.Result;
import com.example.exception.CustomException;
import com.example.modules.auth.service.UnifiedIdentityService;
import com.example.modules.auth.service.UnifiedLoginService;
import com.example.modules.auth.service.UnifiedBindingService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth/unified")
public class UnifiedAuthController {
    private final UnifiedLoginService loginService;
    private final UnifiedBindingService bindingService;

    public UnifiedAuthController(UnifiedLoginService loginService, UnifiedBindingService bindingService) {
        this.loginService = loginService; this.bindingService = bindingService;
    }

    @PostMapping("/bind/send-code")
    public Result sendBindCode(@RequestBody PhoneRequest request) { return Result.success(bindingService.sendCode(request.phone())); }

    @PostMapping("/bind")
    public Result bind(@RequestBody BindRequest request) { return Result.success(bindingService.bind(request.openid(), request.phone(), request.nickname(), request.code())); }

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
    public record PhoneRequest(String phone) {}
    public record BindRequest(String openid, String phone, String nickname, String code) {}
}
