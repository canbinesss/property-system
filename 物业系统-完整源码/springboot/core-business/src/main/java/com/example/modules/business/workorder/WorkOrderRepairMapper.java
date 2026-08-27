package com.example.modules.business.workorder;

import com.example.entity.workorder.WorkOrderRepair;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WorkOrderRepairMapper {
    @Insert("insert into work_order_repair (work_order_id, category_id, fault_description, location, contact_phone, appointment_time, is_urgent) " +
            "values (#{workOrderId}, #{categoryId}, #{faultDescription}, #{location}, #{contactPhone}, #{appointmentTime}, #{isUrgent})")
    int insert(WorkOrderRepair repair);
}
