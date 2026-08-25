package com.example.modules.business.inspection;

import com.example.entity.inspection.InspectionTaskItemResult;
import com.example.entity.workorder.WorkOrder;
import com.example.modules.business.workorder.WorkOrderMapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class InspectionExceptionWorkOrderServiceTest {
    @Test
    void createsWorkOrderForAbnormalResult() {
        WorkOrderMapper mapper = mock(WorkOrderMapper.class);
        when(mapper.insert(any())).thenAnswer(inv -> { ((WorkOrder) inv.getArgument(0)).setWorkOrderId(88L); return 1; });
        when(mapper.insertException(any())).thenReturn(1);
        InspectionTaskItemResult result = new InspectionTaskItemResult(); result.setTaskItemId(11L);
        result.setResultCode("FAIL"); result.setSeverity("HIGH"); result.setAbnormalDescription("漏水");
        WorkOrder order = new InspectionExceptionWorkOrderService(mapper).create(result, 1L, 7L, "一号楼巡检", LocalDateTime.now());
        assertEquals(88L, order.getWorkOrderId());
        assertEquals("INSPECTION_EXCEPTION", order.getSourceType());
        verify(mapper).insertException(any());
    }

    @Test
    void ignoresNormalResult() {
        WorkOrderMapper mapper = mock(WorkOrderMapper.class);
        InspectionTaskItemResult result = new InspectionTaskItemResult(); result.setTaskItemId(11L); result.setResultCode("NORMAL");
        assertNull(new InspectionExceptionWorkOrderService(mapper).create(result, 1L, 7L, "巡检", LocalDateTime.now()));
        verifyNoInteractions(mapper);
    }
}
