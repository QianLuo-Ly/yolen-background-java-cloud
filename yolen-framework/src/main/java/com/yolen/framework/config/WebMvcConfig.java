package com.yolen.framework.config;

import com.yolen.framework.config.properties.FileUploadProperties;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 16:00
 * @Describe: 静态资源映射 — 将 /file/download/** 映射到上传目录
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    /** 文件上传配置 */
    private final FileUploadProperties fileUploadProperties;

    /**
     * 映射文件下载路径，使上传的文件可通过 URL 直接访问
     * @param registry 资源处理器注册表
     */
    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        String uploadDir = fileUploadProperties.getUploadDir();
        // 确保路径以 / 结尾
        if (!uploadDir.endsWith("/")) {
            uploadDir = uploadDir + "/";
        }
        registry.addResourceHandler(fileUploadProperties.getAccessPrefix() + "/**")
                .addResourceLocations("file:" + uploadDir);
    }
}
