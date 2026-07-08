package com.yolen.system.sys.controller;

import com.yolen.common.response.PageResult;
import com.yolen.common.response.Result;
import com.yolen.framework.util.ExcelUtils;
import com.yolen.system.sys.dto.SysMenuAddDTO;
import com.yolen.system.sys.dto.SysMenuUpdateDTO;
import com.yolen.system.sys.service.ISysMenuService;
import com.yolen.system.sys.vo.SysMenuExportVO;
import com.yolen.system.sys.vo.SysMenuVO;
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
 * @Describe: 菜单管理控制器 — 菜单CRUD / 菜单角色分配
 **/
@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
@Tag(name = "菜单管理", description = "菜单相关接口")
public class SysMenuController {

    private final ISysMenuService sysMenuService;

    @GetMapping("/page")
    @PreAuthorize("hasAuthority('sys:menu:list')")
    @Operation(summary = "分页查询菜单")
    public Result<PageResult<SysMenuVO>> page(@RequestParam(defaultValue = "1") int current,
                                               @RequestParam(defaultValue = "10") int size) {
        return Result.ok(sysMenuService.pageMenus(current, size));
    }

    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('sys:menu:list')")
    @Operation(summary = "查询菜单树")
    public Result<List<SysMenuVO>> tree() {
        return Result.ok(sysMenuService.listTree());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:menu:list')")
    @Operation(summary = "菜单详情")
    public Result<SysMenuVO> getById(@PathVariable Long id) {
        return Result.ok(sysMenuService.getMenuById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('sys:menu:add')")
    @Operation(summary = "新增菜单")
    public Result<Void> add(@Valid @RequestBody SysMenuAddDTO dto) {
        sysMenuService.addMenu(dto);
        return Result.ok();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('sys:menu:edit')")
    @Operation(summary = "更新菜单")
    public Result<Void> update(@Valid @RequestBody SysMenuUpdateDTO dto) {
        sysMenuService.updateMenu(dto);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:menu:delete')")
    @Operation(summary = "删除菜单")
    public Result<Void> delete(@PathVariable Long id) {
        sysMenuService.deleteMenu(id);
        return Result.ok();
    }

    @PostMapping("/assignToRole")
    @PreAuthorize("hasAuthority('sys:menu:assign')")
    @Operation(summary = "为角色分配菜单")
    public Result<Void> assignMenus(@RequestParam Long roleId, @RequestBody List<Long> menuIds) {
        sysMenuService.assignMenus(roleId, menuIds);
        return Result.ok();
    }

    // ==================== 导出 ====================

    @GetMapping("/export")
    @PreAuthorize("hasAuthority('sys:menu:list')")
    @Operation(summary = "导出菜单列表")
    public void export(HttpServletResponse response) {
        List<SysMenuExportVO> list = sysMenuService.exportMenus();
        ExcelUtils.export(response, list, SysMenuExportVO.class, "菜单列表");
    }
}
