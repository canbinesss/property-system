package com.example.entity.workorder;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("work_order_status_history")
public class WorkOrderStatusHistory {
    @TableId
    private Long statusHistoryId;
    private Long workOrderId;
    private String oldStatus;
    private String newStatus;
    private Long operatedBy;
    private LocalDateTime operatedAt;
    private String comment;
}
