package com.yolen.common.core.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: API文档配置
 **/
@Configuration
public class SpringDocConfig {

    @Value("${springdoc.info.title:YoLen Cloud API}")
    private String title;

    @Value("${springdoc.info.version:1.0.0}")
    private String version;

    @Value("${springdoc.info.description:YoLen 分布式微服务后台接口文档}")
    private String description;

    @Value("${springdoc.info.contact-name:YoLen}")
    private String contactName;

    @Value("${springdoc.info.contact-email:yolen@1079468778.com}")
    private String contactEmail;

    /**
     * 构建 OpenAPI 文档信息 Bean，包含 Bearer Token 认证方案<br/>
     * Swagger UI 右上角会出现「Authorize」按钮，点击后粘贴 JWT Token 即可测试受保护接口
     *
     * @return OpenAPI 实例
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(title)
                        .version(version)
                        .description(description)
                        .contact(new Contact()
                                .name(contactName)
                                .email(contactEmail)))
                .addSecurityItem(new SecurityRequirement().addList("Bearer"))
                .components(new Components()
                        .addSecuritySchemes("Bearer",
                                new SecurityScheme()
                                        .name("Bearer")
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}
