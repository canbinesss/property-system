package com.example.entity.system;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Unified user subject shared by the web console and both mini-programs.
 */
@Data
@TableName("sys_user")
public class SysUser {

    @TableId
    private Long userId;
    private String username;
    private String password;
    private String nickname;
    private String phone;
    private String employeeNo;
    private String departmentName;
    private String openid;
    private Integer status;
    private Integer tokenVersion;
    private String avatarUrl;
    private String remark;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;
    private Long version;
}
