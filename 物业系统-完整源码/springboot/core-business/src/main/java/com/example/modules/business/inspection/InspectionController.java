package com.example.modules.business.inspection;

import com.example.common.Result;
import com.example.entity.inspection.InspectionTaskItemResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/inspection/tasks")
public class InspectionController {
    private final InspectionTaskMapper mapper;
    private final InspectionTaskApplicationService service;

    public InspectionController(InspectionTaskMapper mapper, InspectionTaskApplicationService service) {
        this.mapper = mapper; this.service = service;
    }

    @GetMapping("/mine")
    public Result mine(@RequestHeader("X-User-Id") Long userId) {
        return Result.success(mapper.selectByAssignee(userId));
    }

    @GetMapping("/admin")
    public Result admin() {
        return Result.success(mapper.selectAll());
    }

    @GetMapping("/{taskId}")
    public Result detail(@PathVariable Long taskId, @RequestHeader("X-User-Id") Long userId) {
        var task = mapper.selectById(taskId);
        if (task == null || !userId.equals(task.getAssigneeUserId())) return Result.error("404", "巡检任务不存在");
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("task", task); data.put("items", mapper.selectItems(taskId));
        return Result.success(data);
    }

    @PostMapping("/{taskId}/submit")
    public Result submit(@PathVariable Long taskId, @RequestHeader("X-User-Id") Long userId,
                         @RequestBody SubmitRequest request) {
        return Result.success(service.submit(taskId, userId, request.submittedAt() == null ? LocalDateTime.now() : request.submittedAt(), request.submissionNo() <= 0 ? 1 : request.submissionNo(),
                request.remark(), request.resultCodes(), request.itemResults()));
    }

    @PostMapping("/{taskId}/withdraw")
    public Result withdraw(@PathVariable Long taskId, @RequestHeader("X-User-Id") Long userId) {
        service.withdraw(taskId, userId, LocalDateTime.now());
        return Result.success();
    }

    @PostMapping("/{taskId}/transfer")
    public Result transfer(@PathVariable Long taskId, @RequestHeader("X-User-Id") Long operatorId,
                           @RequestHeader("X-Role") String role, @RequestBody TransferRequest request) {
        service.transfer(taskId, request.newAssigneeUserId(), operatorId, role, request.reason(), LocalDateTime.now());
        return Result.success();
    }

    public record SubmitRequest(LocalDateTime submittedAt, int submissionNo, String remark,
                                List<String> resultCodes, List<InspectionTaskItemResult> itemResults) {}
    public record TransferRequest(Long newAssigneeUserId, String reason) {}
}
