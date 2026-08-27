package com.example.modules.business.workorder;

import com.example.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import com.example.modules.auth.service.RbacPermissionService;

@RestController
@RequestMapping("/work-orders")
public class WorkOrderController {
    private final UnifiedWorkOrderService service;
    private final WorkOrderQueryMapper queryMapper;
    private final RbacPermissionService permissions;
    public WorkOrderController(UnifiedWorkOrderService service, WorkOrderQueryMapper queryMapper, RbacPermissionService permissions) {
        this.service = service; this.queryMapper = queryMapper; this.permissions = permissions;
    }

    @GetMapping("/mine")
    public Result mine(@RequestHeader("X-User-Id") Long userId,
                       @RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 50);
        List<Map<String, Object>> list = queryMapper.findMine(userId, (safePage - 1) * safeSize, safeSize);
        return Result.success(list);
    }

    @GetMapping("/assigned-to-me")
    public Result assignedToMe(@RequestHeader("X-Role") String role, @RequestHeader("X-User-Id") Long workerId,
                               @RequestParam(defaultValue = "1") int page,
                               @RequestParam(defaultValue = "10") int size,
                               @RequestParam(required = false) String status) {
        if (!permissions.hasPermission(workerId, role, "WORK_ORDER:ACCEPT")) {
            return Result.error("403", "无权查看个人工单");
        }
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 50);
        return Result.success(queryMapper.findAssignedToMe(workerId, (safePage - 1) * safeSize, safeSize, status));
    }

    @GetMapping("/admin")
    public Result admin(@RequestHeader("X-Role") String role, @RequestHeader("X-User-Id") Long userId,
                        @RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "20") int size,
                        @RequestParam(required = false) String status) {
        if (!permissions.hasPermission(userId, role, "WORK_ORDER:READ_ALL")) {
            return Result.error("403", "无权查看全部工单");
        }
        int safePage = Math.max(page, 1); int safeSize = Math.min(Math.max(size, 1), 100);
        return Result.success(queryMapper.findAll((safePage - 1) * safeSize, safeSize, status));
    }
    @GetMapping("/admin/{id}")
    public Result adminDetail(@PathVariable Long id, @RequestHeader("X-Role") String role,
                              @RequestHeader("X-User-Id") Long userId) {
        if (!permissions.hasPermission(userId, role, "WORK_ORDER:READ_ALL")) {
            return Result.error("403", "无权查看全部工单");
        }
        Map<String, Object> detail = queryMapper.findAdminById(id);
        if (detail == null) return Result.error("404", "工单不存在");
        return Result.success(detail);
    }

    @GetMapping("/{id}")
    public Result detail(@PathVariable Long id, @RequestHeader("X-User-Id") Long userId) {
        Map<String, Object> detail = queryMapper.findMineById(id, userId);
        if (detail == null) return Result.error("404", "工单不存在");
        return Result.success(detail);
    }
    @PostMapping("/repair")
    public Result createRepair(@RequestHeader("X-User-Id") Long reporterId, @RequestBody RepairRequest request) {
        return Result.success(service.createRepair(reporterId, request.title(), request.summary(), request.priority(),
                request.categoryId(), request.faultDescription(), request.location(), request.contactPhone(), request.appointmentTime(), request.appointmentTimeRange()));
    }
    @PutMapping("/{id}/repair")
    public Result updateRepair(@PathVariable Long id, @RequestHeader("X-User-Id") Long reporterId,
                               @RequestBody RepairRequest request) {
        return Result.success(service.updateRepair(id, reporterId, request.title(), request.summary(), request.priority(),
                request.categoryId(), request.faultDescription(), request.location(), request.contactPhone(), request.appointmentTime(), request.appointmentTimeRange()));
    }
    @PostMapping("/{id}/accept")
    public Result acceptPendingRepair(@PathVariable Long id, @RequestHeader("X-User-Id") Long workerId,
                                      @RequestHeader("X-Role") String role) {
        if (!permissions.hasPermission(workerId, role, "WORK_ORDER:ACCEPT")) {
            return Result.error("403", "无权接单");
        }
        service.acceptPendingRepair(id, workerId, role);
        return Result.success();
    }
    @PostMapping("/{id}/transition")
    public Result transition(@PathVariable Long id, @RequestHeader("X-User-Id") Long operatorId,
                             @RequestHeader("X-Role") String role, @RequestBody TransitionRequest request) {
        service.transition(id, request.targetStatus(), operatorId, role, request.actorIsReporter(), request.comment());
        return Result.success();
    }
    @PostMapping("/{id}/assign")
    public Result assign(@PathVariable Long id, @RequestHeader("X-User-Id") Long operatorId, @RequestHeader("X-Role") String role, @RequestBody AssignmentRequest request) { service.assign(id, request.assigneeUserId(), operatorId, role, request.reason()); return Result.success(); }
    @PostMapping("/{id}/reassign")
    public Result reassign(@PathVariable Long id, @RequestHeader("X-User-Id") Long operatorId, @RequestHeader("X-Role") String role, @RequestBody AssignmentRequest request) { service.reassign(id, request.assigneeUserId(), operatorId, role, request.reason()); return Result.success(); }
    @PostMapping("/{id}/review")
    public Result review(@PathVariable Long id, @RequestHeader("X-User-Id") Long reviewerId, @RequestHeader("X-Role") String role, @RequestBody ReviewRequest request) { service.review(id, reviewerId, request.result(), request.comment(), role); return Result.success(); }
    public record RepairRequest(String title, String summary, String priority, Long categoryId,
                                String faultDescription, String location, String contactPhone, String appointmentTime, String appointmentTimeRange) {}
    public record TransitionRequest(String targetStatus, boolean actorIsReporter, String comment) {}
    public record AssignmentRequest(Long assigneeUserId, String reason) {}
    public record ReviewRequest(String result, String comment) {}
}
