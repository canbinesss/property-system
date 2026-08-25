package com.example.modules.system.audit;

import org.junit.jupiter.api.Test;
import java.util.Map;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OutboxProcessorTest {
    @Test
    void processesClaimedEventAndMarksSent() {
        OutboxEventMapper events = mock(OutboxEventMapper.class); NotificationMapper notices = mock(NotificationMapper.class);
        when(events.selectPending(10)).thenReturn(List.of(Map.of("event_id", 1L, "event_key", "K", "event_type", "CREATED", "aggregate_type", "WORK_ORDER", "aggregate_id", 2L, "payload", "{}", "retry_count", 0)));
        when(events.claim(1L)).thenReturn(1); when(notices.insert(any())).thenReturn(1); when(events.markSent(1L)).thenReturn(1);
        assertEquals(1, new OutboxProcessor(events, notices).processBatch(10)); verify(events).markSent(1L);
    }
}
