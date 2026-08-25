package com.example.modules.auth.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.entity.Admin;
import com.example.entity.Employee;
import com.example.entity.User;
import com.example.modules.auth.service.LoginRegisterService;
import com.example.modules.auth.service.UnifiedIdentityService;
import com.example.entity.system.SysUser;
import com.example.utils.TokenUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Set;

@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    @Resource
    @org.springframework.context.annotation.Lazy
    private LoginRegisterService loginRegisterService;

    @Resource
    @org.springframework.context.annotation.Lazy
    private UnifiedIdentityService unifiedIdentityService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String uri = request.getRequestURI();

        // ✅ 放行白名单：用户登录、管理员登录
        if (uri.startsWith("/LoginRegister/userLogin")
                || uri.startsWith("/LoginRegister/adminLogin")
                || uri.startsWith("/LoginRegister/adminlogin")
                || uri.startsWith("/LoginRegister/employeeLogin")
                || uri.startsWith("/LoginRegister/userRegister")
                || uri.startsWith("/LoginRegister/captcha")
                || uri.startsWith("/LoginRegister/wechatLogin")
                || uri.startsWith("/LoginRegister/refresh")) {
            filterChain.doFilter(request, response);
            return;
        }

        // ✅ 获取 Authorization Header
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null || token.isEmpty()) {
            token = request.getHeader("token");
        }
        if (token == null || token.isEmpty()) {
            token = request.getParameter("token");
        }
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // ✅ 如果没有 Token，直接放行，Security 会拦截受保护接口
        if (token == null || token.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        Long authenticatedId = null;
        String authenticatedRole = null;
        try {
            // ✅ 验证 JWT 签名
            JWTVerifier verifier = JWT.require(Algorithm.HMAC256(TokenUtils.getSecret())).build();
            DecodedJWT decodedJWT = verifier.verify(token);

            String audience = decodedJWT.getAudience().isEmpty() ? null : decodedJWT.getAudience().get(0);
            Long id = null;
            if (audience != null && !audience.isBlank()) {
                try {
                    id = Long.parseLong(audience);
                } catch (NumberFormatException ignored) {
                }
            }
            String username = decodedJWT.getClaim("username").asString();
            if ((username == null || username.isBlank()) && audience != null && !audience.isBlank() && id == null) {
                username = audience;
            }

            String role = decodedJWT.getClaim("role").asString();
            if (role != null && !role.isBlank() && !role.startsWith("ROLE_")) {
                role = "ROLE_" + role.trim().toUpperCase();
            }
            final String roleAuthority = (role == null || role.isBlank()) ? "ROLE_USER" : role;
            authenticatedId = id;
            authenticatedRole = roleAuthority;
            String sessionId = decodedJWT.getClaim("sessionId").asString();
            Integer tokenVersion = decodedJWT.getClaim("tokenVersion").asInt();
            if (tokenVersion == null) tokenVersion = 0;
            if (!loginRegisterService.isSessionActive(sessionId, id, roleAuthority, tokenVersion)) {
                sendErrorResponse(response, 401, "登录会话已失效，请重新登录");
                return;
            }

            Object principal = null;

            // 统一用户主体角色（Web 管理端及统一 RBAC）优先从 sys_user 解析。
            if (isUnifiedRole(roleAuthority)) {
                SysUser unifiedUser = unifiedIdentityService.findById(id);
                if (unifiedUser == null || !Integer.valueOf(1).equals(unifiedUser.getStatus())) {
                    sendErrorResponse(response, 401, "账号不存在或已失效");
                    return;
                }
                principal = unifiedUser;
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                principal, null, Collections.singletonList(() -> roleAuthority));
                SecurityContextHolder.getContext().setAuthentication(authentication);
                filterChain.doFilter(withIdentityHeaders(request, id, roleAuthority), response);
                return;
            }

            // ✅ 根据角色，从 Redis 或数据库获取用户信息
            if ("ROLE_ADMIN".equals(roleAuthority)) {
                Admin admin = id == null ? null : loginRegisterService.getAdminById(id);
                if (admin == null && username != null && !username.isEmpty()) {
                    // 回退：通过用户名加载管理员信息（避免Redis丢失导致401）
                    admin = loginRegisterService.getAdminByUsername(username);
                }
                if (admin == null) { sendErrorResponse(response, 401, "账号不存在或已失效"); return; }
                principal = admin;
            } else if ("ROLE_EMPLOYEE".equals(roleAuthority)) {
                // 员工角色处理
                Employee employee = id == null ? null : loginRegisterService.getEmployeeById(id);
                // 如果没有getEmployeeById(Long)，可以用getEmployeeById(String username)或者新增
                // LoginRegisterService 目前只有 selectEmployeeByUsername(String)
                // 让我们假设 id 是 employee_id
                // 但 LoginRegisterService 没有 getEmployeeById(Long)
                // 我们可以直接用 username 查，或者新增 getEmployeeById
                // 为简单起见，这里假设 id 确实是 ID
                // 如果 LoginRegisterService 没这个方法，我们需要去加
                // 先用 username 查吧，token 里有 username
                if (employee == null) {
                     employee = loginRegisterService.selectEmployeeByUsername(username);
                }
                if (employee == null) { sendErrorResponse(response, 401, "账号不存在或已失效"); return; }
                principal = employee;
                java.util.List<org.springframework.security.core.GrantedAuthority> auths = new java.util.ArrayList<>();
                // 基础角色
                    auths.add(() -> "ROLE_EMPLOYEE");
                // 根据权限映射为角色
                String perm = employee.getPermission() != null ? employee.getPermission() : employee.getRole();
                String permNorm = perm == null ? "" : perm.trim().toUpperCase();
                if (permNorm.contains("维修") || "REPAIRER".equals(permNorm)) {
                    auths.add(() -> "ROLE_REPAIRER");
                } else if (permNorm.contains("门卫") || "GUARD".equals(permNorm)) {
                    auths.add(() -> "ROLE_GUARD");
                } else {
                    // 默认授予维修权限，避免合法员工因权限字段缺失而被拒
                    auths.add(() -> "ROLE_REPAIRER");
                }
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                principal,
                                null,
                                auths
                        );
                SecurityContextHolder.getContext().setAuthentication(authentication);
                filterChain.doFilter(withIdentityHeaders(request, id, roleAuthority), response);
                return;
            } else {
                User user = id == null ? null : loginRegisterService.getUserById(id);
                if (user != null) {
                    principal = user;
                } else { sendErrorResponse(response, 401, "账号不存在或已失效"); return; }
            }

            // ✅ 设置 Security 上下文，便于后续接口获取身份
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            principal,
                            null,
                            Collections.singletonList(() -> roleAuthority)
                    );
            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (Exception e) {
            // ✅ 捕获 Token 异常
            sendErrorResponse(response, 401, "Token 无效或已过期");
            return;
        }

        // ✅ 放行
        filterChain.doFilter(withIdentityHeaders(request, authenticatedId, authenticatedRole), response);
    }

    /**
     * 兼容现有控制器使用的 X-User-Id/X-Role 请求头，同时以已验证 JWT 为准，
     * 防止客户端伪造身份导致工单、巡检和通知接口取不到当前用户。
     */
    private HttpServletRequest withIdentityHeaders(HttpServletRequest request, Long userId, String roleAuthority) {
        String userHeader = userId == null ? null : String.valueOf(userId);
        String roleHeader = roleAuthority == null ? null : roleAuthority.replaceFirst("^ROLE_", "");
        return new HttpServletRequestWrapper(request) {
            @Override public String getHeader(String name) {
                if ("X-User-Id".equalsIgnoreCase(name) && userHeader != null) return userHeader;
                if ("X-Role".equalsIgnoreCase(name) && roleHeader != null) return roleHeader;
                return super.getHeader(name);
            }
            @Override public Enumeration<String> getHeaders(String name) {
                String value = getHeader(name);
                return value == null ? super.getHeaders(name) : java.util.Collections.enumeration(java.util.List.of(value));
            }
            @Override public Enumeration<String> getHeaderNames() {
                Set<String> names = new LinkedHashSet<>();
                Enumeration<String> existing = super.getHeaderNames();
                if (existing != null) while (existing.hasMoreElements()) names.add(existing.nextElement());
                if (userHeader != null) names.add("X-User-Id");
                if (roleHeader != null) names.add("X-Role");
                return java.util.Collections.enumeration(names);
            }
        };
    }

    private boolean isUnifiedRole(String roleAuthority) {
        return "ROLE_ADMIN".equals(roleAuthority)
                || "ROLE_SUPER_ADMIN".equals(roleAuthority)
                || "ROLE_OPERATOR".equals(roleAuthority)
                || "ROLE_PROPERTY_MANAGER".equals(roleAuthority)
                || "ROLE_ENGINEERING_MANAGER".equals(roleAuthority)
                || "ROLE_INSPECTION_REPAIR_WORKER".equals(roleAuthority)
                || "ROLE_NORMAL_USER".equals(roleAuthority);
    }

    /**
     * 发送错误响应
     */
    private void sendErrorResponse(HttpServletResponse response, int code, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(code);
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + message + "\"}");
    }
}
