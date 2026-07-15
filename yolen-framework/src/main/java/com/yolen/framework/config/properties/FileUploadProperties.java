package com.yolen.framework.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 文件上传配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "file.upload")
public class FileUploadProperties {

    /** 上传根目录（绝对路径） */
    private String uploadDir = "./uploads";

    /** 文件访问前缀 */
    private String accessPrefix = "/file/download";

    /** 最大文件大小（字节），默认10MB */
    private Long maxFileSize = 10 * 1024 * 1024L;

    /** 图片子目录 */
    private String imageSubdir = "images";

    /** 文档子目录 */
    private String documentSubdir = "documents";

    /** 媒体子目录（音视频） */
    private String mediaSubdir = "media";

    /** 音频子目录（media 下的二级目录） */
    private String audioSubdir = "audio";

    /** 视频子目录（media 下的二级目录） */
    private String videoSubdir = "video";

    /** 图片扩展名 */
    private List<String> allowedImageExtensions = new ArrayList<>();

    /** 文档扩展名 */
    private List<String> allowedDocumentExtensions = new ArrayList<>();

    /** 音频扩展名 */
    private List<String> allowedAudioExtensions = new ArrayList<>();

    /** 视频扩展名 */
    private List<String> allowedVideoExtensions = new ArrayList<>();

    /** 危险扩展名黑名单 */
    private List<String> dangerousExtensions = new ArrayList<>();

    // ======== 便捷查询方法 ========

    /**
     * 获取图片扩展名集合
     * @return 图片扩展名Set
     */
    public Set<String> getImageExtensionSet() {
        return new HashSet<>(allowedImageExtensions);
    }

    /**
     * 获取文档扩展名集合
     * @return 文档扩展名Set
     */
    public Set<String> getDocumentExtensionSet() {
        return new HashSet<>(allowedDocumentExtensions);
    }

    /**
     * 获取音频扩展名集合
     * @return 音频扩展名Set
     */
    public Set<String> getAudioExtensionSet() {
        return new HashSet<>(allowedAudioExtensions);
    }

    /**
     * 获取视频扩展名集合
     * @return 视频扩展名Set
     */
    public Set<String> getVideoExtensionSet() {
        return new HashSet<>(allowedVideoExtensions);
    }

    /**
     * 获取危险扩展名黑名单
     * @return 危险扩展名Set
     */
    public Set<String> getDangerousExtensionSet() {
        return new HashSet<>(dangerousExtensions);
    }
}
