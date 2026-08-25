package com.example.modules.business.inspection;

import com.example.entity.inspection.InspectionTask;
import com.example.entity.inspection.InspectionTaskSubmission;
import com.example.entity.inspection.InspectionTaskItemResult;
import com.example.entity.inspection.InspectionTaskAssignmentHistory;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

@Mapper
public interface InspectionTaskMapper {
    @Select("select * from inspection_task where assignee_user_id = #{userId} and deleted = 0 order by plan_date desc, task_id desc")
    List<InspectionTask> selectByAssignee(Long userId);
    @Select("select * from inspection_task where deleted = 0 order by plan_date desc, task_id desc")
    List<InspectionTask> selectAll();
    @Select("select * from inspection_task_item where task_id = #{taskId} and deleted = 0 order by item_order, task_item_id")
    List<com.example.entity.inspection.InspectionTaskItem> selectItems(Long taskId);
    @Select("select * from inspection_task where task_id = #{taskId} and deleted = 0")
    InspectionTask selectById(Long taskId);

    @Insert("""
            insert into inspection_task_submission
            (task_id, submission_no, submitted_by, submitted_at, submission_status, task_status, remark)
            values (#{taskId}, #{submissionNo}, #{submittedBy}, #{submittedAt}, #{submissionStatus}, #{taskStatus}, #{remark})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "submissionId", keyColumn = "submission_id")
    int insertSubmission(InspectionTaskSubmission submission);

    @Insert("""
            insert into inspection_task_item_result
            (submission_id, task_item_id, result_code, abnormal_description, severity,
             temporary_measure, responsible_department, deadline_at)
            values (#{submissionId}, #{taskItemId}, #{resultCode}, #{abnormalDescription}, #{severity},
                    #{temporaryMeasure}, #{responsibleDepartment}, #{deadlineAt})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "resultId", keyColumn = "result_id")
    int insertItemResult(InspectionTaskItemResult result);

    @Update("update inspection_task set current_submission_id = #{submissionId}, status = #{taskStatus}, version = version + 1 where task_id = #{taskId} and version = #{version} and deleted = 0")
    int updateCurrentSubmission(InspectionTask task);

    @Update("update inspection_task_submission set submission_status = 'WITHDRAWN' where submission_id = #{submissionId} and submission_status = 'SUBMITTED'")
    int withdrawSubmission(Long submissionId);

    @Insert("insert into inspection_task_assignment_history (task_id, old_assignee_user_id, new_assignee_user_id, operated_by, reason, operated_at) values (#{taskId}, #{oldAssigneeUserId}, #{newAssigneeUserId}, #{operatedBy}, #{reason}, #{operatedAt})")
    int insertAssignmentHistory(InspectionTaskAssignmentHistory history);

    @Update("update inspection_task set assignee_user_id = #{assigneeUserId}, version = version + 1 where task_id = #{taskId} and version = #{version} and deleted = 0")
    int updateAssignee(InspectionTask task);
}
