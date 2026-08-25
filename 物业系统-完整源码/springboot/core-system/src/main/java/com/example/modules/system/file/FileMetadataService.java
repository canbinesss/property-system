package com.example.modules.system.file;

import com.example.exception.CustomException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.Map;

@Service
public class FileMetadataService {
    private final FileMetadataMapper mapper;
    public FileMetadataService(FileMetadataMapper mapper) { this.mapper = mapper; }

    @Transactional
    public Long register(String storageKey, String originalName, String contentType, long fileSize,
                         Long uploaderUserId, String businessType, Long businessId, String fileRole) {
        if (storageKey == null || storageKey.isBlank() || uploaderUserId == null) throw new CustomException("400", "文件元数据不完整");
        Map<String, Object> object = new HashMap<>(); object.put("storageKey", storageKey); object.put("originalName", originalName);
        object.put("contentType", contentType); object.put("fileSize", fileSize); object.put("uploaderUserId", uploaderUserId);
        object.put("watermarkStatus", "NOT_REQUIRED"); object.put("accessScope", "BUSINESS");
        if (mapper.insertObject(object) != 1) throw new CustomException("500", "文件元数据保存失败");
        if (businessType != null && businessId != null) {
            Map<String, Object> link = new HashMap<>(); link.put("fileId", object.get("fileId")); link.put("businessType", businessType); link.put("businessId", businessId); link.put("fileRole", fileRole);
            if (mapper.insertLink(link) != 1) throw new CustomException("500", "业务附件关联失败");
        }
        return ((Number) object.get("fileId")).longValue();
    }
}
