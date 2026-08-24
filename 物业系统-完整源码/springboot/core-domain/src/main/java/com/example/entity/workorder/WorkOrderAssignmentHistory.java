package com.example.entity.workorder;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("work_order_assignment_history")
public class WorkOrderAssignmentHistory {
    @TableId
    private Long assignmentHistoryId;
    private Long workOrderId;
    private Long oldAssigneeUserId;
    private Long newAssigneeUserId;
    private Long operatedBy;
    private String reason;
    private LocalDateTime operatedAt;
}
