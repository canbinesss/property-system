package com.example.modules.auth.service;

import com.example.entity.system.SysUser;
import com.example.modules.auth.mapper.SysUserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UnifiedBindingServiceTest {
    @Test
    void createsUnifiedUserAndNormalRoleAfterVerifiedCode() {
        SysUserMapper mapper = mock(SysUserMapper.class); RedisTemplate<String,Object> redis = mock(RedisTemplate.class);
        ValueOperations<String,Object> values = mock(ValueOperations.class); when(redis.opsForValue()).thenReturn(values); when(values.get("unified:bind:code:13800000000")).thenReturn("123456");
        TokenSessionService sessions = mock(TokenSessionService.class); when(sessions.issue(anyLong(), anyString(), anyString(), anyInt(), any())).thenReturn(new com.example.entity.SessionTokens("a","r","s",1,2));
        when(mapper.insert(any())).thenAnswer(inv -> { ((SysUser)inv.getArgument(0)).setUserId(7L); return 1; }); when(mapper.selectRoleId("NORMAL_USER")).thenReturn(9L); when(mapper.insertRole(7L,9L)).thenReturn(1);
        UnifiedBindingService service = new UnifiedBindingService(mapper, redis, sessions, new BCryptPasswordEncoder());
        UnifiedLoginService.UnifiedLoginResult result = service.bind("OPENID", "13800000000", "张三", "123456");
        assertEquals(7L, result.userId()); verify(mapper).insertRole(7L, 9L);
    }
}
