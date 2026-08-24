package com.example.entity.inspection;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("inspection_task_assignment_history")
public class InspectionTaskAssignmentHistory {
    @TableId private Long historyId;
    private Long taskId;
    private Long oldAssigneeUserId;
    private Long newAssigneeUserId;
    private Long operatedBy;
    private String reason;
    private LocalDateTime operatedAt;
}
