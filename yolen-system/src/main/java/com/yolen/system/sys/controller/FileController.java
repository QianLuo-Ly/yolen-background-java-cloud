package com.yolen.system.sys.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yolen.common.response.PageResult;
import com.yolen.common.response.Result;
import com.yolen.system.sys.entity.SysFileEntity;
import com.yolen.system.sys.service.IFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 文件控制器 — 上传/下载/列表/删除
 *
 * @author YoLen
 */
@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
@Tag(name = "文件管理", description = "文件上传、列表、下载、删除")
public class FileController {

    /** 文件管理 Service */
    private final IFileService fileService;

    /**
     * 上传文件
     */
    @PostMapping("upload")
    @Operation(summary = "上传文件")
    public Result<SysFileEntity> upload(@RequestParam MultipartFile file) throws IOException {
        return Result.ok(fileService.upload(file));
    }

    /**
     * 分页查询文件列表
     */
    @GetMapping("list")
    @Operation(summary = "文件列表")
    public Result<PageResult<SysFileEntity>> list(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size,
                                                  @RequestParam(required = false) String keyword) {
        Page<SysFileEntity> pageResult = fileService.pageFiles(page, size, keyword);
        PageResult<SysFileEntity> result = PageResult.of(
                pageResult.getTotal(), pageResult.getCurrent(), pageResult.getSize(), pageResult.getRecords());
        return Result.ok(result);
    }

    /**
     * 根据ID删除文件（逻辑删除 + 物理删除磁盘文件）
     */
    @DeleteMapping("{id}")
    @Operation(summary = "删除文件")
    public Result<Void> delete(@PathVariable Long id) {
        boolean ok = fileService.deleteFile(id);
        return ok ? Result.ok() : Result.fail("文件不存在");
    }

    /**
     * 批量删除文件
     */
    @DeleteMapping("batch")
    @Operation(summary = "批量删除文件")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            fileService.deleteFile(id);
        }
        return Result.ok();
    }
}
