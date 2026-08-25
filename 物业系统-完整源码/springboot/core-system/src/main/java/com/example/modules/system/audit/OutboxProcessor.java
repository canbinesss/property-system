package com.example.modules.system.audit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

@Service
public class OutboxProcessor {
    private final OutboxEventMapper events;
    private final NotificationMapper notifications;
    public OutboxProcessor(OutboxEventMapper events, NotificationMapper notifications) { this.events = events; this.notifications = notifications; }

    @Transactional
    public int processBatch(int limit) {
        int processed = 0;
        List<Map<String,Object>> pending = events.selectPending(Math.max(1, Math.min(limit, 100)));
        for (Map<String,Object> event : pending) {
            Long id = ((Number) event.get("event_id")).longValue();
            if (events.claim(id) != 1) continue;
            try {
                Map<String,Object> notification = new java.util.HashMap<>();
                notification.put("eventKey", event.get("event_key")); notification.put("eventType", event.get("event_type"));
                notification.put("businessType", event.get("aggregate_type")); notification.put("businessId", event.get("aggregate_id"));
                notification.put("title", event.get("event_type")); notification.put("content", event.get("payload"));
                if (notifications.insert(notification) != 1) throw new IllegalStateException("notification insert failed");
                events.markSent(id); processed++;
            } catch (Exception ex) {
                int retry = ((Number) event.getOrDefault("retry_count", 0)).intValue() + 1;
                events.markFailed(id, retry >= 3 ? "FAILED" : "PENDING", ex.getMessage());
            }
        }
        return processed;
    }
}
