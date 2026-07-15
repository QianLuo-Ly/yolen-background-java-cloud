package com.yolen.framework.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 安全白名单配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {

    /** 无需认证即可访问的路径列表 */
    private List<String> ignorePaths = new ArrayList<>();
}
