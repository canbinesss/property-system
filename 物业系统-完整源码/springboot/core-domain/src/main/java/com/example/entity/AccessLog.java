package com.example.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("access_log")
public class AccessLog {
    @TableId
    private Long id;
    private Long userId;
    private Long adminId;
    private Long employeeId;
    private String username;
    private String role;
    private String method;
    private String uri;
    private String query;
    private String ip;
    private String userAgent;
    private Integer statusCode;
    private Long durationMs;
    private String error;
    private String createTime;
}
