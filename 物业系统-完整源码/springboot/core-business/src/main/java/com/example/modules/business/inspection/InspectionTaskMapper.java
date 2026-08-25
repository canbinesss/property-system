package com.example.modules.business.inspection;

import com.example.entity.inspection.InspectionTask;
import com.example.entity.inspection.InspectionTaskSubmission;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface InspectionTaskMapper {
    @Select("select * from inspection_task where task_id = #{taskId} and deleted = 0")
    InspectionTask selectById(Long taskId);

    @Insert("""
            insert into inspection_task_submission
            (task_id, submission_no, submitted_by, submitted_at, submission_status, task_status, remark)
            values (#{taskId}, #{submissionNo}, #{submittedBy}, #{submittedAt}, #{submissionStatus}, #{taskStatus}, #{remark})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "submissionId", keyColumn = "submission_id")
    int insertSubmission(InspectionTaskSubmission submission);

    @Update("update inspection_task set current_submission_id = #{submissionId}, status = #{taskStatus}, version = version + 1 where task_id = #{taskId} and version = #{version} and deleted = 0")
    int updateCurrentSubmission(InspectionTask task);
}
