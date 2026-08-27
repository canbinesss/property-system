package com.example.modules.business.workorder;

import com.example.entity.workorder.WorkOrder;
import com.example.entity.workorder.WorkOrderRepair;
import com.example.entity.workorder.WorkOrderReview;
import com.example.entity.workorder.WorkOrderAssignmentHistory;
import com.example.entity.workorder.WorkOrderStatusHistory;
import com.example.exception.CustomException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDateTime;
import java.util.UUID;
import com.example.modules.system.audit.AuditOutboxService;

@Service
public class UnifiedWorkOrderService {
    private final WorkOrderMapper mapper;
    private final WorkOrderRepairMapper repairMapper;
    private final WorkOrderStatusHistoryMapper historyMapper;
    private final WorkOrderApplicationService validator;
    private final AuditOutboxService auditOutbox;
    public UnifiedWorkOrderService(WorkOrderMapper mapper, WorkOrderRepairMapper repairMapper,
                                   WorkOrderStatusHistoryMapper historyMapper,
                                   WorkOrderApplicationService validator) {
        this(mapper, repairMapper, historyMapper, validator, null);
    }
    @Autowired
    public UnifiedWorkOrderService(WorkOrderMapper mapper, WorkOrderRepairMapper repairMapper,
                                   WorkOrderStatusHistoryMapper historyMapper,
                                   WorkOrderApplicationService validator, AuditOutboxService auditOutbox) {
        this.mapper = mapper; this.repairMapper = repairMapper; this.historyMapper = historyMapper; this.validator = validator;
        this.auditOutbox = auditOutbox;
    }

    public WorkOrder createRepair(Long reporterId, String title, String summary, String priority) {
        return createRepair(reporterId, title, summary, priority, null, summary, "其他", null, null);
    }

    /** 保留旧调用方兼容性，预约时间为空时按原流程创建报修。 */
    public WorkOrder createRepair(Long reporterId, String title, String summary, String priority,
                                  Long categoryId, String faultDescription, String location, String contactPhone) {
        return createRepair(reporterId, title, summary, priority, categoryId, faultDescription,
                location, contactPhone, null);
    }

    @Transactional
    public WorkOrder createRepair(Long reporterId, String title, String summary, String priority,
                                  Long categoryId, String faultDescription, String location, String contactPhone, String appointmentTime) {
        return createRepair(reporterId, title, summary, priority, categoryId, faultDescription, location, contactPhone, appointmentTime, null);
    }
    @Transactional
    public WorkOrder createRepair(Long reporterId, String title, String summary, String priority,
                                  Long categoryId, String faultDescription, String location, String contactPhone, String appointmentTime, String appointmentTimeRange) {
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
        if (appointmentTime != null && !appointmentTime.isBlank()) {
            repair.setAppointmentTime(LocalDateTime.parse(appointmentTime.replace(' ', 'T')));
        }
        repair.setAppointmentTimeRange(appointmentTimeRange);
        if (repairMapper.insert(repair) != 1) throw new CustomException("500", "报修工单详情保存失败");
        publish(order, reporterId, "WORK_ORDER_CREATED", "您的报修工单已提交，请等待维修人员接单");
        return order;
    }

    @Transactional
    public WorkOrder updateRepair(Long workOrderId, Long reporterId, String title, String summary, String priority,
                                  Long categoryId, String faultDescription, String location, String contactPhone,
                                  String appointmentTime) {
        return updateRepair(workOrderId, reporterId, title, summary, priority, categoryId, faultDescription, location, contactPhone, appointmentTime, null);
    }
    @Transactional
    public WorkOrder updateRepair(Long workOrderId, Long reporterId, String title, String summary, String priority,
                                  Long categoryId, String faultDescription, String location, String contactPhone,
                                  String appointmentTime, String appointmentTimeRange) {
        WorkOrder order = mapper.selectById(workOrderId);
        if (order == null || !reporterId.equals(order.getReporterUserId())) {
            throw new CustomException("404", "工单不存在");
        }
        if (!WorkOrderStatusMachine.PENDING_ASSIGNMENT.equals(order.getStatus())) {
            throw new CustomException("400", "当前工单已接单或处理中，不能自行修改");
        }

        order.setTitle(title);
        order.setSummary(summary == null || summary.isBlank() ? title : summary);
        order.setPriority(priority == null ? "NORMAL" : priority);
        if (mapper.updateRepair(order) != 1) {
            throw new CustomException("409", "工单已被其他操作更新，请刷新后重试");
        }

        WorkOrderRepair repair = new WorkOrderRepair();
        repair.setWorkOrderId(workOrderId);
        repair.setCategoryId(categoryId);
        repair.setFaultDescription(faultDescription == null || faultDescription.isBlank() ? order.getSummary() : faultDescription);
        repair.setLocation(location == null || location.isBlank() ? "其他" : location);
        repair.setContactPhone(contactPhone);
        repair.setIsUrgent("URGENT".equals(order.getPriority()));
        if (appointmentTime != null && !appointmentTime.isBlank()) {
            repair.setAppointmentTime(LocalDateTime.parse(appointmentTime.replace(' ', 'T')));
        }
        repair.setAppointmentTimeRange(appointmentTimeRange);
        if (repairMapper.updateByWorkOrderId(repair) != 1) {
            throw new CustomException("500", "报修工单详情更新失败");
        }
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
        publish(order, operatorId, "WORK_ORDER_STATUS_CHANGED_" + target, old + " -> " + target);
    }

    @Transactional
    public void acceptPendingRepair(Long workOrderId, Long workerId, String role) {
        if (!WorkOrderStatusMachine.ROLE_WORKER.equals(role)) {
            throw new CustomException("403", "仅维修人员可接单");
        }
        WorkOrder order = mapper.selectById(workOrderId);
        if (order == null) throw new CustomException("404", "工单不存在");
        if (!WorkOrderStatusMachine.SOURCE_REPAIR.equals(order.getSourceType())
                || !WorkOrderStatusMachine.PENDING_ASSIGNMENT.equals(order.getStatus())) {
            throw new CustomException("400", "该工单已被接单或当前不可接单");
        }
        if (mapper.acceptPendingRepair(workOrderId, workerId, order.getVersion()) != 1) {
            throw new CustomException("409", "工单已被其他人员接单，请刷新后重试");
        }
        String oldStatus = order.getStatus();
        recordAssignment(order, workerId, workerId, "维修人员自主接单");
        order.setCurrentAssigneeUserId(workerId);
        order.setStatus(WorkOrderStatusMachine.ACCEPTED);
        WorkOrderStatusHistory history = new WorkOrderStatusHistory();
        history.setWorkOrderId(workOrderId); history.setOldStatus(oldStatus);
        history.setNewStatus(WorkOrderStatusMachine.ACCEPTED); history.setOperatedBy(workerId);
        history.setOperatedAt(LocalDateTime.now()); history.setComment("维修人员自主接单");
        if (historyMapper.insertHistory(history) != 1) throw new CustomException("500", "工单状态历史保存失败");
        publish(order, workerId, "WORK_ORDER_ACCEPTED", oldStatus + " -> " + WorkOrderStatusMachine.ACCEPTED);
    }

    @Transactional
    public void assign(Long workOrderId, Long assigneeId, Long operatorId, String role, String reason) {
        requireManager(role); if (assigneeId == null) throw new CustomException("400", "维修人员不能为空");
        WorkOrder order = mapper.selectById(workOrderId); if (order == null) throw new CustomException("404", "工单不存在");
        if (!WorkOrderStatusMachine.PENDING_ASSIGNMENT.equals(order.getStatus())) throw new CustomException("400", "当前状态不可派单");
        if (mapper.assign(workOrderId, assigneeId, order.getVersion()) != 1) throw new CustomException("409", "工单已被更新");
        recordAssignment(order, assigneeId, operatorId, reason);
        publish(order, operatorId, "WORK_ORDER_ASSIGNED", "assignedUserId=" + assigneeId);
    }

    @Transactional
    public void reassign(Long workOrderId, Long assigneeId, Long operatorId, String role, String reason) {
        requireManager(role); if (assigneeId == null) throw new CustomException("400", "维修人员不能为空");
        WorkOrder order = mapper.selectById(workOrderId); if (order == null) throw new CustomException("404", "工单不存在");
        if (WorkOrderStatusMachine.CLOSED.equals(order.getStatus()) || WorkOrderStatusMachine.CANCELLED.equals(order.getStatus())) throw new CustomException("400", "终态工单不可转派");
        if (mapper.reassign(workOrderId, assigneeId, order.getVersion()) != 1) throw new CustomException("409", "工单已被更新");
        recordAssignment(order, assigneeId, operatorId, reason);
        publish(order, operatorId, "WORK_ORDER_REASSIGNED", "assignedUserId=" + assigneeId);
    }

    @Transactional
    public void review(Long workOrderId, Long reviewerId, String result, String comment, String role) {
        requireManager(role); if (!"APPROVED".equals(result) && !"REJECTED".equals(result)) throw new CustomException("400", "复核结果不合法");
        WorkOrder order = mapper.selectById(workOrderId); if (order == null) throw new CustomException("404", "工单不存在");
        String target = "APPROVED".equals(result) ? WorkOrderStatusMachine.CLOSED : WorkOrderStatusMachine.REJECTED;
        transition(workOrderId, target, reviewerId, role, false, comment);
        WorkOrderReview review = new WorkOrderReview(); review.setWorkOrderId(workOrderId); review.setReviewerUserId(reviewerId); review.setResult(result); review.setComment(comment); review.setReviewedAt(LocalDateTime.now());
        if (mapper.insertReview(review) != 1) throw new CustomException("500", "复核记录保存失败");
        publish(order, reviewerId, "WORK_ORDER_REVIEWED_" + result, comment);
    }

    private void recordAssignment(WorkOrder order, Long assigneeId, Long operatorId, String reason) {
        WorkOrderAssignmentHistory history = new WorkOrderAssignmentHistory(); history.setWorkOrderId(order.getWorkOrderId()); history.setOldAssigneeUserId(order.getCurrentAssigneeUserId()); history.setNewAssigneeUserId(assigneeId); history.setOperatedBy(operatorId); history.setReason(reason); history.setOperatedAt(LocalDateTime.now());
        if (mapper.insertAssignmentHistory(history) != 1) throw new CustomException("500", "派单记录保存失败");
    }

    private void requireManager(String role) { if (role == null || !(role.equals("ADMIN") || role.equals("SUPER_ADMIN") || role.equals("OPERATOR") || role.equals("PROPERTY_MANAGER") || role.equals("ENGINEERING_MANAGER") || role.equals(WorkOrderStatusMachine.ROLE_MANAGER))) throw new CustomException("403", "无权管理工单"); }
    private void publish(WorkOrder order, Long operatorId, String eventType, String payload) {
        if (auditOutbox == null) return;
        String message = payload == null || payload.isBlank() ? "您的报修工单状态已更新" : payload;
        String recipients = order.getReporterUserId() == null ? "[]" : "[" + order.getReporterUserId() + "]";
        String eventPayload = "{\"message\":\"" + message + "\",\"recipientUserIds\":" + recipients + "}";
        auditOutbox.recordAndPublish(operatorId, "WORK_ORDER", order.getWorkOrderId(), eventType,
                null, order.getStatus(), eventType, eventPayload);
    }
}
