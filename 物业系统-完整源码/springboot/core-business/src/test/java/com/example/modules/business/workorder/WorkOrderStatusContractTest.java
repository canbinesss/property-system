package com.example.modules.business.workorder;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WorkOrderStatusContractTest {
    @Test
    void managerAndWorkerClosedLoopIsExplicit() {
        assertTrue(WorkOrderStatusMachine.canTransition("REPAIR", "PENDING_ASSIGNMENT", "ASSIGNED", "PROPERTY_MANAGER", false));
        assertTrue(WorkOrderStatusMachine.canTransition("REPAIR", "ASSIGNED", "ACCEPTED", "INSPECTION_REPAIR_WORKER", false));
        assertTrue(WorkOrderStatusMachine.canTransition("REPAIR", "PROCESSING", "PENDING_REVIEW", "INSPECTION_REPAIR_WORKER", false));
        assertTrue(WorkOrderStatusMachine.canTransition("REPAIR", "PENDING_REVIEW", "CLOSED", "PROPERTY_MANAGER", false));
        assertFalse(WorkOrderStatusMachine.canTransition("REPAIR", "CLOSED", "PROCESSING", "PROPERTY_MANAGER", false));
    }
}
