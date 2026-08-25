package com.example.modules.system.file;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FileMetadataServiceTest {
    @Test
    void registersObjectAndBusinessLinkInOneFlow() {
        FileMetadataMapper mapper = mock(FileMetadataMapper.class);
        when(mapper.insertObject(any())).thenAnswer(inv -> { ((Map<String,Object>) inv.getArgument(0)).put("fileId", 12L); return 1; });
        when(mapper.insertLink(any())).thenReturn(1);
        assertEquals(12L, new FileMetadataService(mapper).register("repair/a.jpg", "a.jpg", "image/jpeg", 10, 7L, "WORK_ORDER", 8L, "现场照片"));
        verify(mapper).insertLink(any());
    }
}
