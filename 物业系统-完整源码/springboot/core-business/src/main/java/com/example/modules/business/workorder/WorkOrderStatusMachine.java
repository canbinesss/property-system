package com.example.modules.business.workorder;

import java.util.Set;

/**
 * Centralized transition rules for repair and inspection-exception work orders.
 */
public final class WorkOrderStatusMachine {

    public static final String SOURCE_REPAIR = "REPAIR";
    public static final String SOURCE_INSPECTION_EXCEPTION = "INSPECTION_EXCEPTION";

    public static final String PENDING_ASSIGNMENT = "PENDING_ASSIGNMENT";
    public static final String ASSIGNED = "ASSIGNED";
    public static final String ACCEPTED = "ACCEPTED";
    public static final String PROCESSING = "PROCESSING";
    public static final String PENDING_REVIEW = "PENDING_REVIEW";
    public static final String REJECTED = "REJECTED";
    public static final String CLOSED = "CLOSED";
    public static final String CANCELLED = "CANCELLED";

    public static final String ROLE_MANAGER = "MANAGER";
    public static final String ROLE_WORKER = "INSPECTION_REPAIR_WORKER";
    public static final String ROLE_USER = "NORMAL_USER";

    private WorkOrderStatusMachine() {
    }

    public static boolean canTransition(String sourceType, String current, String target,
                                        String actorRole, boolean actorIsReporter) {
        if (sourceType == null || current == null || target == null || actorRole == null) return false;
        if (CLOSED.equals(current) || CANCELLED.equals(current)) return false;

        if (PENDING_ASSIGNMENT.equals(current) && ASSIGNED.equals(target)) {
            return isManager(actorRole);
        }
        if (ASSIGNED.equals(current) && ACCEPTED.equals(target)) {
            return ROLE_WORKER.equals(actorRole);
        }
        if (ACCEPTED.equals(current) && PROCESSING.equals(target)) {
            return ROLE_WORKER.equals(actorRole);
        }
        if (PROCESSING.equals(current) && PENDING_REVIEW.equals(target)) {
            return ROLE_WORKER.equals(actorRole);
        }
        if (PENDING_REVIEW.equals(current) && CLOSED.equals(target)) {
            return isManager(actorRole);
        }
        if (PENDING_REVIEW.equals(current) && REJECTED.equals(target)) {
            return isManager(actorRole);
        }
        if (REJECTED.equals(current) && PROCESSING.equals(target)) {
            return ROLE_WORKER.equals(actorRole);
        }
        return SOURCE_REPAIR.equals(sourceType)
                && PENDING_ASSIGNMENT.equals(current)
                && CANCELLED.equals(target)
                && ROLE_USER.equals(actorRole)
                && actorIsReporter;
    }

    public static void requireTransition(String sourceType, String current, String target,
                                         String actorRole, boolean actorIsReporter) {
        if (!canTransition(sourceType, current, target, actorRole, actorIsReporter)) {
            throw new IllegalStateException("Invalid work-order transition: " + current + " -> " + target);
        }
    }

    public static Set<String> terminalStates() {
        return Set.of(CLOSED, CANCELLED);
    }

    private static boolean isManager(String role) {
        return ROLE_MANAGER.equals(role) || "ADMIN".equals(role) || "SUPER_ADMIN".equals(role)
                || "OPERATOR".equals(role) || "PROPERTY_MANAGER".equals(role) || "ENGINEERING_MANAGER".equals(role);
    }
}
