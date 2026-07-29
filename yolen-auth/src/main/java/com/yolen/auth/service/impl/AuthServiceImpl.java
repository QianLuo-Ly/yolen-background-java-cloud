package com.yolen.auth.service.impl;

import com.yolen.api.dto.SysUserAuthRpcDTO;
import com.yolen.api.service.SysRoleRpcService;
import com.yolen.api.service.SysUserRpcService;
import com.yolen.auth.dto.AuthLoginDTO;
import com.yolen.auth.service.IAuthService;
import com.yolen.auth.async.LoginLogAsyncService;
import com.yolen.framework.config.properties.CacheProperties;
import com.yolen.framework.config.properties.JwtProperties;
import com.yolen.common.enums.UserStatusEnum;
import com.yolen.framework.exception.BadRequestException;
import com.yolen.framework.exception.BusinessException;
import com.yolen.framework.exception.ForbiddenException;
import com.yolen.common.util.BCryptUtils;
import com.yolen.framework.util.JwtUtils;
import com.yolen.framework.util.RedisUtils;
import com.yolen.framework.util.RequestUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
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
 * @Describe: 认证服务实现 — 登录校验(通过RPC) / 防暴力破解 / token管理 / 权限缓存
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {

    /** 用户 RPC 服务 */
    @DubboReference
    private SysUserRpcService sysUserRpcService;

    /** 角色 RPC 服务 */
    @DubboReference
    private SysRoleRpcService sysRoleRpcService;

    /** JWT 工具类 */
    private final JwtUtils jwtUtils;

    /** JWT 配置 */
    private final JwtProperties jwtProperties;

    /** 缓存配置 */
    private final CacheProperties cacheProperties;

    /** Redis 工具类 */
    private final RedisUtils redisUtils;

    /** 登录日志异步服务 */
    private final LoginLogAsyncService loginLogAsyncService;

    // ==================== 认证 ====================

    /**
     * 用户登录认证，通过 RPC 查询用户、校验状态、签发 JWT、缓存权限、记录日志
     * @param authLoginDTO 登录请求（含用户名、密码、可选经纬度）
     * @param request      HTTP 请求（用于获取客户端 IP）
     * @return token、userId、username、nickname
     */
    @Override
    public Map<String, Object> login(AuthLoginDTO authLoginDTO, HttpServletRequest request) {
        String username = authLoginDTO.getUsername();
        String password = authLoginDTO.getPassword();
        // 1. 防暴力破解：检查是否已被锁定
        checkLoginLocked(username);

        // 2. 通过RPC查询用户（含密码哈希）
        SysUserAuthRpcDTO user;
        try {
            user = sysUserRpcService.getByUsernameForAuth(username);
        } catch (Exception e) {
            throw new BusinessException("系统服务暂不可用，请稍后重试");
        }
        if (user == null) {
            recordLoginFailure(username);
            throw new BadRequestException("用户名或密码错误");
        }

        // 3. 密码校验
        if (!BCryptUtils.matches(password, user.getPassword())) {
            recordLoginFailure(username);
            throw new BadRequestException("用户名或密码错误");
        }

        // 4. 状态校验
        if (UserStatusEnum.DISABLED.equals(user.getStatus())) {
            throw new ForbiddenException("账号已被禁用");
        }

        // 5. 登录成功，清除失败计数
        clearLoginFailure(username);

        // 6. 生成双JWT令牌，存入Redis
        String userId = String.valueOf(user.getId());
        String accessToken = jwtUtils.generateToken(userId, user.getUsername());
        String refreshToken = jwtUtils.generateRefreshToken(userId, user.getUsername());
        redisUtils.set(cacheProperties.getTokenKey() + userId, accessToken,
                jwtProperties.getExpire(), TimeUnit.MILLISECONDS);
        redisUtils.set(cacheProperties.getRefreshTokenKey() + userId, refreshToken,
                jwtProperties.getRefreshExpire(), TimeUnit.MILLISECONDS);

        // 7. 通过Dubbo RPC获取用户权限，缓存到Redis（过期时间独立于JWT）
        Set<String> perms;
        try {
            perms = sysRoleRpcService.getUserPermissions(user.getId());
        } catch (Exception e) {
            log.error("获取用户权限失败", e);
            throw new BusinessException("系统服务暂不可用，请稍后重试");
        }
        if (perms != null && !perms.isEmpty()) {
            redisUtils.set(cacheProperties.getPermsKey() + userId, String.join(",", perms),
                    cacheProperties.getPermTtl(), TimeUnit.SECONDS);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("accessToken", accessToken);
        result.put("refreshToken", refreshToken);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());

        // 8. 记录登录日志（异步，不影响登录流程）
        String ip = RequestUtils.getClientIp();
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        }
        loginLogAsyncService.recordLoginLog(
                user.getId(), username, ip,
                authLoginDTO.getLongitude(), authLoginDTO.getLatitude());

        return result;
    }

    /**
     * 刷新令牌，校验RefreshToken合法性后轮转签发新的双Token
     * @param refreshToken 刷新令牌
     * @return 新的 accessToken、refreshToken
     */
    @Override
    public Map<String, Object> refresh(String refreshToken) {
        // 1. 基本校验：签名、过期
        if (jwtUtils.isTokenInvalid(refreshToken)) {
            throw new BadRequestException("RefreshToken无效或已过期，请重新登录");
        }

        // 2. 类型校验：必须是RefreshToken
        if (!jwtUtils.isRefreshToken(refreshToken)) {
            throw new BadRequestException("令牌类型错误");
        }

        // 3. 提取用户信息
        String userId = jwtUtils.getUserId(refreshToken);
        String username = jwtUtils.getUsername(refreshToken);
        if (userId == null) {
            throw new BadRequestException("RefreshToken无效");
        }

        // 4. 校验Redis中的RefreshToken是否一致（防止已吊销的旧token被重用）
        String cached = redisUtils.get(cacheProperties.getRefreshTokenKey() + userId);
        if (cached == null || !cached.equals(refreshToken)) {
            throw new BadRequestException("RefreshToken已失效，请重新登录");
        }

        // 5. 轮转：签发新的双Token并更新Redis
        String newAccessToken = jwtUtils.generateToken(userId, username);
        String newRefreshToken = jwtUtils.generateRefreshToken(userId, username);
        redisUtils.set(cacheProperties.getTokenKey() + userId, newAccessToken,
                jwtProperties.getExpire(), TimeUnit.MILLISECONDS);
        redisUtils.set(cacheProperties.getRefreshTokenKey() + userId, newRefreshToken,
                jwtProperties.getRefreshExpire(), TimeUnit.MILLISECONDS);

        Map<String, Object> result = new HashMap<>();
        result.put("accessToken", newAccessToken);
        result.put("refreshToken", newRefreshToken);
        return result;
    }

    /**
     * 用户登出，清除 Redis 中的 AccessToken、RefreshToken 和权限缓存
     * @param userId 用户 ID
     */
    @Override
    public void logout(Long userId) {
        redisUtils.delete(cacheProperties.getTokenKey() + userId);
        redisUtils.delete(cacheProperties.getRefreshTokenKey() + userId);
        redisUtils.delete(cacheProperties.getPermsKey() + userId);
    }

    // ==================== 防暴力破解 ====================

    /** 递进锁定时长（秒）：第1次5分钟 → 第2次10分钟 → 第3次30分钟 → 第4次及以上1小时 */
    private static final long[] LOCK_DURATIONS = {300, 600, 1800, 3600};

    /** 锁定轮次 key 过期时间（24小时，超过后自动重置递进级别） */
    private static final long LOCK_LEVEL_TTL = 86400;

    /**
     * 检查账号是否被锁定，被锁则抛异常
     * @param username 用户名
     */
    private void checkLoginLocked(String username) {
        String lockKey = cacheProperties.getLoginLockKey() + username;
        if (redisUtils.hasKey(lockKey)) {
            long remain = redisUtils.getExpire(lockKey, TimeUnit.SECONDS);
            throw new ForbiddenException("账号已被锁定，请" + formatDuration(remain) + "后重试");
        }
    }

    /**
     * 记录登录失败，每达到阈值触发一次递进锁定（5min/10min/30min/1h）
     * @param username 用户名
     */
    private void recordLoginFailure(String username) {
        String failKey = cacheProperties.getLoginFailKey() + username;
        Long count = redisUtils.incr(failKey);
        if (count == 1) {
            redisUtils.expire(failKey, cacheProperties.getLoginFailWindow(), TimeUnit.SECONDS);
        }
        if (count >= cacheProperties.getLoginFailMax()) {
            // 累计锁定轮次 +1，取对应时长
            String levelKey = cacheProperties.getLoginLockLevelKey() + username;
            Long level = redisUtils.incr(levelKey);
            if (level == 1) {
                redisUtils.expire(levelKey, LOCK_LEVEL_TTL, TimeUnit.SECONDS);
            }
            int index = (int) Math.min(level - 1, LOCK_DURATIONS.length - 1);
            long lockSeconds = LOCK_DURATIONS[index];

            String lockKey = cacheProperties.getLoginLockKey() + username;
            redisUtils.set(lockKey, String.valueOf(level), lockSeconds, TimeUnit.SECONDS);
            redisUtils.delete(failKey);
        }
    }

    /**
     * 登录成功，清除失败计数和锁定轮次
     * @param username 用户名
     */
    private void clearLoginFailure(String username) {
        redisUtils.delete(cacheProperties.getLoginFailKey() + username);
        redisUtils.delete(cacheProperties.getLoginLockLevelKey() + username);
    }

    /**
     * 将秒数格式化为可读时长（如“5分钟”“1小时20分钟”）
     * @param seconds 秒数
     * @return 可读时长字符串
     */
    private String formatDuration(long seconds) {
        if (seconds <= 0) {
            return "1秒";
        }
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;
        StringBuilder sb = new StringBuilder();
        if (hours > 0) {
            sb.append(hours).append("小时");
        }
        if (minutes > 0) {
            sb.append(minutes).append("分钟");
        }
        if (hours == 0 && minutes == 0) {
            sb.append(secs).append("秒");
        }
        return sb.toString();
    }
}
