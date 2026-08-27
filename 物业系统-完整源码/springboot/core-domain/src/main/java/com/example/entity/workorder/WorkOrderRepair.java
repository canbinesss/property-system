package com.example.entity.workorder;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("work_order_repair")
public class WorkOrderRepair {
    @TableId
    private Long workOrderId;
    private Long categoryId;
    private String faultDescription;
    private String location;
    private String contactPhone;
    private LocalDateTime appointmentTime;
    private String appointmentTimeRange;
    private Boolean isUrgent;
    private Integer evaluationScore;
    private String evaluationContent;
    private LocalDateTime evaluatedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;
    private Long version;
}
