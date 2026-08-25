package com.example.modules.system.file;

import com.example.exception.CustomException;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class FileAccessServiceTest {
    @Test
    void rejectsUnrelatedBusinessUser() {
        FileMetadataMapper mapper = mock(FileMetadataMapper.class);
        when(mapper.selectObject(1L)).thenReturn(Map.of("file_id", 1L, "uploader_user_id", 7L, "access_scope", "BUSINESS"));
        when(mapper.countBusinessLink(any())).thenReturn(0);
        assertThrows(CustomException.class, () -> new FileAccessService(mapper).authorize(1L, 8L, "WORK_ORDER", 9L));
    }
}
