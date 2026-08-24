package com.example.entity.workorder;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("work_order_exception")
public class WorkOrderException {
    @TableId
    private Long workOrderId;
    private Long inspectionTaskId;
    private Long inspectionTaskItemId;
    private Long discoveredByUserId;
    private String severity;
    private String abnormalDescription;
    private String temporaryMeasure;
    private String responsibleDepartment;
    private LocalDateTime deadlineAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;
    private Long version;
}
