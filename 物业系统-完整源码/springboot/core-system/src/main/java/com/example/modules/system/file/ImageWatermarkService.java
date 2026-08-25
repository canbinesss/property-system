package com.example.modules.system.file;

import com.example.exception.CustomException;
import org.springframework.stereotype.Service;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

@Service
public class ImageWatermarkService {
    public byte[] apply(byte[] source, String watermarkText, String format) {
        if (source == null || source.length == 0) throw new CustomException("400", "图片内容不能为空");
        try {
            BufferedImage input = ImageIO.read(new ByteArrayInputStream(source));
            if (input == null) throw new CustomException("400", "无法解析图片");
            BufferedImage output = new BufferedImage(input.getWidth(), input.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = output.createGraphics();
            graphics.drawImage(input, 0, 0, null);
            graphics.setColor(new Color(255, 255, 255, 150));
            graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, Math.max(14, input.getWidth() / 40)));
            graphics.drawString(watermarkText == null || watermarkText.isBlank() ? "物业巡检" : watermarkText, 12, input.getHeight() - 16);
            graphics.dispose();
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            ImageIO.write(output, format == null || format.isBlank() ? "jpg" : format, bytes);
            return bytes.toByteArray();
        } catch (CustomException e) { throw e; }
        catch (Exception e) { throw new CustomException("500", "图片水印处理失败"); }
    }
}
