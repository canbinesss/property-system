package com.example.modules.business.workorder;

import com.example.entity.workorder.WorkOrder;
import com.example.exception.CustomException;
import org.springframework.stereotype.Service;

@Service
public class WorkOrderApplicationService {
    public void validateCreation(WorkOrder order) {
        if (order == null || order.getSourceType() == null || order.getSourceType().isBlank()) {
            throw new CustomException("400", "工单来源不能为空");
        }
        if (order.getTitle() == null || order.getTitle().isBlank()) {
            throw new CustomException("400", "工单标题不能为空");
        }
        if (WorkOrderStatusMachine.SOURCE_REPAIR.equals(order.getSourceType())
                && order.getReporterUserId() == null) {
            throw new CustomException("400", "报修工单必须关联报修人");
        }
        if (WorkOrderStatusMachine.SOURCE_INSPECTION_EXCEPTION.equals(order.getSourceType())
                && order.getDiscoveredByUserId() == null) {
            throw new CustomException("400", "巡检异常工单必须关联异常发现人");
        }
        if (!WorkOrderStatusMachine.PENDING_ASSIGNMENT.equals(order.getStatus())) {
            throw new CustomException("400", "新工单状态必须为待派单");
        }
    }

    public void requireTransition(WorkOrder order, String targetStatus,
                                  String actorRole, boolean actorIsReporter) {
        if (order == null || order.getWorkOrderId() == null) {
            throw new CustomException("404", "工单不存在");
        }
        try {
            WorkOrderStatusMachine.requireTransition(order.getSourceType(), order.getStatus(),
                    targetStatus, actorRole, actorIsReporter);
        } catch (IllegalStateException ex) {
            throw new CustomException("400", ex.getMessage());
        }
    }
}
