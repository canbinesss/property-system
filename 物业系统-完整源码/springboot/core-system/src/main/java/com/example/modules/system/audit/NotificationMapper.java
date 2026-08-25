package com.example.modules.system.audit;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import java.util.Map;
import java.util.List;

@Mapper
public interface NotificationMapper {
    @Insert("insert ignore into notification (event_key, event_type, business_type, business_id, title, content) values (#{eventKey}, #{eventType}, #{businessType}, #{businessId}, #{title}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "notificationId", keyColumn = "notification_id")
    int insert(Map<String,Object> data);

    @Insert("insert ignore into notification_recipient (notification_id, user_id, channel) values (#{notificationId}, #{userId}, #{channel})")
    int insertRecipient(Map<String,Object> data);
    @org.apache.ibatis.annotations.Select("select n.notification_id as notificationId, n.event_type as eventType, n.business_type as businessType, n.business_id as businessId, n.title, n.content, n.created_at as createdAt, nr.read_status as readStatus from notification n join notification_recipient nr on nr.notification_id = n.notification_id where nr.user_id = #{userId} order by n.created_at desc limit #{limit}")
    List<Map<String,Object>> selectForUser(@org.apache.ibatis.annotations.Param("userId") Long userId, @org.apache.ibatis.annotations.Param("limit") int limit);
    @org.apache.ibatis.annotations.Update("update notification_recipient set read_status = 1, read_at = NOW() where notification_id = #{notificationId} and user_id = #{userId} and read_status = 0")
    int markRead(@org.apache.ibatis.annotations.Param("notificationId") Long notificationId, @org.apache.ibatis.annotations.Param("userId") Long userId);
    @org.apache.ibatis.annotations.Update("update notification_recipient set read_status = 1, read_at = NOW() where user_id = #{userId} and read_status = 0")
    int markAllRead(@org.apache.ibatis.annotations.Param("userId") Long userId);
}
