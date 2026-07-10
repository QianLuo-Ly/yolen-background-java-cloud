package com.yolen.common.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 11:00
 * @Describe: 二维码生成工具类（基于ZXing）—— 纯码/带Logo，输出Base64/文件/流
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class QrCodeUtil {

    private static final int DEFAULT_SIZE = 300;

    // ==================== Base64 ====================

    /**
     * 生成二维码 Base64 字符串（默认 300x300）
     * @param content 二维码内容
     * @return PNG 格式的 Base64 字符串
     */
    public static String toBase64(String content) {
        return toBase64(content, DEFAULT_SIZE, DEFAULT_SIZE);
    }

    /**
     * 生成二维码 Base64 字符串（自定义尺寸）
     * @param content 二维码内容
     * @param width   宽度（像素）
     * @param height  高度（像素）
     * @return PNG 格式的 Base64 字符串
     */
    public static String toBase64(String content, int width, int height) {
        try {
            BitMatrix matrix = encode(content, width, height);
            BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", bos);
            return Base64.getEncoder().encodeToString(bos.toByteArray());
        } catch (WriterException | IOException e) {
            log.error("生成二维码Base64失败", e);
            throw new RuntimeException("生成二维码失败", e);
        }
    }

    // ==================== 带Logo的Base64 ====================

    /**
     * 生成带自定义 Logo 的二维码 Base64 字符串，Logo 居中绘制在二维码中央
     * @param content  二维码内容
     * @param logoPath Logo 图片路径，为 null 时仅生成纯二维码
     * @param width    二维码宽度（像素）
     * @param height   二维码高度（像素）
     * @param logoW    Logo 宽度（像素）
     * @param logoH    Logo 高度（像素）
     * @return PNG 格式的 Base64 字符串
     */
    public static String toBase64WithLogo(String content, String logoPath, int width, int height, int logoW, int logoH) {
        try {
            BufferedImage image = MatrixToImageWriter.toBufferedImage(encode(content, width, height));
            Graphics2D g = image.createGraphics();
            if (logoPath != null && !logoPath.isEmpty()) {
                BufferedImage logo = ImageIO.read(new File(logoPath));
                g.drawImage(logo, (width - logoW) / 2, (height - logoH) / 2, logoW, logoH, null);
            }
            g.dispose();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", bos);
            return Base64.getEncoder().encodeToString(bos.toByteArray());
        } catch (WriterException | IOException e) {
            log.error("生成带Logo二维码失败", e);
            throw new RuntimeException("生成带Logo二维码失败", e);
        }
    }

    // ==================== 输出到文件 ====================

    /**
     * 生成二维码并写入文件（默认 300x300）
     * @param content 二维码内容
     * @param file    目标文件
     */
    public static void toFile(String content, File file) {
        toFile(content, DEFAULT_SIZE, DEFAULT_SIZE, file);
    }

    /**
     * 生成二维码并写入文件（自定义尺寸）
     * @param content 二维码内容
     * @param width   宽度（像素）
     * @param height  高度（像素）
     * @param file    目标文件
     */
    public static void toFile(String content, int width, int height, File file) {
        try {
            MatrixToImageWriter.writeToPath(encode(content, width, height), "png", file.toPath());
        } catch (WriterException | IOException e) {
            log.error("输出二维码到文件失败: {}", file, e);
            throw new RuntimeException("输出二维码到文件失败", e);
        }
    }

    /**
     * 生成二维码并写入指定路径（自定义尺寸）
     * @param content  二维码内容
     * @param width    宽度（像素）
     * @param height   高度（像素）
     * @param filePath 目标文件路径
     */
    public static void toFile(String content, int width, int height, String filePath) {
        toFile(content, width, height, new File(filePath));
    }

    // ==================== 输出到流 ====================

    /**
     * 生成二维码并写入输出流
     * @param content 二维码内容
     * @param width   宽度（像素）
     * @param height  高度（像素）
     * @param os      输出流（由调用方负责关闭）
     */
    public static void toStream(String content, int width, int height, OutputStream os) {
        try {
            BufferedImage image = MatrixToImageWriter.toBufferedImage(encode(content, width, height));
            ImageIO.write(image, "png", os);
        } catch (WriterException | IOException e) {
            log.error("输出二维码到流失败", e);
            throw new RuntimeException("输出二维码到流失败", e);
        }
    }

    // ---- private ----

    /**
     * 底层编码：将内容编码为 ZXing BitMatrix
     * @param content 内容
     * @param width   宽度
     * @param height  高度
     * @return 编码后的矩阵
     */
    private static BitMatrix encode(String content, int width, int height) throws WriterException {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, StandardCharsets.UTF_8.name());
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.MARGIN, 1);
        return new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, width, height, hints);
    }
}
