package com.example.entity.workorder;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("work_order")
public class WorkOrder {
    @TableId
    private Long workOrderId;
    private String workOrderNo;
    private String sourceType;
    private String title;
    private String summary;
    private String priority;
    private String status;
    private Long reporterUserId;
    private Long discoveredByUserId;
    private Long currentAssigneeUserId;
    private Long currentReviewerUserId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime processingAt;
    private LocalDateTime submittedReviewAt;
    private LocalDateTime completedAt;
    private LocalDateTime closedAt;
    private LocalDateTime cancelledAt;
    private Boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;
    private Long version;
}
