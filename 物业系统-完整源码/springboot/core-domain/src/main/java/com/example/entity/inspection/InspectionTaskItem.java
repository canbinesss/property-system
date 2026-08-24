package com.example.entity.inspection;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("inspection_task_item")
public class InspectionTaskItem {
    @TableId private Long taskItemId;
    private Long taskId;
    private Long templateItemId;
    private String itemCode;
    private String itemName;
    private String checkMethod;
    private String normalStandard;
    private String resultOptions;
    private Integer itemOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;
    private LocalDateTime deletedAt;
    private Long deletedBy;
    private Long version;
}
