package com.yolen.system.controller;

import com.yolen.api.dto.UserRpcDTO;
import com.yolen.common.core.response.Result;
import com.yolen.system.service.ISysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 用户管理控制器 — 通过Dubbo RPC获取用户信息
 **/
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户相关接口")
public class SysUserController {

    private final ISysUserService sysUserService;

    @GetMapping("/{id}")
    @Operation(summary = "获取用户信息")
    public Result<UserRpcDTO> getById(@PathVariable Long id) {
        return Result.ok(sysUserService.getById(id));
    }
}
