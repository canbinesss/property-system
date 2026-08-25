package com.example.modules.business.workorder;

import com.example.entity.workorder.WorkOrder;
import com.example.entity.workorder.WorkOrderRepair;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UnifiedWorkOrderServiceTest {
    @Test
    void createsRepairOrderAndExtensionTogether() {
        WorkOrderMapper orderMapper = mock(WorkOrderMapper.class);
        WorkOrderRepairMapper repairMapper = mock(WorkOrderRepairMapper.class);
        WorkOrderStatusHistoryMapper historyMapper = mock(WorkOrderStatusHistoryMapper.class);
        when(orderMapper.insert(any())).thenAnswer(invocation -> {
            WorkOrder order = invocation.getArgument(0);
            order.setWorkOrderId(42L);
            return 1;
        });
        when(repairMapper.insert(any())).thenReturn(1);

        UnifiedWorkOrderService service = new UnifiedWorkOrderService(
                orderMapper, repairMapper, historyMapper, new WorkOrderApplicationService());
        WorkOrder result = service.createRepair(7L, "宿舍报修", "水龙头漏水", "URGENT",
                3L, "水龙头漏水", "一号楼", "13800000000");

        assertEquals(42L, result.getWorkOrderId());
        verify(repairMapper).insert(argThat(repair -> {
            WorkOrderRepair value = repair;
            return value.getWorkOrderId().equals(42L)
                    && value.getCategoryId().equals(3L)
                    && value.getIsUrgent();
        }));
    }
}
