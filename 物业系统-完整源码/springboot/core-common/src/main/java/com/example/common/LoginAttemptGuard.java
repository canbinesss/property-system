package com.example.common;

import com.example.exception.CustomException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class LoginAttemptGuard {
    private static final int MAX_FAILURES = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);
    private static final Duration LOCK = Duration.ofMinutes(15);
    private final RedisTemplate<String, Object> redis;

    public LoginAttemptGuard(RedisTemplate<String, Object> redis) {
        this.redis = redis;
    }

    public void assertAllowed(String identity) {
        if (Boolean.TRUE.equals(redis.hasKey(lockKey(identity)))) {
            throw new CustomException("429", "登录失败次数过多，请15分钟后再试");
        }
    }

    public void failure(String identity) {
        String key = failureKey(identity);
        Long count = redis.opsForValue().increment(key);
        if (count != null && count == 1) redis.expire(key, WINDOW);
        if (count != null && count >= MAX_FAILURES) redis.opsForValue().set(lockKey(identity), "1", LOCK);
    }

    public void success(String identity) {
        redis.delete(failureKey(identity));
        redis.delete(lockKey(identity));
    }

    private String failureKey(String identity) { return "auth:failure:" + identity; }
    private String lockKey(String identity) { return "auth:lock:" + identity; }
}
