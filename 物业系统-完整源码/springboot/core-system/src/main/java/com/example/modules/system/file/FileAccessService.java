package com.example.modules.system.file;

import com.example.exception.CustomException;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class FileAccessService {
    private final FileMetadataMapper mapper;
    public FileAccessService(FileMetadataMapper mapper) { this.mapper = mapper; }

    public String authorize(Long fileId, Long userId, String businessType, Long businessId) {
        Map<String, Object> file = mapper.selectObject(fileId);
        if (file == null) throw new CustomException("404", "文件不存在");
        Long uploader = ((Number) file.get("uploader_user_id")).longValue();
        String scope = String.valueOf(file.get("access_scope"));
        if (!"PUBLIC".equals(scope) && !uploader.equals(userId)) {
            Map<String, Object> link = new HashMap<>(); link.put("fileId", fileId); link.put("businessType", businessType); link.put("businessId", businessId);
            if (mapper.countBusinessLink(link) == 0) throw new CustomException("403", "无权访问该文件");
        }
        return String.valueOf(fileId);
    }

    public void delete(Long fileId, Long operatorId) {
        Map<String, Object> data = new HashMap<>(); data.put("fileId", fileId); data.put("operatorId", operatorId);
        if (mapper.logicalDelete(data) != 1) throw new CustomException("404", "文件不存在或已删除");
    }
}
