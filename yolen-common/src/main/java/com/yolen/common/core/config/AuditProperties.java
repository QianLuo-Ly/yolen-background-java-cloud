package com.yolen.common.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 操作审计配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "audit")
public class AuditProperties {

    /** 未登录时的默认操作人 */
    private String defaultOperator = "system";
}
