package com.example.entity.system;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user_resident_profile")
public class SysUserResidentProfile {
    @TableId
    private Long userId;
    private Integer buildingNo;
    private Integer unitNo;
    private Integer roomNo;
    private Integer area;
    private String residenceId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;
    private Long version;
}
