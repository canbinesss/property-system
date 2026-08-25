package com.example.modules.business.workorder;

import com.example.entity.workorder.WorkOrder;
import com.example.entity.workorder.WorkOrderException;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

@Mapper
public interface WorkOrderMapper {
    @Insert("insert into work_order (work_order_no, source_type, title, summary, priority, status, reporter_user_id, discovered_by_user_id) values (#{workOrderNo}, #{sourceType}, #{title}, #{summary}, #{priority}, #{status}, #{reporterUserId}, #{discoveredByUserId})")
    @Options(useGeneratedKeys = true, keyProperty = "workOrderId", keyColumn = "work_order_id")
    int insert(WorkOrder order);

    @Insert("insert into work_order_exception (work_order_id, inspection_task_id, inspection_task_item_id, discovered_by_user_id, severity, abnormal_description, temporary_measure, responsible_department, deadline_at) values (#{workOrderId}, #{inspectionTaskId}, #{inspectionTaskItemId}, #{discoveredByUserId}, #{severity}, #{abnormalDescription}, #{temporaryMeasure}, #{responsibleDepartment}, #{deadlineAt})")
    int insertException(WorkOrderException exception);
}
