package com.example.modules.system.audit;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import java.util.Map;

@Mapper
public interface AuditOutboxMapper {
    @Insert("insert into audit_log (operator_user_id, business_type, business_id, action_code, before_data, after_data, action_params, action_result, request_id, ip) values (#{operatorUserId}, #{businessType}, #{businessId}, #{actionCode}, #{beforeData}, #{afterData}, #{actionParams}, #{actionResult}, #{requestId}, #{ip})")
    int insertAudit(Map<String, Object> data);
    @Insert("insert ignore into outbox_event (event_key, aggregate_type, aggregate_id, event_type, payload) values (#{eventKey}, #{aggregateType}, #{aggregateId}, #{eventType}, #{payload})")
    int insertOutbox(Map<String, Object> data);
}
