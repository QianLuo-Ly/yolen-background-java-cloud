package com.yolen.common.util;

import cn.hutool.extra.qrcode.QrCodeUtil;
import cn.hutool.extra.qrcode.QrConfig;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Base64;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 11:00
 * @Describe: 二维码生成工具类（基于 Hutool QrCodeUtil + ZXing）
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class QrCodeUtils {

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
        String base64 = QrCodeUtil.generateAsBase64(content,
                new QrConfig(width, height), "png");
        log.debug("二维码Base64生成成功: content={}, size={}x{}", content, width, height);
        return base64;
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
    public static String toBase64WithLogo(String content, String logoPath, int width, int height,
                                          int logoW, int logoH) {
        try {
            QrConfig config = new QrConfig(width, height);
            if (logoPath != null && !logoPath.isEmpty()) {
                config.setImg(logoPath);
            }
            BufferedImage image = QrCodeUtil.generate(content, config);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", bos);
            String base64 = Base64.getEncoder().encodeToString(bos.toByteArray());
            log.debug("带Logo二维码Base64生成成功: content={}", content);
            return base64;
        } catch (IOException e) {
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
        QrCodeUtil.generate(content, new QrConfig(width, height), file);
        log.debug("二维码写入文件成功: file={}", file);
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
            BufferedImage image = QrCodeUtil.generate(content,
                    new QrConfig(width, height));
            ImageIO.write(image, "png", os);
            log.debug("二维码写入流成功: content={}", content);
        } catch (IOException e) {
            log.error("输出二维码到流失败", e);
            throw new RuntimeException("输出二维码到流失败", e);
        }
    }
}
