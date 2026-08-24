package com.example.entity.inspection;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("inspection_task")
public class InspectionTask {
    @TableId private Long taskId;
    private String taskCode;
    private Long planId;
    private Long routeId;
    private Long pointId;
    private Long assigneeUserId;
    private String taskName;
    private LocalDate planDate;
    private String shiftCode;
    private LocalDateTime plannedStartAt;
    private LocalDateTime deadlineAt;
    private String status;
    private Long currentSubmissionId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;
    private Long version;
}
