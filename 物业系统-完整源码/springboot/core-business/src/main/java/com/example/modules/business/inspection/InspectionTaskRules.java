package com.example.modules.business.inspection;

import java.time.LocalDateTime;
import java.util.Collection;

/** Pure inspection-task rules shared by schedulers and APIs. */
public final class InspectionTaskRules {
    public static final String NOT_STARTED = "NOT_STARTED";
    public static final String COMPLETED = "COMPLETED";
    public static final String ABNORMAL_COMPLETED = "ABNORMAL_COMPLETED";
    public static final String OVERDUE = "OVERDUE";
    public static final String MISSED = "MISSED";

    public static final String NORMAL = "NORMAL";
    public static final String NOT_APPLICABLE = "NOT_APPLICABLE";

    private InspectionTaskRules() {
    }

    public static String statusBeforeSubmission(LocalDateTime now, LocalDateTime deadline) {
        return now.isAfter(deadline) ? MISSED : NOT_STARTED;
    }

    public static String statusOnSubmission(LocalDateTime submittedAt, LocalDateTime deadline,
                                             Collection<String> resultCodes) {
        if (submittedAt.isAfter(deadline)) return OVERDUE;
        boolean abnormal = resultCodes.stream().anyMatch(InspectionTaskRules::isAbnormal);
        return abnormal ? ABNORMAL_COMPLETED : COMPLETED;
    }

    public static boolean isAbnormal(String resultCode) {
        return resultCode != null && !NORMAL.equals(resultCode) && !NOT_APPLICABLE.equals(resultCode);
    }
}
