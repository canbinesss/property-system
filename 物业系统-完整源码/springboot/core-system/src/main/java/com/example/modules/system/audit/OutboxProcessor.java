package com.example.modules.system.audit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class OutboxProcessor {
    private final OutboxEventMapper events;
    private final NotificationMapper notifications;
    private final NotificationRoutingService routing;
    private final ObjectMapper objectMapper;
    public OutboxProcessor(OutboxEventMapper events, NotificationMapper notifications) { this(events, notifications, null, new ObjectMapper()); }
    @Autowired
    public OutboxProcessor(OutboxEventMapper events, NotificationMapper notifications, NotificationRoutingService routing, ObjectMapper objectMapper) { this.events = events; this.notifications = notifications; this.routing = routing; this.objectMapper = objectMapper; }

    @Scheduled(fixedDelay = 3000)
    public void processPendingNotifications() { processBatch(100); }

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
                Map<String,Object> payload;
                try { payload = objectMapper.readValue(String.valueOf(event.get("payload")), Map.class); }
                catch (Exception ignored) { payload = java.util.Collections.emptyMap(); }
                notification.put("title", notificationTitle(String.valueOf(event.get("event_type"))));
                notification.put("content", String.valueOf(payload.getOrDefault("message", event.get("payload"))));
                if (notifications.insert(notification) != 1) throw new IllegalStateException("notification insert failed");
                java.util.List<Long> recipients = new java.util.ArrayList<>(); Object raw = payload.get("recipientUserIds");
                if (raw instanceof java.util.Collection<?> collection) for (Object value : collection) if (value instanceof Number number) recipients.add(number.longValue());
                for (Long recipient : recipients) notifications.insertRecipient(java.util.Map.of("notificationId", notification.get("notificationId"), "userId", recipient, "channel", "IN_APP"));
                events.markSent(id); processed++;
            } catch (Exception ex) {
                int retry = ((Number) event.getOrDefault("retry_count", 0)).intValue() + 1;
                events.markFailed(id, retry >= 3 ? "FAILED" : "PENDING", ex.getMessage());
            }
        }
        return processed;
    }

    private String notificationTitle(String eventType) {
        return eventType != null && eventType.startsWith("WORK_ORDER") ? "报修进度通知" : eventType;
    }
}
