package com.example.modules.system.audit;

import org.springframework.stereotype.Service;
import java.util.Collection;

@Service
public class NotificationRoutingService {
    private final NotificationService notificationService;
    public NotificationRoutingService(NotificationService notificationService) { this.notificationService = notificationService; }

    public void route(Long notificationId, String eventType, Long reporterUserId,
                      Long assigneeUserId, Long discoveredByUserId, Collection<Long> managers) {
        if (notificationId == null || eventType == null) return;
        if ("WORK_ORDER_CREATED".equals(eventType) || "WORK_ORDER_STATUS_CHANGED".equals(eventType)) {
            add(notificationId, assigneeUserId);
            add(notificationId, reporterUserId);
        }
        if ("INSPECTION_EXCEPTION".equals(eventType)) add(notificationId, discoveredByUserId);
        if (managers != null && ("WORK_ORDER_CREATED".equals(eventType) || "INSPECTION_EXCEPTION".equals(eventType))) {
            for (Long manager : managers) add(notificationId, manager);
        }
    }
    private void add(Long notificationId, Long userId) { if (userId != null) notificationService.addRecipient(notificationId, userId, "IN_APP"); }
}
