package com.example.modules.business.inspection;

import com.example.common.Result;
import com.example.entity.inspection.InspectionTaskItemResult;
import com.example.entity.inspection.InspectionPoint;
import com.example.modules.auth.service.RbacPermissionService;
import com.example.modules.business.workorder.WorkOrderQueryMapper;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/inspection/tasks")
public class InspectionController {
    private final InspectionTaskMapper mapper;
    private final InspectionTaskApplicationService service;
    private final RbacPermissionService permissions;
    private final WorkOrderQueryMapper workOrderQueryMapper;

    public InspectionController(InspectionTaskMapper mapper, InspectionTaskApplicationService service, RbacPermissionService permissions, WorkOrderQueryMapper workOrderQueryMapper) {
        this.mapper = mapper; this.service = service; this.permissions = permissions; this.workOrderQueryMapper = workOrderQueryMapper;
    }

    @GetMapping("/mine")
    public Result mine(@RequestHeader("X-User-Id") Long userId) {
        return Result.success(mapper.selectByAssignee(userId));
    }

    @GetMapping("/admin")
    public Result admin(@RequestHeader(value = "X-User-Id", required = false) Long userId,
                        @RequestHeader(value = "X-Role", required = false) String role) {
        if (userId != null && role != null && !permissions.hasPermission(userId, role, "INSPECTION:READ_ALL")) return Result.error("403", "无权查看全部巡检任务");
        return Result.success(mapper.selectAll());
    }

    @GetMapping("/admin/overview")
    public Result overview(@RequestHeader("X-User-Id") Long userId, @RequestHeader("X-Role") String role) {
        if (!permissions.hasPermission(userId, role, "INSPECTION:READ_ALL")) return Result.error("403", "无权查看巡检数据");
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("tasks", mapper.selectAll()); data.put("points", mapper.selectPoints());
        data.put("plans", mapper.selectPlans()); data.put("templates", mapper.selectTemplates());
        data.put("records", mapper.selectRecords());
        data.put("exceptions", workOrderQueryMapper.findInspectionExceptions());
        return Result.success(data);
    }

    @PostMapping("/points")
    public Result createPoint(@RequestHeader("X-User-Id") Long userId, @RequestHeader("X-Role") String role,
                              @RequestBody InspectionPoint point) {
        if (!permissions.hasPermission(userId, role, "INSPECTION:READ_ALL")) return Result.error("403", "无权维护巡检点位");
        if (point.getPointCode() == null || point.getPointCode().isBlank() || point.getPointName() == null || point.getPointName().isBlank()) return Result.error("400", "点位编号和名称不能为空");
        mapper.insertPoint(point); return Result.success(point);
    }

    @PutMapping("/points/{pointId}")
    public Result updatePoint(@PathVariable Long pointId, @RequestHeader("X-User-Id") Long userId, @RequestHeader("X-Role") String role,
                              @RequestBody InspectionPoint point) {
        if (!permissions.hasPermission(userId, role, "INSPECTION:READ_ALL")) return Result.error("403", "无权维护巡检点位");
        point.setPointId(pointId); if (mapper.updatePoint(point) != 1) return Result.error("409", "点位已被其他操作更新或不存在"); return Result.success(point);
    }

    @PostMapping("/points/{pointId}/toggle")
    public Result togglePoint(@PathVariable Long pointId, @RequestHeader("X-User-Id") Long userId, @RequestHeader("X-Role") String role,
                              @RequestBody ToggleRequest request) {
        if (!permissions.hasPermission(userId, role, "INSPECTION:READ_ALL")) return Result.error("403", "无权维护巡检点位");
        if (mapper.updatePointEnabled(pointId, request.enabled(), request.version()) != 1) return Result.error("409", "点位已被其他操作更新或不存在"); return Result.success();
    }

    @GetMapping("/analytics")
    public Result analytics() {
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("status", mapper.analyticsStatus());
        data.put("coverage", mapper.analyticsCoverage());
        data.put("points", mapper.analyticsPoints());
        data.put("people", mapper.analyticsPeople());
        return Result.success(data);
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
    public record ToggleRequest(Boolean enabled, Long version) {}
}
