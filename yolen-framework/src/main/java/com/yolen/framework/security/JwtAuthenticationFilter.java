package com.yolen.framework.security;

import com.yolen.framework.config.properties.CacheProperties;
import com.yolen.framework.util.JwtUtils;
import com.yolen.framework.util.RedisUtils;
import com.yolen.framework.util.RequestUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: JWT 认证过滤器——从请求头提取 Bearer token，校验后设置 Spring Security 上下文
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    /** JWT 工具类 */
    private final JwtUtils jwtUtils;

    /** Redis 工具类 */
    private final RedisUtils redisUtils;

    /** 缓存配置 */
    private final CacheProperties cacheProperties;

    /**
     * 解析请求 Bearer token，校验签名与有效期后从 Redis 加载权限并设置 Security 上下文
     * @param request HTTP请求
     * @param response HTTP响应
     * @param filterChain 过滤器链
     * @throws ServletException 过滤器异常
     * @throws IOException IO异常
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        String token = extractToken(request);

        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // 校验 token 签名与过期，并拒绝 RefreshToken 用作访问凭证
        if (jwtUtils.isTokenInvalid(token) || jwtUtils.isRefreshToken(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        String userId = jwtUtils.getUserId(token);
        if (userId == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // 校验 AccessToken 在 Redis 中仍有效（登录/刷新时写入，登出时删除、新登录会覆盖）
        // 校验失败视为已登出或已被顶号，不建立认证上下文，由 Security 层返回 401
        if (!isAccessTokenValid(userId, token)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 从 Redis 加载用户权限，构建认证上下文
        Set<SimpleGrantedAuthority> authorities = loadAuthorities(userId);
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userId, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);

        filterChain.doFilter(request, response);
    }

    /**
     * 从 Authorization 头提取 Bearer 后的 token
     * @param request HTTP请求
     * @return token字符串，未找到返回null
     */
    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(RequestUtils.HEADER_AUTHORIZATION);
        if (StringUtils.hasText(header) && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length());
        }
        return null;
    }

    /**
     * 校验 AccessToken 与 Redis 中缓存的值一致（单端登录：新登录会覆盖旧 Token，旧 Token 立即失效）
     * Redis 异常时按校验失败处理（安全优先，拒绝请求）
     * @param userId 用户ID
     * @param token  请求携带的 AccessToken
     * @return true=有效
     */
    private boolean isAccessTokenValid(String userId, String token) {
        try {
            String cached = redisUtils.get(cacheProperties.getTokenKey() + userId);
            return token.equals(cached);
        } catch (Exception e) {
            log.warn("校验 AccessToken 缓存失败，userId={}", userId, e);
            return false;
        }
    }

    /**
     * 从 Redis 加载用户权限标识集合
     * @param userId 用户ID
     * @return 权限集合
     */
    private Set<SimpleGrantedAuthority> loadAuthorities(String userId) {
        try {
            String cached = redisUtils.get(cacheProperties.getPermsKey() + userId);
            if (cached == null || cached.isEmpty()) {
                return Collections.emptySet();
            }
            return Arrays.stream(cached.split(","))
                    .filter(StringUtils::hasText)
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toSet());
        } catch (Exception e) {
            log.debug("加载用户 {} 权限缓存失败: {}", userId, e.getMessage());
            return Collections.emptySet();
        }
    }
}
