package com.yolen.system.sys.controller;

import com.yolen.common.response.PageResult;
import com.yolen.common.response.Result;
import com.yolen.framework.util.ExcelUtils;
import com.yolen.system.sys.dto.SysRoleAddDTO;
import com.yolen.system.sys.dto.SysRoleUpdateDTO;
import com.yolen.system.sys.service.ISysRoleService;
import com.yolen.system.sys.vo.SysRoleExportVO;
import com.yolen.system.sys.vo.SysRoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 角色控制器 — 角色标准CRUD
 */
@RestController
@RequestMapping("/role")
@RequiredArgsConstructor
@Tag(name = "sys-角色管理", description = "角色相关接口")
public class SysRoleController {

    /** 角色服务 */
    private final ISysRoleService sysRoleService;

    /**
     * 分页查询角色
     * @param current 当前页
     * @param size 每页条数
     * @return 分页结果
     */
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('sys:role:list')")
    @Operation(summary = "分页查询角色")
    public Result<PageResult<SysRoleVO>> page(@RequestParam(defaultValue = "1") int current,
                                              @RequestParam(defaultValue = "10") int size) {
        return Result.ok(sysRoleService.pageRoles(current, size));
    }

    /**
     * 角色详情
     * @param id 角色ID
     * @return 角色信息
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:role:list')")
    @Operation(summary = "角色详情")
    public Result<SysRoleVO> getById(@PathVariable Long id) {
        return Result.ok(sysRoleService.getRoleById(id));
    }

    /**
     * 新增角色
     * @param dto 角色新增参数
     * @return 操作结果
     */
    @PostMapping
    @PreAuthorize("hasAuthority('sys:role:add')")
    @Operation(summary = "新增角色")
    public Result<Void> add(@Valid @RequestBody SysRoleAddDTO dto) {
        sysRoleService.addRole(dto);
        return Result.ok();
    }

    /**
     * 更新角色
     * @param dto 角色更新参数
     * @return 操作结果
     */
    @PutMapping
    @PreAuthorize("hasAuthority('sys:role:edit')")
    @Operation(summary = "更新角色")
    public Result<Void> update(@Valid @RequestBody SysRoleUpdateDTO dto) {
        sysRoleService.updateRole(dto);
        return Result.ok();
    }

    /**
     * 删除角色
     * @param id 角色ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:role:delete')")
    @Operation(summary = "删除角色")
    public Result<Void> delete(@PathVariable Long id) {
        sysRoleService.deleteRole(id);
        return Result.ok();
    }

    // ==================== 导出 ====================

    /**
     * 导出角色列表
     * @param response HTTP响应
     */
    @GetMapping("/export")
    @PreAuthorize("hasAuthority('sys:role:list')")
    @Operation(summary = "导出角色列表")
    public void export(HttpServletResponse response) {
        List<SysRoleExportVO> list = sysRoleService.exportRoles();
        ExcelUtils.export(response, list, SysRoleExportVO.class, "角色列表");
    }
}
