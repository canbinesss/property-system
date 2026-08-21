package com.example.common;

public class RedisConstants {
    public static final long ACCESS_TOKEN_EXPIRE_SECONDS = 60 * 30;
    public static final long REFRESH_TOKEN_EXPIRE_SECONDS = 60L * 60 * 24 * 30;
    public static final long TOKEN_EXPIRE_SECONDS = REFRESH_TOKEN_EXPIRE_SECONDS;
}
