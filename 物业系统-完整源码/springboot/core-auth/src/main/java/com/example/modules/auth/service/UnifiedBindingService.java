package com.example.modules.auth.service;

import com.example.entity.SessionTokens;
import com.example.entity.system.SysUser;
import com.example.exception.CustomException;
import com.example.modules.auth.mapper.SysUserMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
public class UnifiedBindingService {
    private final SysUserMapper userMapper;
    private final RedisTemplate<String,Object> redis;
    private final TokenSessionService sessions;
    private final PasswordEncoder passwordEncoder;
    public UnifiedBindingService(SysUserMapper userMapper, RedisTemplate<String,Object> redis,
                                 TokenSessionService sessions, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper; this.redis = redis; this.sessions = sessions; this.passwordEncoder = passwordEncoder;
    }
    public String sendCode(String phone) {
        validatePhone(phone);
        String code = String.valueOf((int)((Math.random() * 9 + 1) * 100000));
        redis.opsForValue().set(codeKey(phone), code, 5, TimeUnit.MINUTES);
        return code;
    }
    public UnifiedLoginService.UnifiedLoginResult bind(String openid, String phone, String nickname, String code) {
        validatePhone(phone); verifyCode(phone, code);
        if (openid == null || openid.isBlank()) throw new CustomException("400", "微信绑定标识不能为空");
        SysUser existing = userMapper.selectByPhone(phone);
        if (existing != null && existing.getOpenid() != null && !openid.equals(existing.getOpenid())) {
            throw new CustomException("409", "该手机号已绑定其他微信账号");
        }
        if (existing == null) existing = userMapper.selectByOpenid(openid);
        SysUser user = existing;
        if (user == null) {
            user = new SysUser(); user.setUsername(phone); user.setPhone(phone); user.setNickname(nickname); user.setOpenid(openid);
            user.setPassword(passwordEncoder.encode(java.util.UUID.randomUUID().toString())); user.setStatus(1); user.setTokenVersion(0);
            if (userMapper.insert(user) != 1) throw new CustomException("500", "统一用户创建失败");
            Long roleId = userMapper.selectRoleId(UnifiedIdentityService.ROLE_NORMAL_USER);
            if (roleId == null || userMapper.insertRole(user.getUserId(), roleId) != 1) throw new CustomException("500", "普通用户角色绑定失败");
        } else if (userMapper.bindOpenid(user.getUserId(), openid, nickname) != 1) {
            throw new CustomException("409", "微信绑定失败");
        }
        redis.delete(codeKey(phone));
        SessionTokens tokens = sessions.issue(user.getUserId(), user.getUsername(), UnifiedIdentityService.ROLE_NORMAL_USER,
                user.getTokenVersion() == null ? 0 : user.getTokenVersion(), null);
        return new UnifiedLoginService.UnifiedLoginResult(user.getUserId(), user.getUsername(), user.getPhone(), UnifiedIdentityService.ROLE_NORMAL_USER, tokens);
    }
    private void verifyCode(String phone, String code) { Object cached = redis.opsForValue().get(codeKey(phone)); if (cached == null || code == null || !code.equals(String.valueOf(cached))) throw new CustomException("401", "验证码错误或已过期"); }
    private void validatePhone(String phone) { if (phone == null || !phone.matches("1\\d{10}")) throw new CustomException("400", "手机号格式不正确"); }
    private String codeKey(String phone) { return "unified:bind:code:" + phone; }
}
