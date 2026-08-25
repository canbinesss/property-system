package com.example.modules.business.inspection;

import com.example.entity.inspection.InspectionTask;
import com.example.entity.inspection.InspectionTaskSubmission;
import com.example.exception.CustomException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;

@Service
public class InspectionTaskApplicationService {
    private final InspectionTaskMapper mapper;
    private final InspectionSubmissionService submissionService;

    public InspectionTaskApplicationService(InspectionTaskMapper mapper,
                                             InspectionSubmissionService submissionService) {
        this.mapper = mapper;
        this.submissionService = submissionService;
    }

    @Transactional
    public InspectionTaskSubmission submit(Long taskId, Long operatorId, LocalDateTime submittedAt,
                                           int submissionNo, String remark, Collection<String> resultCodes) {
        InspectionTask task = mapper.selectById(taskId);
        String taskStatus = submissionService.validateAndResolveStatus(task, operatorId, submittedAt, resultCodes);
        InspectionTaskSubmission submission = new InspectionTaskSubmission();
        submission.setTaskId(taskId); submission.setSubmissionNo(submissionNo);
        submission.setSubmittedBy(operatorId); submission.setSubmittedAt(submittedAt);
        submission.setSubmissionStatus("SUBMITTED"); submission.setTaskStatus(taskStatus); submission.setRemark(remark);
        if (mapper.insertSubmission(submission) != 1) throw new CustomException("500", "巡检提交保存失败");
        task.setCurrentSubmissionId(submission.getSubmissionId()); task.setStatus(taskStatus);
        if (mapper.updateCurrentSubmission(task) != 1) throw new CustomException("409", "巡检任务已被其他操作更新");
        return submission;
    }
}
