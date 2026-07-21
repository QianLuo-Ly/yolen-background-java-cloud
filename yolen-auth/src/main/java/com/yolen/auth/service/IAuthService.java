package com.yolen.auth.service;

import com.yolen.auth.dto.AuthLoginDTO;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 认证服务接口 — 登录 / 退出 / 刷新令牌
 */
public interface IAuthService {

    /**
     * 用户登录，校验用户名密码并签发双Token、缓存权限、记录日志
     * @param authLoginDTO 登录请求（含用户名、密码、可选经纬度）
     * @param request      HTTP 请求（用于获取客户端 IP）
     * @return accessToken、refreshToken、userId、username、nickname
     */
    Map<String, Object> login(AuthLoginDTO authLoginDTO, HttpServletRequest request);

    /**
     * 刷新令牌，校验RefreshToken并轮转签发新的双Token
     * @param refreshToken 刷新令牌
     * @return 新的 accessToken、refreshToken
     */
    Map<String, Object> refresh(String refreshToken);

    /**
     * 用户退出，清除 Redis 中的 token 和权限缓存
     * @param userId 用户 ID
     */
    void logout(Long userId);
}
