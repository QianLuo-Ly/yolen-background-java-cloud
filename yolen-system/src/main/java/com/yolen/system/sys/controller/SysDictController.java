package com.yolen.system.sys.controller;

import com.yolen.common.response.PageResult;
import com.yolen.common.response.Result;
import com.yolen.system.sys.dto.SysDictAddDTO;
import com.yolen.system.sys.dto.SysDictUpdateDTO;
import com.yolen.system.sys.service.ISysDictService;
import com.yolen.system.sys.vo.SysDictVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: 字典类型控制器 — 字典类型标准CRUD
 */
@RestController
@RequestMapping("/dict")
@RequiredArgsConstructor
@Tag(name = "sys-字典管理", description = "字典类型相关接口")
public class SysDictController {

    /** 字典类型服务 */
    private final ISysDictService sysDictService;

    /**
     * 分页查询字典类型
     * @param current 当前页
     * @param size 每页条数
     * @return 分页结果
     */
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('sys:dict:list')")
    @Operation(summary = "分页查询字典类型")
    public Result<PageResult<SysDictVO>> page(@RequestParam(defaultValue = "1") int current,
                                              @RequestParam(defaultValue = "10") int size) {
        return Result.ok(sysDictService.pageDicts(current, size));
    }

    /**
     * 字典类型详情
     * @param id 字典ID
     * @return 字典类型信息
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:dict:list')")
    @Operation(summary = "字典类型详情")
    public Result<SysDictVO> getById(@PathVariable Long id) {
        return Result.ok(sysDictService.getDictById(id));
    }

    /**
     * 新增字典类型
     * @param dto 字典类型新增参数
     * @return 操作结果
     */
    @PostMapping
    @PreAuthorize("hasAuthority('sys:dict:add')")
    @Operation(summary = "新增字典类型")
    public Result<Void> add(@Valid @RequestBody SysDictAddDTO dto) {
        sysDictService.addDict(dto);
        return Result.ok();
    }

    /**
     * 更新字典类型
     * @param dto 字典类型更新参数
     * @return 操作结果
     */
    @PutMapping
    @PreAuthorize("hasAuthority('sys:dict:edit')")
    @Operation(summary = "更新字典类型")
    public Result<Void> update(@Valid @RequestBody SysDictUpdateDTO dto) {
        sysDictService.updateDict(dto);
        return Result.ok();
    }

    /**
     * 删除字典类型（同时删除关联字典数据）
     * @param id 字典ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:dict:delete')")
    @Operation(summary = "删除字典类型")
    public Result<Void> delete(@PathVariable Long id) {
        sysDictService.deleteDict(id);
        return Result.ok();
    }
}
