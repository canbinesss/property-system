package com.example.modules.auth.mapper;

import org.apache.ibatis.annotations.Mapper;
import java.util.Map;

@Mapper
public interface RefreshSessionMapper {
    int insert(Map<String, Object> params);
    Map<String, Object> findByHash(String hash);
    int revoke(String sessionId);
    int touch(String sessionId);
    int revokeBySubject(Map<String, Object> params);
}
