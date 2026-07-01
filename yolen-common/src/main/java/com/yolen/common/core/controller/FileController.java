package com.yolen.common.core.controller;

import com.yolen.common.core.response.Result;
import com.yolen.common.core.util.FileUploadUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 文件控制器 — 按类型自动分子目录 + 日期子目录
 **/
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
@Tag(name = "文件管理", description = "文件上传下载接口")
public class FileController {

    private final FileUploadUtil fileUploadUtil;

    @PostMapping("upload")
    @Operation(summary = "上传文件")
    public Result<String> upload(@RequestParam MultipartFile file) throws IOException {
        String url = fileUploadUtil.upload(file);
        return Result.ok(url);
    }

    @DeleteMapping("delete/{filePath}")
    @Operation(summary = "删除文件")
    public Result<Void> delete(@PathVariable String filePath) {
        fileUploadUtil.deleteFile(filePath);
        return Result.ok();
    }
}
