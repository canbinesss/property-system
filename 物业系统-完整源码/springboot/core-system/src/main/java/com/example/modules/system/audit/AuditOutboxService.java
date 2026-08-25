package com.example.modules.system.audit;

import com.example.exception.CustomException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuditOutboxService {
    private final AuditOutboxMapper mapper;
    public AuditOutboxService(AuditOutboxMapper mapper) { this.mapper = mapper; }

    @Transactional
    public void recordAndPublish(Long operatorUserId, String businessType, Long businessId, String actionCode,
                                 String beforeData, String afterData, String eventType, String payload) {
        Map<String, Object> audit = new HashMap<>(); audit.put("operatorUserId", operatorUserId); audit.put("businessType", businessType); audit.put("businessId", businessId); audit.put("actionCode", actionCode); audit.put("beforeData", beforeData); audit.put("afterData", afterData); audit.put("actionResult", "SUCCESS");
        if (mapper.insertAudit(audit) != 1) throw new CustomException("500", "审计记录保存失败");
        Map<String, Object> event = new HashMap<>(); String key = businessType + ":" + businessId + ":" + eventType;
        event.put("eventKey", key); event.put("aggregateType", businessType); event.put("aggregateId", businessId); event.put("eventType", eventType); event.put("payload", payload == null ? "{}" : payload);
        mapper.insertOutbox(event);
    }
}
