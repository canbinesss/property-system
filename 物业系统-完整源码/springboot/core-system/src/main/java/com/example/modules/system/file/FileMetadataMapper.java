package com.example.modules.system.file;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import java.util.Map;

@Mapper
public interface FileMetadataMapper {
    @Insert("insert into file_object (storage_key, original_name, content_type, file_size, uploader_user_id, watermark_status, access_scope) values (#{storageKey}, #{originalName}, #{contentType}, #{fileSize}, #{uploaderUserId}, #{watermarkStatus}, #{accessScope})")
    @Options(useGeneratedKeys = true, keyProperty = "fileId", keyColumn = "file_id")
    int insertObject(Map<String, Object> data);
    @Insert("insert into business_file (file_id, business_type, business_id, file_role) values (#{fileId}, #{businessType}, #{businessId}, #{fileRole})")
    int insertLink(Map<String, Object> data);
}
