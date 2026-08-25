package com.example.modules.system.audit;

import com.example.exception.CustomException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class NotificationService {
    private final NotificationMapper mapper;
    public NotificationService(NotificationMapper mapper) { this.mapper = mapper; }
    public void addRecipient(Long notificationId, Long userId, String channel) {
        if (notificationId == null || userId == null) throw new CustomException("400", "通知接收人不能为空");
        Map<String,Object> data = new java.util.HashMap<>(); data.put("notificationId", notificationId); data.put("userId", userId); data.put("channel", channel == null ? "IN_APP" : channel);
        mapper.insertRecipient(data);
    }
    public List<Map<String,Object>> list(Long userId, int limit) { return mapper.selectForUser(userId, Math.max(1, Math.min(limit, 100))); }
    public void markRead(Long notificationId, Long userId) { if (mapper.markRead(notificationId, userId) != 1) throw new CustomException("404", "通知不存在或已读"); }
    public int markAllRead(Long userId) { return mapper.markAllRead(userId); }
}
