package com.yolen.system.file.controller;

import com.yolen.common.response.PageResult;
import com.yolen.common.response.Result;
import com.yolen.system.file.entity.SysFileEntity;
import com.yolen.system.file.service.IFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/15 16:00
 * @Describe: 文件控制器 — 上传/列表/删除
 */
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
@Tag(name = "file-文件管理", description = "文件上传、列表、下载、删除")
public class FileController {

    /** 文件管理 Service */
    private final IFileService fileService;

    /**
     * 上传文件：保存到磁盘并写入数据库
     * @param file 上传的文件
     * @return 文件实体（含访问URL）
     */
    @PostMapping("upload")
    @Operation(summary = "上传文件")
    public Result<SysFileEntity> upload(@RequestParam MultipartFile file) throws IOException {
        return Result.ok(fileService.upload(file));
    }

    /**
     * 分页查询文件列表，支持按原始文件名模糊搜索
     * @param page    当前页码
     * @param size    每页条数
     * @param keyword 搜索关键词（可选）
     * @return 分页结果
     */
    @GetMapping("list")
    @Operation(summary = "文件列表")
    public Result<PageResult<SysFileEntity>> list(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size,
                                                  @RequestParam(required = false) String keyword) {
        return Result.ok(fileService.pageFiles(page, size, keyword));
    }

    /**
     * 根据ID删除文件（逻辑删除 + 物理删除磁盘文件）
     * @param id 文件ID
     * @return 操作结果
     */
    @DeleteMapping("{id}")
    @Operation(summary = "删除文件")
    public Result<Void> delete(@PathVariable Long id) {
        fileService.deleteFile(id);
        return Result.ok();
    }

    /**
     * 批量删除文件
     * @param ids 文件ID列表
     * @return 操作结果
     */
    @DeleteMapping("batch")
    @Operation(summary = "批量删除文件")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        fileService.deleteBatch(ids);
        return Result.ok();
    }
}
