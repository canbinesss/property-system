package com.example.entity.inspection;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("inspection_task_submission")
public class InspectionTaskSubmission {
    @TableId private Long submissionId;
    private Long taskId;
    private Integer submissionNo;
    private Long submittedBy;
    private LocalDateTime submittedAt;
    private String submissionStatus;
    private String taskStatus;
    private String remark;
    private LocalDateTime createdAt;
}
