package com.example.modules.system.audit;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuditOutboxServiceTest {
    @Test
    void recordsAuditAndIdempotentOutbox() {
        AuditOutboxMapper mapper = mock(AuditOutboxMapper.class); when(mapper.insertAudit(any())).thenReturn(1);
        new AuditOutboxService(mapper).recordAndPublish(7L, "WORK_ORDER", 8L, "CREATE", null, "{}", "CREATED", "{}");
        verify(mapper).insertAudit(any()); verify(mapper).insertOutbox(any());
    }
}
