package com.yolen.system.sys.controller;

import com.yolen.api.dto.SysUserAddRpcDTO;
import com.yolen.api.dto.SysUserUpdateRpcDTO;
import com.yolen.api.vo.SysUserRpcVO;
import com.yolen.common.response.PageResult;
import com.yolen.common.response.Result;
import com.yolen.framework.util.ExcelUtils;
import com.yolen.system.sys.dto.SysUserProfileDTO;
import com.yolen.system.sys.dto.SysUserRegisterDTO;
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
@Tag(name = "sys-用户管理", description = "用户相关接口")
public class SysUserController {

    /** 用户服务 */
    private final ISysUserService sysUserService;

    // ==================== 用户标准CRUD ====================

    /**
     * 分页查询用户
     * @param current 当前页
     * @param size 每页条数
     * @return 分页结果
     */
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('sys:user:list')")
    @Operation(summary = "分页查询用户")
    public Result<PageResult<SysUserRpcVO>> page(@RequestParam(defaultValue = "1") int current,
                                                 @RequestParam(defaultValue = "10") int size) {
        return Result.ok(sysUserService.pageUsers(current, size));
    }

    /**
     * 用户详情
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:user:list')")
    @Operation(summary = "用户详情")
    public Result<SysUserRpcVO> getById(@PathVariable Long id) {
        return Result.ok(sysUserService.getUserById(id));
    }

    /**
     * 新增用户
     * @param dto 用户新增参数
     * @return 操作结果
     */
    @PostMapping
    @PreAuthorize("hasAuthority('sys:user:add')")
    @Operation(summary = "新增用户")
    public Result<Void> add(@Valid @RequestBody SysUserAddRpcDTO dto) {
        sysUserService.addUser(dto);
        return Result.ok();
    }

    /**
     * 更新用户
     * @param dto 用户更新参数
     * @return 操作结果
     */
    @PutMapping
    @PreAuthorize("hasAuthority('sys:user:edit')")
    @Operation(summary = "更新用户")
    public Result<Void> update(@Valid @RequestBody SysUserUpdateRpcDTO dto) {
        sysUserService.updateUser(dto);
        return Result.ok();
    }

    /**
     * 删除用户
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:user:delete')")
    @Operation(summary = "删除用户")
    public Result<Void> delete(@PathVariable Long id) {
        sysUserService.deleteUser(id);
        return Result.ok();
    }

    // ==================== 用户业务 ====================

    /**
     * 用户注册（公开接口，注册成功默认普通用户）
     * @param dto 注册参数
     * @return 操作结果
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<Void> register(@Valid @RequestBody SysUserRegisterDTO dto) {
        sysUserService.register(dto);
        return Result.ok();
    }

    /**
     * 个人中心：更新当前登录用户的个人信息
     * @param dto 个人中心更新参数
     * @return 操作结果
     */
    @PutMapping("/profile")
    @Operation(summary = "个人中心-更新个人信息")
    public Result<Void> updateProfile(@Valid @RequestBody SysUserProfileDTO dto) {
        sysUserService.updateProfile(dto);
        return Result.ok();
    }

    /**
     * 为用户分配角色
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 操作结果
     */
    @PutMapping("/{userId}/roles")
    @PreAuthorize("hasAuthority('sys:user:assignRole')")
    @Operation(summary = "为用户分配角色")
    public Result<Void> assignRoles(@PathVariable Long userId, @RequestBody List<Long> roleIds) {
        sysUserService.assignRoles(userId, roleIds);
        return Result.ok();
    }

    /**
     * 获取用户权限集合
     * @param userId 用户ID
     * @return 权限标识集合
     */
    @GetMapping("/permissions/{userId}")
    @PreAuthorize("hasAuthority('sys:user:list')")
    @Operation(summary = "获取用户权限")
    public Result<Set<String>> getUserPermissions(@PathVariable Long userId) {
        return Result.ok(sysUserService.getUserPermissions(userId));
    }

    // ==================== 导出 ====================

    /**
     * 导出用户列表
     * @param response HTTP响应
     */
    @GetMapping("/export")
    @PreAuthorize("hasAuthority('sys:user:list')")
    @Operation(summary = "导出用户列表")
    public void export(HttpServletResponse response) {
        List<SysUserExportVO> list = sysUserService.exportUsers();
        ExcelUtils.export(response, list, SysUserExportVO.class, "用户列表");
    }
}
