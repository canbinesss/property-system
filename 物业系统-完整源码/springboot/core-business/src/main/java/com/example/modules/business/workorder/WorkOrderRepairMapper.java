package com.example.modules.business.workorder;

import com.example.entity.workorder.WorkOrderRepair;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface WorkOrderRepairMapper {
    @Insert("insert into work_order_repair (work_order_id, category_id, fault_description, location, contact_phone, appointment_time, is_urgent) " +
            "values (#{workOrderId}, #{categoryId}, #{faultDescription}, #{location}, #{contactPhone}, #{appointmentTime}, #{isUrgent})")
    int insert(WorkOrderRepair repair);

    @Update("update work_order_repair set category_id = #{categoryId}, fault_description = #{faultDescription}, " +
            "location = #{location}, contact_phone = #{contactPhone}, appointment_time = #{appointmentTime}, " +
            "is_urgent = #{isUrgent}, updated_at = now() where work_order_id = #{workOrderId} and deleted = 0")
    int updateByWorkOrderId(WorkOrderRepair repair);
}
