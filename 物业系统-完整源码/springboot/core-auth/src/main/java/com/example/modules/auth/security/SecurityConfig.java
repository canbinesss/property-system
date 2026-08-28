package com.example.modules.auth.security;

import com.example.modules.auth.security.JWTAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.beans.factory.annotation.Value;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
public class SecurityConfig {

    @Value("${cors.allowed-origins:http://localhost,http://localhost:5173,https://servicewechat.com,https://*.servicewechat.com}")
    private String allowedOrigins;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JWTAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 放行 OPTIONS
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        // 放行登录和公共接口
                        .requestMatchers(
                                "/LoginRegister/userLogin",
                                "/LoginRegister/adminlogin",
                                "/LoginRegister/employeeLogin",
                                "/LoginRegister/userRegister",
                                "/LoginRegister/captcha",
                                "/LoginRegister/wechatLogin",
                                "/LoginRegister/refresh",
                                "/LoginRegister/sendSmsCode",
                                "/LoginRegister/smsLogin",
                                "/auth/unified/login",
                                "/auth/unified/bind/**",
                                "/repair/categories"
                        ).permitAll()
                        // 附件可公开读取；上传接口必须登录。
                        .requestMatchers(HttpMethod.GET, "/files/**").permitAll()
                        // 管理员专用接口
                        .requestMatchers(
                                "/employee/add",
                                "/employee/del/**",
                                "/employee/delBatch",
                                "/employee/selectAll",
                                "/employee/selectPage"
                        ).hasAnyRole(
                                "ADMIN", "SUPER_ADMIN", "OPERATOR", "PROPERTY_MANAGER", "ENGINEERING_MANAGER")
                        // 员工个人资料接口
                        .requestMatchers(
                                "/employee/updateAvatar",
                                "/employee/updata",
                                "/employee/checkOldPassword",
                                "/employee/updatePassword",
                                "/employee/selectById/**"
                        ).hasAnyRole("INSPECTION_REPAIR_WORKER", "EMPLOYEE", "ADMIN", "SUPER_ADMIN")
                        .requestMatchers("/admin/**").hasAnyRole(
                                "ADMIN", "SUPER_ADMIN", "OPERATOR", "PROPERTY_MANAGER", "ENGINEERING_MANAGER")
                        .requestMatchers("/inspection/tasks/admin").hasAnyRole(
                                "ADMIN", "SUPER_ADMIN", "OPERATOR", "PROPERTY_MANAGER", "ENGINEERING_MANAGER")
                        .requestMatchers("/inspection/tasks/analytics").hasAnyRole(
                                "ADMIN", "SUPER_ADMIN", "OPERATOR", "PROPERTY_MANAGER", "ENGINEERING_MANAGER")
                        .requestMatchers("/repair/analytics").hasAnyRole(
                                "ADMIN", "SUPER_ADMIN", "OPERATOR", "PROPERTY_MANAGER", "ENGINEERING_MANAGER")
                        .requestMatchers(
                                "/LoginRegister/selectAllUser",
                                "/LoginRegister/approval",
                                "/LoginRegister/pass",
                                "/LoginRegister/refuse",
                                "/LoginRegister/mute",
                                "/LoginRegister/ban"
                        ).hasAnyRole(
                                "ADMIN", "SUPER_ADMIN", "OPERATOR", "PROPERTY_MANAGER", "ENGINEERING_MANAGER")
                        // 维修权限 - 普通用户可访问的维修接口
                        .requestMatchers(
                                "/repair/myRepair",
                                "/repair/detail/**",
                                "/repair/cancel/**",
                                "/repair/evaluate"
                        ).hasAnyRole("NORMAL_USER", "USER", "ADMIN", "SUPER_ADMIN", "INSPECTION_REPAIR_WORKER", "REPAIRER")
                        // 维修权限 - 管理员和维修人员可访问的接口
                        .requestMatchers(
                                "/repair/allRepair",
                                "/repair/status",
                                "/repair/findWorkers",
                                "/repair/dispatchOrder",
                                "/repair/complete",
                                "/repair/accept",
                                "/repair/byWorker",
                                "/repair/evaluation/**"
                        ).hasAnyRole("INSPECTION_REPAIR_WORKER", "REPAIRER", "EMPLOYEE", "ADMIN", "SUPER_ADMIN", "ENGINEERING_MANAGER")
                        // 普通用户接口
                        .requestMatchers("/user/**").hasAnyRole("NORMAL_USER", "USER", "ADMIN", "SUPER_ADMIN")
                        // 需要登录即可访问（管理员也可访问）
                        // 其他接口必须登录
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .collect(Collectors.toList());
        if (origins.isEmpty()) {
            throw new IllegalStateException("cors.allowed-origins must contain at least one origin");
        }
        config.setAllowedOriginPatterns(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Accept", "Authorization", "Content-Type", "X-Requested-With", "X-User-Id", "X-Role"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
