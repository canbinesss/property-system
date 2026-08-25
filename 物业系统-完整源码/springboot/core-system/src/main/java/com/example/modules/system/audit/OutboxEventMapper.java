package com.example.modules.system.audit;

import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface OutboxEventMapper {
    @Select("select * from outbox_event where status = 'PENDING' and (next_retry_at is null or next_retry_at <= NOW()) order by event_id limit #{limit}")
    List<Map<String,Object>> selectPending(int limit);
    @Update("update outbox_event set status = 'SENT', processed_at = NOW() where event_id = #{eventId} and status = 'PROCESSING'")
    int markSent(Long eventId);
    @Update("update outbox_event set status = #{status}, retry_count = retry_count + 1, last_error = #{error}, next_retry_at = DATE_ADD(NOW(), INTERVAL 1 MINUTE) where event_id = #{eventId}")
    int markFailed(@Param("eventId") Long eventId, @Param("status") String status, @Param("error") String error);
    @Update("update outbox_event set status = 'PROCESSING' where event_id = #{eventId} and status = 'PENDING'")
    int claim(Long eventId);
}
