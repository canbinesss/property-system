package com.example.modules.auth.service;

import com.example.common.RedisConstants;
import com.example.entity.SessionTokens;
import com.example.modules.auth.mapper.RefreshSessionMapper;
import com.example.utils.TokenUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class TokenSessionService {
    private final RefreshSessionMapper mapper;
    private final com.example.modules.auth.mapper.LoginRegisterMapper accountMapper;
    private final com.example.modules.auth.mapper.SysUserMapper sysUserMapper;
    private final RedisTemplate<String, Object> redis;
    private final SecureRandom random = new SecureRandom();

    public TokenSessionService(RefreshSessionMapper mapper, RedisTemplate<String, Object> redis, com.example.modules.auth.mapper.LoginRegisterMapper accountMapper,
                               com.example.modules.auth.mapper.SysUserMapper sysUserMapper) {
        this.mapper = mapper;
        this.redis = redis;
        this.accountMapper = accountMapper;
        this.sysUserMapper = sysUserMapper;
    }

    public SessionTokens issue(Long userId, String username, String role, int tokenVersion, String deviceSessionId) {
        String sessionId = UUID.randomUUID().toString();
        String refresh = randomToken();
        Map<String, Object> row = new HashMap<>();
        row.put("sessionId", sessionId); row.put("userId", userId); row.put("role", role);
        row.put("tokenVersion", tokenVersion); row.put("deviceSessionId", deviceSessionId);
        row.put("refreshTokenHash", hash(refresh));
        row.put("expiresAt", LocalDateTime.now().plusSeconds(RedisConstants.REFRESH_TOKEN_EXPIRE_SECONDS));
        mapper.insert(row);
        Map<String, Object> session = new HashMap<>();
        session.put("userId", userId);
        session.put("role", role);
        session.put("tokenVersion", tokenVersion);
        session.put("deviceSessionId", deviceSessionId);
        session.put("refreshTokenHash", row.get("refreshTokenHash"));
        redis.opsForValue().set(redisKey(sessionId), session, RedisConstants.REFRESH_TOKEN_EXPIRE_SECONDS, TimeUnit.SECONDS);
        String access = TokenUtils.createToken(username, String.valueOf(userId), role, tokenVersion, sessionId);
        return new SessionTokens(access, refresh, sessionId, RedisConstants.ACCESS_TOKEN_EXPIRE_SECONDS, RedisConstants.REFRESH_TOKEN_EXPIRE_SECONDS);
    }

    public boolean active(String sessionId, Long userId, String role, int tokenVersion) {
        if (sessionId == null || userId == null) return false;
        Object value = redis.opsForValue().get(redisKey(sessionId));
        if (!(value instanceof Map)) return false;
        Map<?, ?> session = (Map<?, ?>) value;
        if (!String.valueOf(session.get("tokenVersion")).equals(String.valueOf(tokenVersion))) return false;
        Integer current = unifiedRole(role) ? sysUserMapper.selectTokenVersion(userId)
                : "ROLE_ADMIN".equals(role) ? accountMapper.selectAdminTokenVersion(userId)
                : "ROLE_EMPLOYEE".equals(role) ? accountMapper.selectEmployeeTokenVersion(userId)
                : accountMapper.selectUserTokenVersion(userId);
        return current != null && current == tokenVersion;
    }

    public void revoke(String sessionId) {
        if (sessionId == null) return;
        mapper.revoke(sessionId); redis.delete(redisKey(sessionId));
    }

    public void revokeCurrent(String sessionId) {
        revoke(sessionId);
    }

    public void revokeAll(Long userId, String role) {
        Map<String, Object> params = new HashMap<>(); params.put("userId", userId); params.put("role", role);
        mapper.revokeBySubject(params);
        if (unifiedRole(role)) sysUserMapper.incrementTokenVersion(userId);
        else if ("ROLE_ADMIN".equals(role)) accountMapper.incrementAdminTokenVersion(userId);
        else if ("ROLE_EMPLOYEE".equals(role)) accountMapper.incrementEmployeeTokenVersion(userId);
        else accountMapper.incrementUserTokenVersion(userId);
    }

    public SessionTokens rotate(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) throw new IllegalArgumentException("Refresh Token 不能为空");
        Map<String, Object> row = mapper.findByHash(hash(refreshToken));
        if (row == null || value(row, "revoked_at") != null) throw new IllegalArgumentException("Refresh Token 无效");
        Object expires = value(row, "expires_at");
        if (expires instanceof java.sql.Timestamp && ((java.sql.Timestamp) expires).toLocalDateTime().isBefore(LocalDateTime.now())) throw new IllegalArgumentException("Refresh Token 已过期");
        String oldSession = String.valueOf(value(row, "session_id"));
        Object current = redis.opsForValue().get(redisKey(oldSession));
        if (!(current instanceof Map)) throw new IllegalArgumentException("登录会话已失效");
        Map<?, ?> session = (Map<?, ?>) current;
        if (!hash(refreshToken).equals(String.valueOf(session.get("refreshTokenHash")))) throw new IllegalArgumentException("Refresh Token 无效");
        mapper.revoke(oldSession); redis.delete(redisKey(oldSession));
        Long userId = ((Number) value(row, "user_id")).longValue();
        String role = String.valueOf(value(row, "role"));
        Integer tokenVersion = ((Number) value(row, "token_version")).intValue();
        Integer currentVersion = unifiedRole(role) ? sysUserMapper.selectTokenVersion(userId)
                : "ROLE_ADMIN".equals(role) ? accountMapper.selectAdminTokenVersion(userId)
                : "ROLE_EMPLOYEE".equals(role) ? accountMapper.selectEmployeeTokenVersion(userId)
                : accountMapper.selectUserTokenVersion(userId);
        if (currentVersion == null || !currentVersion.equals(tokenVersion)) throw new IllegalArgumentException("Refresh Token 已失效");
        String username = unifiedRole(role) ? null : accountMapper.selectUsernameBySubject(userId, role);
        if (unifiedRole(role)) {
            com.example.entity.system.SysUser user = sysUserMapper.selectById(userId);
            username = user == null ? null : user.getUsername();
        }
        return issue(userId, username, role, tokenVersion, (String) value(row, "device_session_id"));
    }

    public String hash(String value) {
        try { return hex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch (Exception e) { throw new IllegalStateException("Unable to hash refresh token", e); }
    }

    private String randomToken() { byte[] bytes = new byte[48]; random.nextBytes(bytes); return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); }
    private String redisKey(String sessionId) { return "auth:session:" + sessionId; }
    private boolean unifiedRole(String role) {
        if (role == null) return false;
        String normalized = role.startsWith("ROLE_") ? role.substring("ROLE_".length()) : role;
        return "ADMIN".equals(normalized)
                || "SUPER_ADMIN".equals(normalized)
                || "OPERATOR".equals(normalized)
                || "PROPERTY_MANAGER".equals(normalized)
                || "ENGINEERING_MANAGER".equals(normalized)
                || "INSPECTION_REPAIR_WORKER".equals(normalized)
                || "NORMAL_USER".equals(normalized);
    }
    private Object value(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value != null ? value : row.get(key.toUpperCase());
    }
    private String hex(byte[] bytes) { StringBuilder b = new StringBuilder(); for (byte x : bytes) b.append(String.format("%02x", x)); return b.toString(); }
}
