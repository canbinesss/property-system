package com.example.modules.system.audit;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import java.util.Map;

@Mapper
public interface NotificationMapper {
    @Insert("insert ignore into notification (event_key, event_type, business_type, business_id, title, content) values (#{eventKey}, #{eventType}, #{businessType}, #{businessId}, #{title}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "notificationId", keyColumn = "notification_id")
    int insert(Map<String,Object> data);
}
