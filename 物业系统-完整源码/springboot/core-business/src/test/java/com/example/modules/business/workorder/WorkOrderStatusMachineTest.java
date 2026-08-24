package com.example.modules.business.workorder;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkOrderStatusMachineTest {

    @Test
    void workerCanProcessAndSubmitReview() {
        assertTrue(WorkOrderStatusMachine.canTransition("REPAIR", "ASSIGNED", "ACCEPTED", "INSPECTION_REPAIR_WORKER", false));
        assertTrue(WorkOrderStatusMachine.canTransition("REPAIR", "ACCEPTED", "PROCESSING", "INSPECTION_REPAIR_WORKER", false));
        assertTrue(WorkOrderStatusMachine.canTransition("REPAIR", "PROCESSING", "PENDING_REVIEW", "INSPECTION_REPAIR_WORKER", false));
    }

    @Test
    void managerCanReviewButWorkerCannotClose() {
        assertTrue(WorkOrderStatusMachine.canTransition("INSPECTION_EXCEPTION", "PENDING_REVIEW", "CLOSED", "MANAGER", false));
        assertFalse(WorkOrderStatusMachine.canTransition("INSPECTION_EXCEPTION", "PENDING_REVIEW", "CLOSED", "INSPECTION_REPAIR_WORKER", false));
    }

    @Test
    void onlyRepairReporterCanCancelBeforeAssignment() {
        assertTrue(WorkOrderStatusMachine.canTransition("REPAIR", "PENDING_ASSIGNMENT", "CANCELLED", "NORMAL_USER", true));
        assertFalse(WorkOrderStatusMachine.canTransition("INSPECTION_EXCEPTION", "PENDING_ASSIGNMENT", "CANCELLED", "NORMAL_USER", true));
        assertFalse(WorkOrderStatusMachine.canTransition("REPAIR", "ASSIGNED", "CANCELLED", "NORMAL_USER", true));
    }

    @Test
    void terminalWorkOrderCannotBeReopened() {
        assertFalse(WorkOrderStatusMachine.canTransition("REPAIR", "CLOSED", "PROCESSING", "MANAGER", false));
        assertFalse(WorkOrderStatusMachine.canTransition("REPAIR", "CANCELLED", "ASSIGNED", "MANAGER", false));
    }
}
