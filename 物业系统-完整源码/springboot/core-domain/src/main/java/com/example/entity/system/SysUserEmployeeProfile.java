package com.example.entity.system;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user_employee_profile")
public class SysUserEmployeeProfile {
    @TableId
    private Long userId;
    private String specialty;
    private String sex;
    private Integer age;
    private String description;
    private String employeeStatus;
    private String avatarUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;
    private Long version;
}
