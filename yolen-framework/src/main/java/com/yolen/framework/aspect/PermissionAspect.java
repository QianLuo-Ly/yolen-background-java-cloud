package com.yolen.framework.aspect;

import com.yolen.framework.annotation.RequirePermission;
import com.yolen.framework.config.properties.CacheProperties;
import com.yolen.framework.exception.ForbiddenException;
import com.yolen.framework.util.RedisUtil;
import com.yolen.framework.util.RequestUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 权限校验切面 — 从Redis读取缓存权限，与@RequirePermission对比
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class PermissionAspect {

    /** 缓存配置 */
    private final CacheProperties cacheProperties;

    /** Redis 工具类 */
    private final RedisUtil redisUtil;

    /**
     * 权限校验环绕通知，从请求头获取当前用户，从 Redis 读取权限集合，与注解声明的权限进行比对
     * @param pjp               切点
     * @param requirePermission  @RequirePermission 注解实例
     * @return 原方法返回值
     */
    @Around("@annotation(requirePermission)")
    public Object check(ProceedingJoinPoint pjp, RequirePermission requirePermission) throws Throwable {
        // 1. 从请求头获取当前用户ID
        String userId = RequestUtil.getCurrentUserId();
        if (userId == null) {
            throw new ForbiddenException("未登录");
        }

        // 2. 注解为空则放行
        String required = requirePermission.value();
        if (required.isEmpty()) {
            return pjp.proceed();
        }

        // 3. 从Redis读取用户权限集合
        Set<String> perms = getUserPermissions(userId);
        if (perms.isEmpty()) {
            throw new ForbiddenException("无权限访问");
        }

        // 4. 对比权限：requireAll=true需全部匹配，false任意一个即可
        String[] needed = required.split(",");
        boolean has;
        if (requirePermission.requireAll()) {
            for (String perm : needed) {
                if (!perms.contains(perm.trim())) {
                    throw new ForbiddenException("无权限访问");
                }
            }
        } else {
            has = false;
            for (String perm : needed) {
                if (perms.contains(perm.trim())) {
                    has = true;
                    break;
                }
            }
            if (!has) {
                throw new ForbiddenException("无权限访问");
            }
        }

        return pjp.proceed();
    }

    /**
     * 从Redis获取用户权限，逗号分隔字符串 → Set
     * @param userId 用户ID
     * @return 权限标识集合
     */
    private Set<String> getUserPermissions(String userId) {
        String cached = redisUtil.get(cacheProperties.getPermsKey() + userId);
        if (cached == null || cached.isEmpty()) {
            return Collections.emptySet();
        }
        return Set.of(cached.split(","));
    }
}
