package com.example.modules.business.workorder;

import com.example.entity.workorder.WorkOrder;
import com.example.exception.CustomException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class WorkOrderApplicationServiceTest {
    @Test
    void validatesReporterAndDiscoveredByBySource() {
        WorkOrderApplicationService service = new WorkOrderApplicationService();
        WorkOrder repair = order(WorkOrderStatusMachine.SOURCE_REPAIR);
        assertThrows(CustomException.class, () -> service.validateCreation(repair));
        repair.setReporterUserId(7L);
        service.validateCreation(repair);

        WorkOrder abnormal = order(WorkOrderStatusMachine.SOURCE_INSPECTION_EXCEPTION);
        assertThrows(CustomException.class, () -> service.validateCreation(abnormal));
        abnormal.setDiscoveredByUserId(8L);
        service.validateCreation(abnormal);
    }

    private WorkOrder order(String source) {
        WorkOrder order = new WorkOrder();
        order.setWorkOrderId(1L); order.setSourceType(source); order.setTitle("test");
        order.setStatus(WorkOrderStatusMachine.PENDING_ASSIGNMENT);
        return order;
    }
}
