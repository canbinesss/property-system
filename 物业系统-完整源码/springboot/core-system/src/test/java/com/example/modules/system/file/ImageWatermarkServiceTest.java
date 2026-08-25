package com.example.modules.system.file;

import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImageWatermarkServiceTest {
    @Test
    void writesWatermarkedImageBytes() throws Exception {
        BufferedImage image = new BufferedImage(120, 80, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream source = new ByteArrayOutputStream(); ImageIO.write(image, "jpg", source);
        byte[] output = new ImageWatermarkService().apply(source.toByteArray(), "测试水印", "jpg");
        assertTrue(output.length > 0); assertTrue(ImageIO.read(new java.io.ByteArrayInputStream(output)) != null);
    }
}
