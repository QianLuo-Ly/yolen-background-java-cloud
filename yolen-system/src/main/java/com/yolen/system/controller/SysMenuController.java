package com.yolen.system.controller;

import com.yolen.common.core.response.Result;
import com.yolen.common.core.util.BeanConvertUtil;
import com.yolen.system.entity.SysMenuEntity;
import com.yolen.system.service.ISysMenuService;
import com.yolen.system.vo.SysMenuVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 菜单管理控制器 — 菜单CRUD / 树形查询
 **/
@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
@Tag(name = "菜单管理", description = "菜单相关接口")
public class SysMenuController {

    private final ISysMenuService sysMenuService;

    @GetMapping
    @Operation(summary = "获取菜单列表")
    public Result<List<SysMenuVO>> list() {
        return Result.ok(sysMenuService.listAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取菜单详情")
    public Result<SysMenuVO> getById(@PathVariable Long id) {
        return Result.ok(sysMenuService.getVOById(id));
    }

    @PostMapping
    @Operation(summary = "新增菜单")
    public Result<Void> save(@RequestBody SysMenuVO vo) {
        SysMenuEntity entity = BeanConvertUtil.toVO(vo, SysMenuEntity.class);
        sysMenuService.save(entity);
        return Result.ok();
    }

    @PutMapping
    @Operation(summary = "更新菜单")
    public Result<Void> update(@RequestBody SysMenuVO vo) {
        SysMenuEntity entity = BeanConvertUtil.toVO(vo, SysMenuEntity.class);
        sysMenuService.updateById(entity);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除菜单")
    public Result<Void> delete(@PathVariable Long id) {
        sysMenuService.removeById(id);
        return Result.ok();
    }
}
