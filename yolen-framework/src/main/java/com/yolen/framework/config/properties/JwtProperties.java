package com.yolen.framework.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: JWT配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /** JWT签名密钥 */
    private String secret = "YoLen2024SecretKeyForJwtTokenGenerationMustBeLongEnough";

    /** 令牌过期时间（毫秒） */
    private long expire = 604800000L;

    /** 签名算法 */
    private String algorithm = "HmacSHA256";
}
