package com.yolen.framework.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 缓存Key前缀与TTL配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "cache")
public class CacheProperties {

    /** AccessToken缓存前缀 */
    private String tokenKey = "auth:token:";

    /** RefreshToken缓存前缀 */
    private String refreshTokenKey = "auth:refresh-token:";

    /** 权限缓存前缀 */
    private String permsKey = "auth:perms:";

    /** 登录失败计数前缀 */
    private String loginFailKey = "auth:login:fail:";

    /** 登录锁定前缀 */
    private String loginLockKey = "auth:login:lock:";

    /** 登录锁定轮次前缀（记录累计被锁次数，用于递进锁定时长） */
    private String loginLockLevelKey = "auth:login:lock-level:";

    /** 权限缓存过期时间（秒），默认30分钟，应短于JWT过期时间 */
    private long permTtl = 1800;

    /** 登录失败最大次数 */
    private int loginFailMax = 5;

    /** 登录失败计数窗口（秒） */
    private long loginFailWindow = 900;

    /** 登录锁定时间（秒） */
    private long loginLockTtl = 900;
}
