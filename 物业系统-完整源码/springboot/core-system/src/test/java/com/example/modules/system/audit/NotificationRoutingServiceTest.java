package com.example.modules.system.audit;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.mockito.Mockito.*;

class NotificationRoutingServiceTest {
    @Test
    void routesExceptionToDiscovererAndManagers() {
        NotificationService service = mock(NotificationService.class);
        new NotificationRoutingService(service).route(1L, "INSPECTION_EXCEPTION", null, null, 7L, List.of(8L, 9L));
        verify(service).addRecipient(1L, 7L, "IN_APP"); verify(service).addRecipient(1L, 8L, "IN_APP"); verify(service).addRecipient(1L, 9L, "IN_APP");
    }
}
