package com.yolen.system.controller.ops;

import com.yolen.common.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

/**
 * @Author: YoLen
 * @Date: 2026/07/06
 * @Describe: 更新日志控制器 — 读取 classpath 下的 markdown 文档
 */
@RestController
@RequestMapping("/changelog")
@RequiredArgsConstructor
@Tag(name = "更新日志", description = "更新日志相关接口")
public class ChangelogController {

    @GetMapping
    @Operation(summary = "获取更新日志（Markdown 原文）")
    public Result<String> changelog() throws Exception {
        ClassPathResource resource = new ClassPathResource("markdown/04-Changelog.md");
        String content = resource.getContentAsString(StandardCharsets.UTF_8);
        return Result.ok(content);
    }
}
