package com.yolen.system.sys.controller;

import com.yolen.api.dto.SysUserAddRpcDTO;
import com.yolen.api.dto.SysUserUpdateRpcDTO;
import com.yolen.api.vo.SysUserRpcVO;
import com.yolen.common.response.PageResult;
import com.yolen.common.response.Result;
import com.yolen.framework.util.ExcelUtils;
import com.yolen.system.sys.service.ISysUserService;
import com.yolen.system.sys.vo.SysUserExportVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 用户管理控制器 — 用户CRUD / 角色分配 / 权限查询
 **/
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户相关接口")
public class SysUserController {

    private final ISysUserService sysUserService;

    // ==================== 用户标准CRUD ====================

    @GetMapping("/page")
    @PreAuthorize("hasAuthority('sys:user:list')")
    @Operation(summary = "分页查询用户")
    public Result<PageResult<SysUserRpcVO>> page(@RequestParam(defaultValue = "1") int current,
                                                 @RequestParam(defaultValue = "10") int size) {
        return Result.ok(sysUserService.pageUsers(current, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:user:list')")
    @Operation(summary = "用户详情")
    public Result<SysUserRpcVO> getById(@PathVariable Long id) {
        return Result.ok(sysUserService.getUserById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('sys:user:add')")
    @Operation(summary = "新增用户")
    public Result<Void> add(@Valid @RequestBody SysUserAddRpcDTO dto) {
        sysUserService.addUser(dto);
        return Result.ok();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('sys:user:edit')")
    @Operation(summary = "更新用户")
    public Result<Void> update(@Valid @RequestBody SysUserUpdateRpcDTO dto) {
        sysUserService.updateUser(dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:user:delete')")
    @Operation(summary = "删除用户")
    public Result<Void> delete(@PathVariable Long id) {
        sysUserService.deleteUser(id);
        return Result.ok();
    }

    // ==================== 用户业务 ====================

    @PutMapping("/{userId}/roles")
    @PreAuthorize("hasAuthority('sys:user:assignRole')")
    @Operation(summary = "为用户分配角色")
    public Result<Void> assignRoles(@PathVariable Long userId, @RequestBody List<Long> roleIds) {
        sysUserService.assignRoles(userId, roleIds);
        return Result.ok();
    }

    @GetMapping("/permissions/{userId}")
    @PreAuthorize("hasAuthority('sys:user:list')")
    @Operation(summary = "获取用户权限")
    public Result<Set<String>> getUserPermissions(@PathVariable Long userId) {
        return Result.ok(sysUserService.getUserPermissions(userId));
    }

    // ==================== 导出 ====================

    @GetMapping("/export")
    @PreAuthorize("hasAuthority('sys:user:list')")
    @Operation(summary = "导出用户列表")
    public void export(HttpServletResponse response) {
        List<SysUserExportVO> list = sysUserService.exportUsers();
        ExcelUtils.export(response, list, SysUserExportVO.class, "用户列表");
    }
}
