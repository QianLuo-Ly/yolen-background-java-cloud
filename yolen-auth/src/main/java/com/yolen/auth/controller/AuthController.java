package com.yolen.auth.controller;

import com.yolen.auth.dto.AuthLoginDTO;
import com.yolen.auth.service.IAuthService;
import com.yolen.common.response.Result;
import com.yolen.common.enums.ResultCodeEnum;
import com.yolen.framework.util.JwtUtils;
import com.yolen.framework.util.RequestUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 登录控制器 — 登录 / 刷新令牌 / 获取用户信息 / 退出
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "auth-登录管理", description = "登录相关接口")
public class AuthController {

    /** 认证服务 */
    private final IAuthService authService;

    /** JWT 工具类 */
    private final JwtUtils jwtUtils;

    /**
     * 用户登录
     * @param authLoginDTO 登录参数
     * @param request HTTP 请求
     * @return 登录结果（含 token）
     */
    @PostMapping("login")
    @Operation(summary = "用户登录")
    public Result<Map<String, Object>> login(@Valid @RequestBody AuthLoginDTO authLoginDTO, HttpServletRequest request) {
        Map<String, Object> data = authService.login(authLoginDTO, request);
        return Result.ok(data);
    }

    /**
     * 刷新令牌，用RefreshToken换取新的双Token
     * @param refreshToken 刷新令牌
     * @return 新的 accessToken、refreshToken
     */
    @PostMapping("refresh")
    @Operation(summary = "刷新令牌")
    public Result<Map<String, Object>> refresh(@RequestParam String refreshToken) {
        Map<String, Object> data = authService.refresh(refreshToken);
        return Result.ok(data);
    }

    /**
     * 获取当前登录用户信息
     * @param request HTTP 请求
     * @return 用户 ID
     */
    @GetMapping("info")
    @Operation(summary = "获取当前用户信息")
    public Result<String> info(HttpServletRequest request) {
        String token = RequestUtils.getToken(request);
        if (token == null || jwtUtils.isTokenInvalid(token) || jwtUtils.isRefreshToken(token)) {
            return Result.fail(ResultCodeEnum.UNAUTHORIZED);
        }
        return Result.ok(jwtUtils.getUserId(token));
    }

    /**
     * 用户退出登录
     * @return 操作结果
     */
    @PostMapping("logout")
    @Operation(summary = "用户退出")
    public Result<Void> logout() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof String userId) {
            authService.logout(Long.valueOf(userId));
        }
        return Result.ok();
    }
}
