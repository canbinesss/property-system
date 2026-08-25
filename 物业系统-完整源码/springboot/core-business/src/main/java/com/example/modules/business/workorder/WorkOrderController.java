package com.example.modules.business.workorder;

import com.example.common.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/work-orders")
public class WorkOrderController {
    private final UnifiedWorkOrderService service;
    public WorkOrderController(UnifiedWorkOrderService service) { this.service = service; }
    @PostMapping("/repair")
    public Result createRepair(@RequestHeader("X-User-Id") Long reporterId, @RequestBody RepairRequest request) {
        return Result.success(service.createRepair(reporterId, request.title(), request.summary(), request.priority(),
                request.categoryId(), request.faultDescription(), request.location(), request.contactPhone()));
    }
    @PostMapping("/{id}/transition")
    public Result transition(@PathVariable Long id, @RequestHeader("X-User-Id") Long operatorId,
                             @RequestHeader("X-Role") String role, @RequestBody TransitionRequest request) {
        service.transition(id, request.targetStatus(), operatorId, role, request.actorIsReporter(), request.comment());
        return Result.success();
    }
    public record RepairRequest(String title, String summary, String priority, Long categoryId,
                                String faultDescription, String location, String contactPhone) {}
    public record TransitionRequest(String targetStatus, boolean actorIsReporter, String comment) {}
}
