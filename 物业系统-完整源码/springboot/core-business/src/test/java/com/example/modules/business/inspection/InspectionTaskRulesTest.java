package com.example.modules.business.inspection;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InspectionTaskRulesTest {
    private final LocalDateTime deadline = LocalDateTime.of(2026, 8, 24, 12, 0);

    @Test
    void deadlineWithoutSubmissionBecomesMissed() {
        assertEquals(InspectionTaskRules.MISSED,
                InspectionTaskRules.statusBeforeSubmission(deadline.plusMinutes(1), deadline));
    }

    @Test
    void onTimeAllNormalBecomesCompleted() {
        assertEquals(InspectionTaskRules.COMPLETED,
                InspectionTaskRules.statusOnSubmission(deadline.minusMinutes(1), deadline,
                        List.of("NORMAL", "NOT_APPLICABLE")));
    }

    @Test
    void onTimeAbnormalBecomesAbnormalCompleted() {
        assertEquals(InspectionTaskRules.ABNORMAL_COMPLETED,
                InspectionTaskRules.statusOnSubmission(deadline.minusMinutes(1), deadline,
                        List.of("NORMAL", "NEEDS_REPAIR")));
    }

    @Test
    void lateSubmissionBecomesOverdueEvenWhenNormal() {
        assertEquals(InspectionTaskRules.OVERDUE,
                InspectionTaskRules.statusOnSubmission(deadline.plusMinutes(1), deadline,
                        List.of("NORMAL")));
    }
}
