package com.yolen.framework.util;

import com.yolen.common.util.DateUtils;
import com.yolen.common.util.StringUtils;
import com.yolen.framework.config.properties.FileUploadProperties;
import com.yolen.framework.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 文件上传工具 — 按扩展名自动分发子目录 + 日期子目录 + 大小/类型校验
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FileUploadUtil {

    private final FileUploadProperties config;

    // ==================== 上传 ====================

    /**
     * 统一上传入口：根据文件扩展名自动分发到对应子目录（分类规则来自 YAML 配置）
     * @param file 上传的文件
     * @return 文件访问 URL（含 accessPrefix）
     * @throws IOException IO异常
     */
    public String upload(MultipartFile file) throws IOException {
        String extension = getFileExtension(file.getOriginalFilename()).toLowerCase();
        String targetDir = resolveTargetDir(extension);
        String relativePart = uploadFile(file, targetDir);
        String relativePath = toUploadRootPath(relativePart, targetDir);
        return config.getAccessPrefix() + "/" + relativePath;
    }

    // ==================== 文件操作 ====================

    /**
     * 根据相对路径解析为物理文件路径
     * @param relativePath 相对路径
     * @return 物理文件路径
     */
    public Path resolvePath(String relativePath) {
        return Paths.get(config.getUploadDir(), relativePath);
    }

    /**
     * 删除文件
     * @param filePath 文件相对路径
     */
    public void deleteFile(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(config.getUploadDir(), filePath));
        } catch (IOException e) {
            log.error("删除文件失败: {}", filePath, e);
        }
    }

    /**
     * 检查文件是否存在
     * @param filePath 文件相对路径
     * @return true=存在
     */
    public boolean fileExists(String filePath) {
        return Files.exists(Paths.get(config.getUploadDir(), filePath));
    }

    /**
     * 获取文件大小（字节），失败返回0
     * @param filePath 文件相对路径
     * @return 文件大小（字节）
     */
    public long getFileSize(String filePath) {
        try {
            return Files.size(Paths.get(config.getUploadDir(), filePath));
        } catch (IOException e) {
            log.error("获取文件大小失败: {}", filePath, e);
            return 0;
        }
    }

    /**
     * 获取上传根目录
     * @return 上传根目录路径
     */
    public String getUploadDir() {
        return config.getUploadDir();
    }

    /**
     * 从完整URL中提取存储文件名（最后一段路径）
     * @param url 完整访问URL
     * @return 存储文件名
     */
    public String extractStoredName(String url) {
        if (url == null || !url.contains("/")) {
            return url;
        }
        return url.substring(url.lastIndexOf("/") + 1);
    }

    /**
     * 从完整URL中提取相对路径（去掉 accessPrefix 前缀）
     * @param url 完整访问URL
     * @return 相对路径
     */
    public String extractRelativePath(String url) {
        if (url == null) {
            return "";
        }
        String prefix = config.getAccessPrefix() + "/";
        if (url.startsWith(prefix)) {
            return url.substring(prefix.length());
        }
        return url;
    }

    /**
     * 获取文件扩展名（不含点号）
     * @param filename 文件名
     * @return 扩展名
     */
    public String getExtension(String filename) {
        return getFileExtension(filename);
    }

    /**
     * 编码文件名（下载时避免中文乱码）
     * @param filename 文件名
     * @return URL编码后的文件名
     */
    public String encodeFilename(String filename) {
        return URLEncoder.encode(filename, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
    }

    // ==================== 内部工具方法 ====================

    /**
     * 上传文件到指定目录
     * @param file      上传的文件
     * @param targetDir 目标目录（绝对路径）
     * @return 文件相对路径（相对 targetDir）
     */
    private String uploadFile(MultipartFile file, String targetDir) throws IOException {
        validateFile(file);

        String extension = getFileExtension(file.getOriginalFilename());
        String fileName = generateFileName(extension);

        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern(DateUtils.FILE_DATE_PATTERN));
        String destDir = targetDir + File.separator + dateDir;

        Path dirPath = Paths.get(destDir);
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        Path filePath = dirPath.resolve(fileName);
        file.transferTo(filePath.toFile());

        log.info("文件上传成功: {}", filePath);

        return dateDir + "/" + fileName;
    }

    /**
     * 根据扩展名解析目标目录（绝对路径）
     * @param extension 文件扩展名（不含点号）
     * @return 目标目录绝对路径
     */
    private String resolveTargetDir(String extension) {
        if (config.getImageExtensionSet().contains(extension)) {
            return config.getUploadDir() + File.separator + config.getImageSubdir();
        }
        if (config.getDocumentExtensionSet().contains(extension)) {
            return config.getUploadDir() + File.separator + config.getDocumentSubdir();
        }
        if (config.getAudioExtensionSet().contains(extension)) {
            return config.getUploadDir() + File.separator + config.getMediaSubdir() + File.separator + config.getAudioSubdir();
        }
        if (config.getVideoExtensionSet().contains(extension)) {
            return config.getUploadDir() + File.separator + config.getMediaSubdir() + File.separator + config.getVideoSubdir();
        }
        return config.getUploadDir();
    }

    /**
     * 将相对 targetDir 的路径转为相对 uploadDir 根目录的路径
     * @param relativePart 相对 targetDir 的路径
     * @param targetDir 目标目录
     * @return 相对 uploadDir 根目录的路径
     */
    private String toUploadRootPath(String relativePart, String targetDir) {
        String subdir = targetDir.substring(config.getUploadDir().length()).replace('\\', '/');
        if (subdir.startsWith("/")) {
            subdir = subdir.substring(1);
        }
        return subdir.isEmpty() ? relativePart : subdir + "/" + relativePart;
    }

    /**
     * 验证文件（大小、空值、危险扩展名）
     * @param file 上传的文件
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        if (file.getSize() > config.getMaxFileSize()) {
            long maxSizeMB = config.getMaxFileSize() / 1024 / 1024;
            throw new BusinessException("文件大小不能超过" + maxSizeMB + "MB");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new BusinessException("文件名不能为空");
        }
        String extension = getFileExtension(originalFilename).toLowerCase();
        if (extension.isEmpty()) {
            throw new BusinessException("文件必须有扩展名");
        }
        if (config.getDangerousExtensionSet().contains(extension)) {
            throw new BusinessException("不支持的文件类型: " + extension);
        }
    }

    /**
     * 获取文件扩展名（不含点号）
     * @param filename 文件名
     * @return 扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return StringUtils.EMPTY;
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    /**
     * 生成唯一文件名（UUID + 扩展名）
     * @param extension 扩展名
     * @return 唯一文件名
     */
    private String generateFileName(String extension) {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return extension.isEmpty() ? uuid : uuid + "." + extension;
    }
}
