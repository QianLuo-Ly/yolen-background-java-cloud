package com.yolen.system.sys.controller;

import com.yolen.common.response.Result;
import com.yolen.system.sys.dto.SysDeptAddDTO;
import com.yolen.system.sys.dto.SysDeptUpdateDTO;
import com.yolen.system.sys.service.ISysDeptService;
import com.yolen.system.sys.vo.SysDeptVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部门管理控制器
 * @Author: YoLen
 * @Date: 2026-07-24 15:52
 */
@RestController
@RequestMapping("/dept")
@RequiredArgsConstructor
@Tag(name = "sys-部门管理", description = "部门相关接口")
public class SysDeptController {

    private final ISysDeptService sysDeptService;

    /** 查询部门树 */
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('sys:dept:list')")
    @Operation(summary = "查询部门树")
    public Result<List<SysDeptVO>> tree() {
        return Result.ok(sysDeptService.listTree());
    }

    /** 部门详情 */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:dept:list')")
    @Operation(summary = "部门详情")
    public Result<SysDeptVO> getById(@PathVariable Long id) {
        return Result.ok(sysDeptService.getDeptById(id));
    }

    /** 新增部门 */
    @PostMapping
    @PreAuthorize("hasAuthority('sys:dept:add')")
    @Operation(summary = "新增部门")
    public Result<Void> add(@Valid @RequestBody SysDeptAddDTO dto) {
        sysDeptService.addDept(dto);
        return Result.ok();
    }

    /** 更新部门 */
    @PutMapping
    @PreAuthorize("hasAuthority('sys:dept:edit')")
    @Operation(summary = "更新部门")
    public Result<Void> update(@Valid @RequestBody SysDeptUpdateDTO dto) {
        sysDeptService.updateDept(dto);
        return Result.ok();
    }

    /** 删除部门 */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:dept:delete')")
    @Operation(summary = "删除部门")
    public Result<Void> delete(@PathVariable Long id) {
        sysDeptService.deleteDept(id);
        return Result.ok();
    }
}
