package com.yolen.system.ops.service.impl;

import com.yolen.system.ops.service.IChangelogService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * @Author: YoLen
 * @Date: 2026/07/06
 * @Describe: 更新日志服务实现 — 读取 classpath 下的 markdown 文档
 */
@Service
public class ChangelogServiceImpl implements IChangelogService {

    /** 更新日志文件路径 */
    private static final String CHANGELOG_PATH = "markdown/03-Changelog.md";

    /**
     * 读取 classpath 下的更新日志 Markdown 文件
     * @return 更新日志原文
     */
    @Override
    public String getChangelog() {
        try {
            ClassPathResource resource = new ClassPathResource(CHANGELOG_PATH);
            return resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("读取更新日志文件失败", e);
        }
    }
}
