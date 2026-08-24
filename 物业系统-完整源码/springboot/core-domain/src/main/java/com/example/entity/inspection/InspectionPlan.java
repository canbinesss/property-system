package com.example.entity.inspection;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("inspection_plan")
public class InspectionPlan {
    @TableId private Long planId;
    private String planCode;
    private String planName;
    private Long routeId;
    private Long assigneeUserId;
    private String cycleType;
    private String cycleRule;
    private String shiftCode;
    private LocalTime plannedStartTime;
    private LocalTime deadlineTime;
    private Boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;
    private Long version;
}
