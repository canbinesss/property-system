package com.example.modules.business.workorder;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface WorkOrderQueryMapper {
    @Select("select w.work_order_id as workOrderId, w.work_order_no as workOrderNo, w.status, w.priority, w.title, w.summary, w.current_assignee_user_id as currentAssigneeUserId, e.inspection_task_id as inspectionTaskId, e.inspection_task_item_id as inspectionTaskItemId, e.severity, e.abnormal_description as abnormalDescription, e.temporary_measure as temporaryMeasure, e.responsible_department as responsibleDepartment, e.deadline_at as deadlineAt, e.created_at as createdAt from work_order w join work_order_exception e on e.work_order_id = w.work_order_id and e.deleted = 0 where w.source_type = 'INSPECTION_EXCEPTION' and w.deleted = 0 order by w.created_at desc")
    List<Map<String, Object>> findInspectionExceptions();

    @Select("select w.work_order_id as workOrderId, w.work_order_no as workOrderNo, w.source_type as sourceType, " +
            "w.title, w.summary, w.priority, w.status, w.reporter_user_id as reporterUserId, " +
            "w.current_assignee_user_id as currentAssigneeUserId, r.category_id as categoryId, " +
            "c.category_name as categoryName, r.fault_description as faultDescription, r.location, " +
            "r.contact_phone as contactPhone, r.appointment_time as appointmentTime, r.appointment_time_range as appointmentTimeRange, w.created_at as createdAt " +
            "from work_order w left join work_order_repair r on r.work_order_id = w.work_order_id and r.deleted = 0 " +
            "left join repair_category c on c.category_id = r.category_id " +
            "where w.deleted = 0 and (#{status} is null or w.status = #{status}) " +
            "order by w.created_at desc limit #{offset}, #{limit}")
    List<Map<String, Object>> findAll(@Param("offset") int offset, @Param("limit") int limit,
                                      @Param("status") String status);

    @Select("select w.work_order_id as workOrderId, w.work_order_no as workOrderNo, w.source_type as sourceType, " +
            "w.title, w.summary, w.priority, w.status, w.reporter_user_id as reporterUserId, " +
            "w.current_assignee_user_id as currentAssigneeUserId, r.category_id as categoryId, " +
            "c.category_name as categoryName, r.fault_description as faultDescription, r.location, " +
            "r.contact_phone as contactPhone, r.appointment_time as appointmentTime, r.appointment_time_range as appointmentTimeRange, w.created_at as createdAt " +
            "from work_order w left join work_order_repair r on r.work_order_id = w.work_order_id and r.deleted = 0 " +
            "left join repair_category c on c.category_id = r.category_id " +
            "where w.work_order_id = #{id} and w.deleted = 0")
    Map<String, Object> findAdminById(@Param("id") Long id);
    @Select("select w.work_order_id as workOrderId, w.work_order_no as workOrderNo, w.source_type as sourceType, " +
            "w.title, w.summary, w.priority, w.status, w.reporter_user_id as reporterUserId, " +
            "r.category_id as categoryId, c.category_name as categoryName, r.location, r.contact_phone as contactPhone, r.appointment_time as appointmentTime, r.appointment_time_range as appointmentTimeRange, " +
            "w.created_at as createdAt, w.updated_at as updatedAt " +
            "from work_order w left join work_order_repair r on r.work_order_id = w.work_order_id and r.deleted = 0 left join repair_category c on c.category_id = r.category_id " +
            "where w.reporter_user_id = #{userId} and w.deleted = 0 " +
            "order by w.created_at desc limit #{offset}, #{limit}")
    List<Map<String, Object>> findMine(@Param("userId") Long userId, @Param("offset") int offset,
                                       @Param("limit") int limit);

    @Select("select w.work_order_id as workOrderId, w.work_order_no as workOrderNo, w.source_type as sourceType, " +
            "w.title, w.summary, w.priority, w.status, w.reporter_user_id as reporterUserId, " +
            "w.current_assignee_user_id as currentAssigneeUserId, r.category_id as categoryId, " +
            "c.category_name as categoryName, r.fault_description as faultDescription, r.location, " +
            "r.contact_phone as contactPhone, r.appointment_time as appointmentTime, r.appointment_time_range as appointmentTimeRange, w.created_at as createdAt " +
            "from work_order w left join work_order_repair r on r.work_order_id = w.work_order_id and r.deleted = 0 " +
            "left join repair_category c on c.category_id = r.category_id " +
            "where w.current_assignee_user_id = #{workerId} and w.deleted = 0 " +
            "and (#{status} is null or (#{status} = 'PROCESSING' and w.status in ('ACCEPTED', 'PROCESSING')) or w.status = #{status}) " +
            "order by w.updated_at desc, w.created_at desc limit #{offset}, #{limit}")
    List<Map<String, Object>> findAssignedToMe(@Param("workerId") Long workerId, @Param("offset") int offset,
                                                @Param("limit") int limit, @Param("status") String status);

    @Select("select w.work_order_id as workOrderId, w.work_order_no as workOrderNo, w.source_type as sourceType, " +
            "w.title, w.summary, w.priority, w.status, w.reporter_user_id as reporterUserId, " +
            "w.current_assignee_user_id as currentAssigneeUserId, r.category_id as categoryId, " +
            "c.category_name as categoryName, r.fault_description as faultDescription, r.location, r.contact_phone as contactPhone, r.appointment_time as appointmentTime, r.appointment_time_range as appointmentTimeRange, " +
            "r.is_urgent as urgent, r.evaluation_score as evaluationScore, r.evaluation_content as evaluationContent, " +
            "w.created_at as createdAt, w.updated_at as updatedAt " +
            "from work_order w left join work_order_repair r on r.work_order_id = w.work_order_id and r.deleted = 0 left join repair_category c on c.category_id = r.category_id " +
            "where w.work_order_id = #{id} and w.reporter_user_id = #{userId} and w.deleted = 0")
    Map<String, Object> findMineById(@Param("id") Long id, @Param("userId") Long userId);
}
