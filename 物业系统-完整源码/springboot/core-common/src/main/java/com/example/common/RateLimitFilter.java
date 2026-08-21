package com.example.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;

/** Lightweight Redis fixed-window protection for public/high-cost endpoints. */
@Component
public class RateLimitFilter extends OncePerRequestFilter {
    private final RedisTemplate<String, Object> redis;
    private final ObjectMapper mapper = new ObjectMapper();

    public RateLimitFilter(RedisTemplate<String, Object> redis) {
        this.redis = redis;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Rule rule = rule(request);
        if (rule == null || allow(request, rule)) {
            chain.doFilter(request, response);
            return;
        }
        response.setStatus(429);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(mapper.writeValueAsString(Map.of("code", "429", "msg", "请求过于频繁，请稍后再试")));
    }

    private boolean allow(HttpServletRequest request, Rule rule) {
        String identity = request.getRemoteAddr();
        String username = request.getParameter("username");
        String key = "rate:" + rule.name + ":" + identity + (username == null ? "" : ":" + username.trim());
        Long count = redis.opsForValue().increment(key);
        if (count != null && count == 1) redis.expire(key, Duration.ofSeconds(rule.windowSeconds));
        return count == null || count <= rule.limit;
    }

    private Rule rule(HttpServletRequest request) {
        String path = request.getRequestURI();
        if ("POST".equalsIgnoreCase(request.getMethod()) && (path.endsWith("/userLogin") || path.endsWith("/adminlogin") || path.endsWith("/employeeLogin") || path.endsWith("/smsLogin"))) return new Rule("login", 5, 300);
        if (path.endsWith("/sendSmsCode")) return new Rule("sms", 3, 300);
        if (path.endsWith("/refresh")) return new Rule("refresh", 30, 60);
        if (path.endsWith("/userRegister")) return new Rule("register", 3, 3600);
        if (path.equals("/files/upload")) return new Rule("upload", 30, 60);
        if (path.equals("/repair/add") || path.equals("/repair/submit")) return new Rule("repair", 10, 60);
        return null;
    }

    private record Rule(String name, long limit, long windowSeconds) {
    }
}
