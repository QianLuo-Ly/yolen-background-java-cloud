package com.yolen.system.ops.controller;

import com.yolen.common.response.Result;
import com.yolen.system.ops.service.IChangelogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: YoLen
 * @Date: 2026/07/06
 * @Describe: 更新日志控制器 — 委托 Service 层读取 markdown 文档
 */
@RestController
@RequestMapping("/changelog")
@RequiredArgsConstructor
@Tag(name = "ops-更新日志", description = "更新日志相关接口")
public class ChangelogController {

    /** 更新日志服务 */
    private final IChangelogService changelogService;

    /**
     * 获取更新日志 Markdown 原文
     * @return 更新日志内容
     */
    @GetMapping
    @Operation(summary = "获取更新日志（Markdown 原文）")
    public Result<String> changelog() {
        return Result.ok(changelogService.getChangelog());
    }
}
