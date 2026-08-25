package com.example.modules.system.file;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import java.util.Map;
import java.util.List;

@Mapper
public interface FileMetadataMapper {
    @Insert("insert into file_object (storage_key, original_name, content_type, file_size, content_hash, uploader_user_id, watermark_status, access_scope) values (#{storageKey}, #{originalName}, #{contentType}, #{fileSize}, #{contentHash}, #{uploaderUserId}, #{watermarkStatus}, #{accessScope})")
    @Options(useGeneratedKeys = true, keyProperty = "fileId", keyColumn = "file_id")
    int insertObject(Map<String, Object> data);
    @Insert("insert into business_file (file_id, business_type, business_id, file_role) values (#{fileId}, #{businessType}, #{businessId}, #{fileRole})")
    int insertLink(Map<String, Object> data);

    @org.apache.ibatis.annotations.Select("select file_id, uploader_user_id, access_scope from file_object where file_id = #{fileId} and deleted = 0")
    Map<String, Object> selectObject(Long fileId);

    @org.apache.ibatis.annotations.Select("select count(*) from business_file where file_id = #{fileId} and business_type = #{businessType} and business_id = #{businessId} and deleted = 0")
    int countBusinessLink(Map<String, Object> data);

    @org.apache.ibatis.annotations.Update("update file_object set deleted = 1, deleted_at = NOW(), deleted_by = #{operatorId}, version = version + 1 where file_id = #{fileId} and deleted = 0")
    int logicalDelete(Map<String, Object> data);
}
