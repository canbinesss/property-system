package com.example.modules.business.workorder;

import com.example.entity.workorder.WorkOrder;
import com.example.entity.workorder.WorkOrderStatusHistory;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface WorkOrderStatusHistoryMapper {
    @Select("select * from work_order where work_order_id = #{id} and deleted = 0")
    WorkOrder selectById(Long id);
    @Update("update work_order set status = #{status}, version = version + 1 where work_order_id = #{workOrderId} and version = #{version} and deleted = 0")
    int updateStatus(WorkOrder order);
    @Insert("insert into work_order_status_history (work_order_id, old_status, new_status, operated_by, operated_at, comment) values (#{workOrderId}, #{oldStatus}, #{newStatus}, #{operatedBy}, #{operatedAt}, #{comment})")
    int insertHistory(WorkOrderStatusHistory history);
}
