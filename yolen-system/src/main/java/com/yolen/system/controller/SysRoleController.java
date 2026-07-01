package com.yolen.system.controller;

import com.yolen.common.core.response.Result;
import com.yolen.system.entity.SysRoleEntity;
import com.yolen.system.service.ISysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 角色控制器 — 角色CRUD / 菜单分配 / 用户分配 / 权限查询
 */
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
@Tag(name = "角色管理", description = "角色相关接口")
public class SysRoleController {

    private final ISysRoleService sysRoleService;

    @GetMapping("/list")
    @Operation(summary = "角色列表")
    public Result<List<SysRoleEntity>> list() {
        return Result.ok(sysRoleService.list());
    }

    @GetMapping("/{id}")
    @Operation(summary = "角色详情")
    public Result<SysRoleEntity> getById(@PathVariable Long id) {
        return Result.ok(sysRoleService.getById(id));
    }

    @PostMapping("/save")
    @Operation(summary = "新增角色")
    public Result<Void> save(@RequestBody SysRoleEntity role) {
        sysRoleService.save(role);
        return Result.ok();
    }

    @PutMapping("/update")
    @Operation(summary = "更新角色")
    public Result<Void> update(@RequestBody SysRoleEntity role) {
        sysRoleService.updateById(role);
        return Result.ok();
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除角色")
    public Result<Void> delete(@PathVariable Long id) {
        sysRoleService.removeById(id);
        return Result.ok();
    }

    @PostMapping("/assignMenus")
    @Operation(summary = "分配菜单")
    public Result<Void> assignMenus(@RequestParam Long roleId, @RequestBody List<Long> menuIds) {
        sysRoleService.assignMenus(roleId, menuIds);
        return Result.ok();
    }

    @PostMapping("/assignRoles")
    @Operation(summary = "分配角色")
    public Result<Void> assignRoles(@RequestParam Long userId, @RequestBody List<Long> roleIds) {
        sysRoleService.assignRoles(userId, roleIds);
        return Result.ok();
    }

    @GetMapping("/permissions/{userId}")
    @Operation(summary = "获取用户权限")
    public Result<Set<String>> getUserPermissions(@PathVariable Long userId) {
        return Result.ok(sysRoleService.getUserPermissions(userId));
    }
}
