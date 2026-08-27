package com.example.modules.business.workorder;

import com.example.entity.workorder.WorkOrder;
import com.example.entity.workorder.WorkOrderException;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface WorkOrderMapper {
    @Insert("insert into work_order (work_order_no, source_type, title, summary, priority, status, reporter_user_id, discovered_by_user_id) values (#{workOrderNo}, #{sourceType}, #{title}, #{summary}, #{priority}, #{status}, #{reporterUserId}, #{discoveredByUserId})")
    @Options(useGeneratedKeys = true, keyProperty = "workOrderId", keyColumn = "work_order_id")
    int insert(WorkOrder order);

    @Update("update work_order set title = #{title}, summary = #{summary}, priority = #{priority}, " +
            "updated_at = now(), version = version + 1 where work_order_id = #{workOrderId} " +
            "and reporter_user_id = #{reporterUserId} and deleted = 0 and version = #{version}")
    int updateRepair(WorkOrder order);

    @Insert("insert into work_order_exception (work_order_id, inspection_task_id, inspection_task_item_id, discovered_by_user_id, severity, abnormal_description, temporary_measure, responsible_department, deadline_at) values (#{workOrderId}, #{inspectionTaskId}, #{inspectionTaskItemId}, #{discoveredByUserId}, #{severity}, #{abnormalDescription}, #{temporaryMeasure}, #{responsibleDepartment}, #{deadlineAt})")
    int insertException(WorkOrderException exception);

    @Select("select * from work_order where work_order_id = #{id} and deleted = 0")
    WorkOrder selectById(Long id);

    @Update("update work_order set current_assignee_user_id = #{assigneeId}, status = 'ASSIGNED', version = version + 1 where work_order_id = #{id} and version = #{version} and deleted = 0")
    int assign(@Param("id") Long id, @Param("assigneeId") Long assigneeId, @Param("version") Long version);

    @Update("update work_order set current_assignee_user_id = #{workerId}, status = 'ACCEPTED', accepted_at = now(), " +
            "updated_at = now(), version = version + 1 where work_order_id = #{id} and status = 'PENDING_ASSIGNMENT' " +
            "and deleted = 0 and version = #{version}")
    int acceptPendingRepair(@Param("id") Long id, @Param("workerId") Long workerId, @Param("version") Long version);

    @Update("update work_order set current_assignee_user_id = #{assigneeId}, version = version + 1 where work_order_id = #{id} and version = #{version} and deleted = 0")
    int reassign(@Param("id") Long id, @Param("assigneeId") Long assigneeId, @Param("version") Long version);

    @Insert("insert into work_order_assignment_history (work_order_id, old_assignee_user_id, new_assignee_user_id, operated_by, reason, operated_at) values (#{workOrderId}, #{oldAssigneeUserId}, #{newAssigneeUserId}, #{operatedBy}, #{reason}, #{operatedAt})")
    int insertAssignmentHistory(com.example.entity.workorder.WorkOrderAssignmentHistory history);

    @Insert("insert into work_order_review (work_order_id, reviewer_user_id, result, comment, reviewed_at) values (#{workOrderId}, #{reviewerUserId}, #{result}, #{comment}, #{reviewedAt})")
    int insertReview(com.example.entity.workorder.WorkOrderReview review);

    @Select("select * from work_order_review where work_order_id = #{id} order by reviewed_at desc")
    java.util.List<com.example.entity.workorder.WorkOrderReview> selectReviews(Long id);
}
