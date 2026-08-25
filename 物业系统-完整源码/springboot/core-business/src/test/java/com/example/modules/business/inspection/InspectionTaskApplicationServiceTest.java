package com.example.modules.business.inspection;

import com.example.entity.inspection.InspectionTask;
import com.example.entity.inspection.InspectionTaskSubmission;
import com.example.entity.inspection.InspectionTaskItemResult;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class InspectionTaskApplicationServiceTest {
    @Test
    void submitPersistsSubmissionAndUpdatesTask() {
        InspectionTaskMapper mapper = mock(InspectionTaskMapper.class);
        InspectionTask task = new InspectionTask(); task.setTaskId(1L); task.setAssigneeUserId(7L);
        task.setDeadlineAt(LocalDateTime.of(2026, 8, 25, 18, 0)); task.setVersion(0L);
        when(mapper.selectById(1L)).thenReturn(task);
        when(mapper.insertSubmission(any())).thenAnswer(inv -> { ((InspectionTaskSubmission) inv.getArgument(0)).setSubmissionId(9L); return 1; });
        when(mapper.updateCurrentSubmission(any())).thenReturn(1);
        InspectionTaskSubmission result = new InspectionTaskApplicationService(mapper, new InspectionSubmissionService(), mock(InspectionExceptionWorkOrderService.class))
                .submit(1L, 7L, LocalDateTime.of(2026, 8, 25, 9, 0), 1, null, List.of("NORMAL"));
        assertEquals(9L, result.getSubmissionId());
        assertEquals(InspectionTaskRules.COMPLETED, result.getTaskStatus());
        verify(mapper).updateCurrentSubmission(task);
    }

    @Test
    void submitPersistsItemSnapshotsWithSubmissionId() {
        InspectionTaskMapper mapper = mock(InspectionTaskMapper.class);
        InspectionTask task = new InspectionTask(); task.setTaskId(1L); task.setAssigneeUserId(7L);
        task.setDeadlineAt(LocalDateTime.of(2026, 8, 25, 18, 0)); task.setVersion(0L);
        when(mapper.selectById(1L)).thenReturn(task);
        when(mapper.insertSubmission(any())).thenAnswer(inv -> { ((InspectionTaskSubmission) inv.getArgument(0)).setSubmissionId(9L); return 1; });
        when(mapper.insertItemResult(any())).thenReturn(1);
        when(mapper.updateCurrentSubmission(any())).thenReturn(1);
        InspectionTaskItemResult item = new InspectionTaskItemResult(); item.setTaskItemId(11L); item.setResultCode("FAIL");
        new InspectionTaskApplicationService(mapper, new InspectionSubmissionService(), mock(InspectionExceptionWorkOrderService.class)).submit(1L, 7L,
                LocalDateTime.of(2026, 8, 25, 9, 0), 1, null, List.of("FAIL"), List.of(item));
        assertEquals(9L, item.getSubmissionId());
        verify(mapper).insertItemResult(item);
    }

    @Test
    void withdrawsCurrentSubmissionBeforeDeadline() {
        InspectionTaskMapper mapper = mock(InspectionTaskMapper.class);
        InspectionTask task = new InspectionTask(); task.setTaskId(1L); task.setAssigneeUserId(7L);
        task.setDeadlineAt(LocalDateTime.of(2026, 8, 25, 18, 0)); task.setVersion(0L);
        task.setStatus(InspectionTaskRules.COMPLETED); task.setCurrentSubmissionId(9L);
        when(mapper.selectById(1L)).thenReturn(task);
        when(mapper.withdrawSubmission(9L)).thenReturn(1);
        when(mapper.updateCurrentSubmission(task)).thenReturn(1);
        new InspectionTaskApplicationService(mapper, new InspectionSubmissionService(), mock(InspectionExceptionWorkOrderService.class))
                .withdraw(1L, 7L, LocalDateTime.of(2026, 8, 25, 10, 0));
        assertEquals(InspectionTaskRules.NOT_STARTED, task.getStatus());
        verify(mapper).withdrawSubmission(9L);
    }

    @Test
    void transfersTaskAndWritesHistory() {
        InspectionTaskMapper mapper = mock(InspectionTaskMapper.class);
        InspectionTask task = new InspectionTask(); task.setTaskId(1L); task.setAssigneeUserId(7L); task.setVersion(0L);
        when(mapper.selectById(1L)).thenReturn(task); when(mapper.updateAssignee(task)).thenReturn(1);
        when(mapper.insertAssignmentHistory(any())).thenReturn(1);
        new InspectionTaskApplicationService(mapper, new InspectionSubmissionService(), mock(InspectionExceptionWorkOrderService.class))
                .transfer(1L, 8L, 9L, "MANAGER", "轮班", LocalDateTime.of(2026, 8, 25, 10, 0));
        assertEquals(8L, task.getAssigneeUserId());
        verify(mapper).insertAssignmentHistory(any());
    }
}
