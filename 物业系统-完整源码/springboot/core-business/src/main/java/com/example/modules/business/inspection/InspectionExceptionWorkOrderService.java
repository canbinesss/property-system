package com.example.modules.business.inspection;

import com.example.entity.inspection.InspectionTaskItemResult;
import com.example.entity.workorder.WorkOrder;
import com.example.entity.workorder.WorkOrderException;
import com.example.modules.business.workorder.WorkOrderMapper;
import com.example.modules.business.workorder.WorkOrderStatusMachine;
import com.example.exception.CustomException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class InspectionExceptionWorkOrderService {
    private final WorkOrderMapper mapper;

    public InspectionExceptionWorkOrderService(WorkOrderMapper mapper) { this.mapper = mapper; }

    @Transactional
    public WorkOrder create(InspectionTaskItemResult result, Long taskId, Long discoveredByUserId,
                            String taskName, LocalDateTime createdAt) {
        if (result == null || result.getTaskItemId() == null || !InspectionTaskRules.isAbnormal(result.getResultCode())) {
            return null;
        }
        if (taskId == null || discoveredByUserId == null) throw new CustomException("400", "异常工单关联信息不完整");
        WorkOrder order = new WorkOrder();
        order.setWorkOrderNo("WO-INSP-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20));
        order.setSourceType(WorkOrderStatusMachine.SOURCE_INSPECTION_EXCEPTION);
        order.setTitle((taskName == null ? "巡检异常" : taskName) + " - 检查项异常");
        order.setSummary(result.getAbnormalDescription()); order.setPriority(priority(result.getSeverity()));
        order.setStatus(WorkOrderStatusMachine.PENDING_ASSIGNMENT); order.setDiscoveredByUserId(discoveredByUserId);
        if (mapper.insert(order) != 1) throw new CustomException("500", "异常工单保存失败");
        WorkOrderException exception = new WorkOrderException();
        exception.setWorkOrderId(order.getWorkOrderId()); exception.setInspectionTaskId(taskId);
        exception.setInspectionTaskItemId(result.getTaskItemId()); exception.setDiscoveredByUserId(discoveredByUserId);
        exception.setSeverity(result.getSeverity() == null ? "MEDIUM" : result.getSeverity());
        exception.setAbnormalDescription(result.getAbnormalDescription() == null ? "检查项异常" : result.getAbnormalDescription());
        exception.setTemporaryMeasure(result.getTemporaryMeasure() == null ? "待处理" : result.getTemporaryMeasure());
        exception.setResponsibleDepartment(result.getResponsibleDepartment() == null ? "待分派" : result.getResponsibleDepartment());
        exception.setDeadlineAt(result.getDeadlineAt() == null ? createdAt : result.getDeadlineAt());
        if (mapper.insertException(exception) != 1) throw new CustomException("500", "异常工单详情保存失败");
        return order;
    }

    private String priority(String severity) {
        return "URGENT".equals(severity) || "HIGH".equals(severity) ? "URGENT" : "NORMAL";
    }
}
