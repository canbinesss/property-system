package com.example.modules.business.workorder;

import com.example.entity.workorder.WorkOrder;
import com.example.exception.CustomException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class UnifiedWorkOrderServiceAcceptTest {

    @Test
    void rejectsSecondWorkerWhenAtomicAcceptUpdateLosesRace() {
        WorkOrderMapper mapper = mock(WorkOrderMapper.class);
        WorkOrderStatusHistoryMapper historyMapper = mock(WorkOrderStatusHistoryMapper.class);
        UnifiedWorkOrderService service = new UnifiedWorkOrderService(mapper, mock(WorkOrderRepairMapper.class),
                historyMapper, new WorkOrderApplicationService());
        WorkOrder pendingOrder = pendingRepair(88L, 3L);
        when(mapper.selectById(88L)).thenReturn(pendingOrder);
        // The first worker has already changed the row; this worker's conditional UPDATE affects no row.
        when(mapper.acceptPendingRepair(88L, 9L, 3L)).thenReturn(0);

        CustomException error = assertThrows(CustomException.class,
                () -> service.acceptPendingRepair(88L, 9L, WorkOrderStatusMachine.ROLE_WORKER));

        assertEquals("409", error.getCode());
        assertEquals("工单已被其他人员接单，请刷新后重试", error.getMsg());
        verify(mapper).acceptPendingRepair(eq(88L), eq(9L), eq(3L));
        verifyNoInteractions(historyMapper);
    }

    private WorkOrder pendingRepair(Long id, Long version) {
        WorkOrder order = new WorkOrder();
        order.setWorkOrderId(id);
        order.setVersion(version);
        order.setSourceType(WorkOrderStatusMachine.SOURCE_REPAIR);
        order.setStatus(WorkOrderStatusMachine.PENDING_ASSIGNMENT);
        return order;
    }
}
