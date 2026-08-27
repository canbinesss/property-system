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
import org.apache.ibatis.annotations.Param;
import com.example.entity.inspection.InspectionPoint;
import java.util.List;
import java.util.Map;

@Mapper
public interface InspectionTaskMapper {
    @Select("select * from inspection_task where assignee_user_id = #{userId} and deleted = 0 order by plan_date desc, task_id desc")
    List<InspectionTask> selectByAssignee(Long userId);
    @Select("select * from inspection_task where deleted = 0 order by plan_date desc, task_id desc")
    List<InspectionTask> selectAll();

    @Select("select point_id as pointId, point_code as code, point_name as name, point_type as type, area, floor, detail_address as detailAddress, enabled, version from inspection_point where deleted = 0 order by point_code")
    List<Map<String, Object>> selectPoints();

    @Insert("insert into inspection_point (point_code, point_name, point_type, area, floor, detail_address, enabled) values (#{pointCode}, #{pointName}, #{pointType}, #{area}, #{floor}, #{detailAddress}, 1)")
    @Options(useGeneratedKeys = true, keyProperty = "pointId", keyColumn = "point_id")
    int insertPoint(InspectionPoint point);

    @Update("update inspection_point set point_code = #{pointCode}, point_name = #{pointName}, point_type = #{pointType}, area = #{area}, floor = #{floor}, detail_address = #{detailAddress}, version = version + 1 where point_id = #{pointId} and deleted = 0 and version = #{version}")
    int updatePoint(InspectionPoint point);

    @Update("update inspection_point set enabled = #{enabled}, version = version + 1 where point_id = #{pointId} and deleted = 0 and version = #{version}")
    int updatePointEnabled(@Param("pointId") Long pointId, @Param("enabled") Boolean enabled, @Param("version") Long version);

    @Select("select plan_id as planId, plan_code as planCode, plan_name as planName, route_id as routeId, assignee_user_id as assigneeUserId, cycle_type as cycleType, cycle_rule as cycleRule, shift_code as shiftCode, planned_start_time as plannedStartTime, deadline_time as deadlineTime, enabled from inspection_plan where deleted = 0 order by plan_name")
    List<Map<String, Object>> selectPlans();

    @Select("select t.template_id as templateId, t.template_code as templateCode, t.template_name as templateName, t.point_type as pointType, t.enabled, count(i.template_item_id) as itemCount from inspection_template t left join inspection_template_item i on i.template_id = t.template_id and i.deleted = 0 where t.deleted = 0 group by t.template_id order by t.template_name")
    List<Map<String, Object>> selectTemplates();

    @Select("select s.submission_id as submissionId, t.task_code as taskCode, t.task_name as taskName, t.point_id as pointId, s.submitted_by as submittedBy, s.submitted_at as submittedAt, s.task_status as status, s.submission_status as submissionStatus, s.remark, sum(case when r.result_code in ('ABNORMAL','NG','FAIL') then 1 else 0 end) as abnormalCount from inspection_task_submission s join inspection_task t on t.task_id = s.task_id left join inspection_task_item_result r on r.submission_id = s.submission_id where s.submission_status = 'SUBMITTED' group by s.submission_id order by s.submitted_at desc")
    List<Map<String, Object>> selectRecords();

    @Select("SELECT t.status AS name, COUNT(*) AS value FROM inspection_task t WHERE t.deleted = 0 GROUP BY t.status ORDER BY value DESC")
    List<Map<String, Object>> analyticsStatus();
    @Select("SELECT COUNT(DISTINCT t.point_id) AS covered, (SELECT COUNT(*) FROM inspection_point WHERE deleted = 0 AND enabled = 1) AS total FROM inspection_task t WHERE t.deleted = 0")
    Map<String, Object> analyticsCoverage();
    @Select("SELECT p.point_name AS name, COUNT(t.task_id) AS tasks, SUM(CASE WHEN r.result_code IN ('ABNORMAL','NG','FAIL') THEN 1 ELSE 0 END) AS abnormal FROM inspection_task t JOIN inspection_point p ON p.point_id = t.point_id LEFT JOIN inspection_task_submission s ON s.submission_id = t.current_submission_id AND s.submission_status = 'SUBMITTED' LEFT JOIN inspection_task_item_result r ON r.submission_id = s.submission_id WHERE t.deleted = 0 GROUP BY p.point_id, p.point_name ORDER BY tasks DESC")
    List<Map<String, Object>> analyticsPoints();
    @Select("SELECT t.assignee_user_id AS userId, COUNT(*) AS tasks, SUM(CASE WHEN t.status IN ('COMPLETED','COMPLETED_LATE','已完成') THEN 1 ELSE 0 END) AS completed FROM inspection_task t WHERE t.deleted = 0 GROUP BY t.assignee_user_id ORDER BY tasks DESC")
    List<Map<String, Object>> analyticsPeople();
    @Select("select * from inspection_task_item where task_id = #{taskId} and deleted = 0 order by item_order, task_item_id")
    List<com.example.entity.inspection.InspectionTaskItem> selectItems(Long taskId);
    @Select("select * from inspection_task where task_id = #{taskId} and deleted = 0")
    InspectionTask selectById(Long taskId);

    @Select("select coalesce(max(submission_no), 0) + 1 from inspection_task_submission where task_id = #{taskId}")
    int nextSubmissionNo(Long taskId);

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
