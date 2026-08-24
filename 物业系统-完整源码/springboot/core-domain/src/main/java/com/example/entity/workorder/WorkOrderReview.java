package com.example.entity.workorder;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("work_order_review")
public class WorkOrderReview {
    @TableId
    private Long reviewId;
    private Long workOrderId;
    private Long reviewerUserId;
    private String result;
    private String comment;
    private LocalDateTime reviewedAt;
}
