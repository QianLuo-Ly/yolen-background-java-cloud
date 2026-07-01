package com.yolen.auth.service.impl;

import com.yolen.api.dto.SysUserAuthRpcDTO;
import com.yolen.api.service.SysRoleRpcService;
import com.yolen.api.service.SysUserRpcService;
import com.yolen.auth.service.IAuthService;
import com.yolen.common.core.config.CacheProperties;
import com.yolen.common.core.config.JwtProperties;
import com.yolen.common.core.enums.UserStatusEnum;
import com.yolen.common.core.exception.BadRequestException;
import com.yolen.common.core.exception.ForbiddenException;
import com.yolen.common.core.util.BCryptUtil;
import com.yolen.common.core.util.JwtUtil;
import com.yolen.common.core.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 认证服务实现 — 登录校验(通过RPC) / token管理 / 权限缓存
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    @DubboReference
    private SysUserRpcService sysUserRpcService;

    @DubboReference
    private SysRoleRpcService sysRoleRpcService;

    private final JwtUtil jwtUtil;
    private final JwtProperties jwtProperties;
    private final CacheProperties cacheProperties;
    private final RedisUtil redisUtil;

    // ==================== 认证 ====================

    /**
     * 用户登录认证<br/>
     * 通过 Dubbo RPC 调用 system 服务查询用户 → 校验密码 → 检查状态 → 签发 JWT → 缓存权限
     */
    @Override
    public Map<String, Object> login(String username, String password) {
        // 1. 通过RPC查询用户（含密码哈希）
        SysUserAuthRpcDTO user = sysUserRpcService.getByUsernameForAuth(username);
        if (user == null) {
            throw new BadRequestException("用户名或密码错误");
        }

        // 2. 密码校验
        if (!BCryptUtil.matches(password, user.getPassword())) {
            throw new BadRequestException("用户名或密码错误");
        }

        // 3. 状态校验
        if (UserStatusEnum.DISABLED.equals(user.getStatus())) {
            throw new ForbiddenException("账号已被禁用");
        }

        // 4. 生成JWT令牌，存入Redis
        String token = jwtUtil.generateToken(String.valueOf(user.getId()));
        redisUtil.set(cacheProperties.getTokenKey() + user.getId(), token, jwtProperties.getExpire(), TimeUnit.MILLISECONDS);

        // 5. 通过Dubbo RPC获取用户权限，缓存到Redis
        Set<String> perms = sysRoleRpcService.getUserPermissions(user.getId());
        if (perms != null && !perms.isEmpty()) {
            redisUtil.set(cacheProperties.getPermsKey() + user.getId(), String.join(",", perms),
                    jwtProperties.getExpire(), TimeUnit.MILLISECONDS);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());
        return result;
    }

    /**
     * 用户登出<br/>
     * 清除 Redis 中的 Token 和权限缓存
     *
     * @param userId 用户 ID
     */
    @Override
    public void logout(Long userId) {
        redisUtil.delete(cacheProperties.getTokenKey() + userId);
        redisUtil.delete(cacheProperties.getPermsKey() + userId);
    }
}
