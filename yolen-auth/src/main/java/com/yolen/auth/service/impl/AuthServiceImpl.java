package com.yolen.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yolen.api.service.SysRoleRpcService;
import com.yolen.auth.entity.SysUserEntity;
import com.yolen.auth.mapper.SysUserMapper;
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
 * @Describe: 认证服务实现 — 登录校验 / token管理 / 权限缓存
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl extends ServiceImpl<SysUserMapper, SysUserEntity> implements IAuthService {

    @DubboReference
    private SysRoleRpcService sysRoleRpcService;

    private final JwtUtil jwtUtil;
    private final JwtProperties jwtProperties;
    private final CacheProperties cacheProperties;
    private final RedisUtil redisUtil;

    /**
     * 用户登录认证<br/>
     * 校验用户名密码 → 检查账号状态 → 签发 JWT 令牌并缓存到 Redis →<br/>
     * 通过 Dubbo RPC 获取用户权限集合并缓存
     *
     * @param username 用户名
     * @param password 明文密码
     * @return 包含 token、userId、username、nickname 的 Map
     * @throws BadRequestException 用户名或密码错误
     * @throws ForbiddenException  账号已被禁用
     */
    @Override
    public Map<String, Object> login(String username, String password) {
        // 1. 查询用户
        SysUserEntity user = this.getOne(new LambdaQueryWrapper<SysUserEntity>()
                .eq(SysUserEntity::getUsername, username));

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
