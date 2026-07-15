package com.yolen.framework.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 慢SQL检测配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "sql")
public class SlowSqlProperties {

    /** 慢SQL阈值（毫秒） */
    private long slowThresholdMs = 1500;
}
