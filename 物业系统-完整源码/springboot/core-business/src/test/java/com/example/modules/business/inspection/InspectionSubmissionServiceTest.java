package com.example.modules.business.inspection;

import com.example.entity.inspection.InspectionTask;
import com.example.exception.CustomException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InspectionSubmissionServiceTest {
    @Test
    void resolvesAbnormalSubmissionForAssignee() {
        InspectionTask task = task();
        InspectionSubmissionService service = new InspectionSubmissionService();
        assertEquals(InspectionTaskRules.ABNORMAL_COMPLETED,
                service.validateAndResolveStatus(task, 7L, LocalDateTime.of(2026, 8, 25, 9, 0),
                        List.of("NORMAL", "FAIL")));
    }

    @Test
    void rejectsNonAssignee() {
        assertThrows(CustomException.class, () -> new InspectionSubmissionService()
                .validateAndResolveStatus(task(), 8L, LocalDateTime.now(), List.of("NORMAL")));
    }

    private InspectionTask task() {
        InspectionTask task = new InspectionTask();
        task.setTaskId(1L); task.setAssigneeUserId(7L);
        task.setDeadlineAt(LocalDateTime.of(2026, 8, 25, 18, 0));
        return task;
    }
}
