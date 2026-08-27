package com.example.modules.business.inspection;

import com.example.entity.inspection.InspectionTask;
import com.example.entity.inspection.InspectionTaskSubmission;
import com.example.entity.inspection.InspectionTaskItemResult;
import com.example.entity.inspection.InspectionTaskAssignmentHistory;
import com.example.exception.CustomException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Service
public class InspectionTaskApplicationService {
    private final InspectionTaskMapper mapper;
    private final InspectionSubmissionService submissionService;
    private final InspectionExceptionWorkOrderService exceptionWorkOrderService;

    public InspectionTaskApplicationService(InspectionTaskMapper mapper,
                                             InspectionSubmissionService submissionService,
                                             InspectionExceptionWorkOrderService exceptionWorkOrderService) {
        this.mapper = mapper;
        this.submissionService = submissionService;
        this.exceptionWorkOrderService = exceptionWorkOrderService;
    }

    @Transactional
    public InspectionTaskSubmission submit(Long taskId, Long operatorId, LocalDateTime submittedAt,
                                           int submissionNo, String remark, Collection<String> resultCodes) {
        return submit(taskId, operatorId, submittedAt, submissionNo, remark, resultCodes, List.of());
    }

    @Transactional
    public InspectionTaskSubmission submit(Long taskId, Long operatorId, LocalDateTime submittedAt,
                                           int submissionNo, String remark, Collection<String> resultCodes,
                                           Collection<InspectionTaskItemResult> itemResults) {
        InspectionTask task = mapper.selectById(taskId);
        String taskStatus = submissionService.validateAndResolveStatus(task, operatorId, submittedAt, resultCodes);
        InspectionTaskSubmission submission = new InspectionTaskSubmission();
        submission.setTaskId(taskId); submission.setSubmissionNo(mapper.nextSubmissionNo(taskId));
        submission.setSubmittedBy(operatorId); submission.setSubmittedAt(submittedAt);
        submission.setSubmissionStatus("SUBMITTED"); submission.setTaskStatus(taskStatus); submission.setRemark(remark);
        if (mapper.insertSubmission(submission) != 1) throw new CustomException("500", "巡检提交保存失败");
        if (itemResults != null) {
            for (InspectionTaskItemResult result : itemResults) {
                if (result == null || result.getTaskItemId() == null || result.getResultCode() == null) {
                    throw new CustomException("400", "检查项结果不完整");
                }
                result.setSubmissionId(submission.getSubmissionId());
                if (mapper.insertItemResult(result) != 1) throw new CustomException("500", "检查项结果保存失败");
                exceptionWorkOrderService.create(result, task.getTaskId(), operatorId,
                        task.getTaskName(), submittedAt);
            }
        }
        task.setCurrentSubmissionId(submission.getSubmissionId()); task.setStatus(taskStatus);
        if (mapper.updateCurrentSubmission(task) != 1) throw new CustomException("409", "巡检任务已被其他操作更新");
        return submission;
    }

    @Transactional
    public void withdraw(Long taskId, Long operatorId, LocalDateTime now) {
        InspectionTask task = mapper.selectById(taskId);
        submissionService.validateWithdrawal(task, operatorId, now);
        if (task.getCurrentSubmissionId() == null || mapper.withdrawSubmission(task.getCurrentSubmissionId()) != 1) {
            throw new CustomException("409", "巡检提交已被撤回或不存在");
        }
        task.setStatus(InspectionTaskRules.NOT_STARTED);
        task.setCurrentSubmissionId(null);
        if (mapper.updateCurrentSubmission(task) != 1) throw new CustomException("409", "巡检任务已被其他操作更新");
    }

    @Transactional
    public void transfer(Long taskId, Long newAssigneeUserId, Long operatorId, String operatorRole,
                         String reason, LocalDateTime operatedAt) {
        if (!WorkOrderRole.isManager(operatorRole)) throw new CustomException("403", "无权转派巡检任务");
        if (newAssigneeUserId == null || operatorId == null) throw new CustomException("400", "转派人员不能为空");
        InspectionTask task = mapper.selectById(taskId);
        if (task == null || task.getTaskId() == null) throw new CustomException("404", "巡检任务不存在");
        Long oldAssignee = task.getAssigneeUserId();
        if (newAssigneeUserId.equals(oldAssignee)) throw new CustomException("400", "新执行人与当前执行人相同");
        task.setAssigneeUserId(newAssigneeUserId);
        if (mapper.updateAssignee(task) != 1) throw new CustomException("409", "巡检任务已被其他操作更新");
        InspectionTaskAssignmentHistory history = new InspectionTaskAssignmentHistory();
        history.setTaskId(taskId); history.setOldAssigneeUserId(oldAssignee); history.setNewAssigneeUserId(newAssigneeUserId);
        history.setOperatedBy(operatorId); history.setReason(reason); history.setOperatedAt(operatedAt == null ? LocalDateTime.now() : operatedAt);
        if (mapper.insertAssignmentHistory(history) != 1) throw new CustomException("500", "转派历史保存失败");
    }

    private static final class WorkOrderRole { private static boolean isManager(String role) { return "MANAGER".equals(role) || "ADMIN".equals(role) || "SUPER_ADMIN".equals(role) || "OPERATOR".equals(role) || "PROPERTY_MANAGER".equals(role) || "ENGINEERING_MANAGER".equals(role); } }
}
