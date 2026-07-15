package com.yolen.system.sys.controller;

import com.yolen.common.response.PageResult;
import com.yolen.common.response.Result;
import com.yolen.system.sys.dto.SysDictDataAddDTO;
import com.yolen.system.sys.dto.SysDictDataUpdateDTO;
import com.yolen.system.sys.service.ISysDictDataService;
import com.yolen.system.sys.vo.SysDictDataVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: 字典数据控制器 — 字典数据标准CRUD
 */
@RestController
@RequestMapping("/dict-data")
@RequiredArgsConstructor
@Tag(name = "sys-字典数据", description = "字典数据相关接口")
public class SysDictDataController {

    /** 字典数据服务 */
    private final ISysDictDataService sysDictDataService;

    /**
     * 根据字典类型编码查询全部字典数据（前端下拉框常用）
     * @param dictType 字典类型编码
     * @return 字典数据列表
     */
    @GetMapping("/type/{dictType}")
    @Operation(summary = "按类型编码查询字典数据")
    public Result<List<SysDictDataVO>> listByType(@PathVariable String dictType) {
        return Result.ok(sysDictDataService.listByDictType(dictType));
    }

    /**
     * 分页查询字典数据
     * @param dictType 字典类型编码（可选）
     * @param current 当前页
     * @param size 每页条数
     * @return 分页结果
     */
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('sys:dict:data')")
    @Operation(summary = "分页查询字典数据")
    public Result<PageResult<SysDictDataVO>> page(@RequestParam(required = false) String dictType,
                                                  @RequestParam(defaultValue = "1") int current,
                                                  @RequestParam(defaultValue = "10") int size) {
        return Result.ok(sysDictDataService.pageDictData(dictType, current, size));
    }

    /**
     * 新增字典数据
     * @param dto 字典数据新增参数
     * @return 操作结果
     */
    @PostMapping
    @PreAuthorize("hasAuthority('sys:dict:data')")
    @Operation(summary = "新增字典数据")
    public Result<Void> add(@Valid @RequestBody SysDictDataAddDTO dto) {
        sysDictDataService.addDictData(dto);
        return Result.ok();
    }

    /**
     * 更新字典数据
     * @param dto 字典数据更新参数
     * @return 操作结果
     */
    @PutMapping
    @PreAuthorize("hasAuthority('sys:dict:data')")
    @Operation(summary = "更新字典数据")
    public Result<Void> update(@Valid @RequestBody SysDictDataUpdateDTO dto) {
        sysDictDataService.updateDictData(dto);
        return Result.ok();
    }

    /**
     * 删除字典数据
     * @param id 字典数据ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:dict:data')")
    @Operation(summary = "删除字典数据")
    public Result<Void> delete(@PathVariable Long id) {
        sysDictDataService.deleteDictData(id);
        return Result.ok();
    }
}
