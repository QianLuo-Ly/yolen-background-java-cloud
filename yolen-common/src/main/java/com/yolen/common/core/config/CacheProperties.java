package com.yolen.common.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 缓存Key前缀配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "cache")
public class CacheProperties {

    /** Token缓存前缀 */
    private String tokenKey = "auth:token:";

    /** 权限缓存前缀 */
    private String permsKey = "auth:perms:";
}
