package com.yolen.auth.controller;

import com.yolen.auth.dto.LoginDTO;
import com.yolen.auth.service.IAuthService;
import com.yolen.common.core.response.Result;
import com.yolen.common.core.enums.ResultCodeEnum;
import com.yolen.common.core.util.JwtUtil;
import com.yolen.common.core.util.RequestUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 登录控制器 — 登录 / 获取用户信息 / 退出
 */
@RestController
@RequestMapping("/")
@RequiredArgsConstructor
@Tag(name = "登录管理", description = "登录相关接口")
public class LoginController {

    private final IAuthService authService;
    private final JwtUtil jwtUtil;

    @PostMapping("login")
    @Operation(summary = "用户登录")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO loginDTO) {
        Map<String, Object> data = authService.login(loginDTO.getUsername(), loginDTO.getPassword());
        return Result.ok(data);
    }

    @GetMapping("info")
    @Operation(summary = "获取当前用户信息")
    public Result<String> info(HttpServletRequest request) {
        String token = RequestUtil.getToken(request);
        if (token == null || !jwtUtil.validateToken(token)) {
            return Result.fail(ResultCodeEnum.UNAUTHORIZED);
        }
        return Result.ok(jwtUtil.getUserId(token));
    }

    @PostMapping("logout")
    @Operation(summary = "用户退出")
    public Result<Void> logout() {
        String userId = RequestUtil.getCurrentUserId();
        if (userId != null) {
            authService.logout(Long.valueOf(userId));
        }
        return Result.ok();
    }
}
