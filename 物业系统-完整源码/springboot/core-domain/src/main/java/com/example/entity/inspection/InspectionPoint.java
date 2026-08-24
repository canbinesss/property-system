package com.example.entity.inspection;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("inspection_point")
public class InspectionPoint {
    @TableId private Long pointId;
    private String pointCode;
    private String pointName;
    private String pointType;
    private String area;
    private String floor;
    private String detailAddress;
    private Boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;
    private Long version;
}
