package com.example.modules.business.workorder;

import com.example.entity.workorder.WorkOrder;
import com.example.entity.workorder.WorkOrderRepair;
import com.example.entity.workorder.WorkOrderStatusHistory;
import com.example.exception.CustomException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UnifiedWorkOrderService {
    private final WorkOrderMapper mapper;
    private final WorkOrderRepairMapper repairMapper;
    private final WorkOrderStatusHistoryMapper historyMapper;
    private final WorkOrderApplicationService validator;
    public UnifiedWorkOrderService(WorkOrderMapper mapper, WorkOrderRepairMapper repairMapper,
                                   WorkOrderStatusHistoryMapper historyMapper,
                                   WorkOrderApplicationService validator) {
        this.mapper = mapper; this.repairMapper = repairMapper; this.historyMapper = historyMapper; this.validator = validator;
    }

    public WorkOrder createRepair(Long reporterId, String title, String summary, String priority) {
        return createRepair(reporterId, title, summary, priority, null, summary, "其他", null);
    }

    @Transactional
    public WorkOrder createRepair(Long reporterId, String title, String summary, String priority,
                                  Long categoryId, String faultDescription, String location, String contactPhone) {
        WorkOrder order = new WorkOrder(); order.setWorkOrderNo("WO-" + UUID.randomUUID().toString().replace("-", "").substring(0, 24));
        order.setSourceType(WorkOrderStatusMachine.SOURCE_REPAIR); order.setTitle(title);
        order.setSummary(summary == null || summary.isBlank() ? title : summary);
        order.setPriority(priority == null ? "NORMAL" : priority); order.setStatus(WorkOrderStatusMachine.PENDING_ASSIGNMENT); order.setReporterUserId(reporterId);
        validator.validateCreation(order);
        if (mapper.insert(order) != 1) throw new CustomException("500", "工单创建失败");
        WorkOrderRepair repair = new WorkOrderRepair();
        repair.setWorkOrderId(order.getWorkOrderId()); repair.setCategoryId(categoryId);
        repair.setFaultDescription(faultDescription == null || faultDescription.isBlank() ? order.getSummary() : faultDescription);
        repair.setLocation(location == null || location.isBlank() ? "其他" : location);
        repair.setContactPhone(contactPhone); repair.setIsUrgent("URGENT".equals(order.getPriority()));
        if (repairMapper.insert(repair) != 1) throw new CustomException("500", "报修工单详情保存失败");
        return order;
    }
    @Transactional
    public void transition(Long workOrderId, String target, Long operatorId, String role, boolean reporter, String comment) {
        WorkOrder order = historyMapper.selectById(workOrderId);
        if (order == null) throw new CustomException("404", "工单不存在");
        validator.requireTransition(order, target, role, reporter);
        String old = order.getStatus(); order.setStatus(target);
        if (historyMapper.updateStatus(order) != 1) throw new CustomException("409", "工单已被其他操作更新");
        WorkOrderStatusHistory history = new WorkOrderStatusHistory(); history.setWorkOrderId(workOrderId); history.setOldStatus(old); history.setNewStatus(target);
        history.setOperatedBy(operatorId); history.setOperatedAt(LocalDateTime.now()); history.setComment(comment);
        if (historyMapper.insertHistory(history) != 1) throw new CustomException("500", "工单状态历史保存失败");
    }
}
