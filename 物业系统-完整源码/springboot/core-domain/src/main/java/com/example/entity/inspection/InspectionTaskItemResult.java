package com.example.entity.inspection;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("inspection_task_item_result")
public class InspectionTaskItemResult {
    @TableId private Long resultId;
    private Long submissionId;
    private Long taskItemId;
    private String resultCode;
    private String abnormalDescription;
    private String severity;
    private String temporaryMeasure;
    private String responsibleDepartment;
    private LocalDateTime deadlineAt;
    private LocalDateTime createdAt;
}
