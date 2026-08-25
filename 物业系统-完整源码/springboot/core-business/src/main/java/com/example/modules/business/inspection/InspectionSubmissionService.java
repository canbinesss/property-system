package com.example.modules.business.inspection;

import com.example.entity.inspection.InspectionTask;
import com.example.exception.CustomException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;

/** Application-level validation for inspection submission and resubmission. */
@Service
public class InspectionSubmissionService {
    public String validateAndResolveStatus(InspectionTask task, Long operatorId,
                                           LocalDateTime submittedAt, Collection<String> resultCodes) {
        if (task == null || task.getTaskId() == null) throw new CustomException("404", "巡检任务不存在");
        if (operatorId == null || !operatorId.equals(task.getAssigneeUserId())) {
            throw new CustomException("403", "无权提交该巡检任务");
        }
        if (submittedAt == null || task.getDeadlineAt() == null) {
            throw new CustomException("400", "巡检提交时间不能为空");
        }
        return InspectionTaskRules.statusOnSubmission(submittedAt, task.getDeadlineAt(),
                resultCodes == null ? java.util.List.of() : resultCodes);
    }

    public void validateWithdrawal(InspectionTask task, Long operatorId, LocalDateTime now) {
        if (task == null || task.getTaskId() == null) throw new CustomException("404", "巡检任务不存在");
        if (operatorId == null || !operatorId.equals(task.getAssigneeUserId())) {
            throw new CustomException("403", "无权撤回该巡检任务");
        }
        if (task.getDeadlineAt() == null || now == null || now.isAfter(task.getDeadlineAt())) {
            throw new CustomException("400", "已超过巡检截止时间，不能撤回");
        }
        if (!InspectionTaskRules.COMPLETED.equals(task.getStatus())
                && !InspectionTaskRules.ABNORMAL_COMPLETED.equals(task.getStatus())) {
            throw new CustomException("400", "当前任务状态不允许撤回");
        }
    }
}
