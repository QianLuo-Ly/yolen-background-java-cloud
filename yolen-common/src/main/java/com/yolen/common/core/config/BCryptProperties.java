package com.yolen.common.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: BCrypt密码编码配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "bcrypt")
public class BCryptProperties {

    /** 密码编码强度 */
    private int strength = 12;
}
