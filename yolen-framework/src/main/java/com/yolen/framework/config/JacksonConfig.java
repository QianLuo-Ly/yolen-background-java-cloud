package com.yolen.framework.config;

import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.yolen.common.util.DateUtils;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @Author: YoLen
 * @Date: 2026/07/06 10:48
 * @Describe: Jackson 全局配置 — LocalDateTime 统一使用 yyyy-MM-dd HH:mm:ss（无 T）
 */
@Configuration
public class JacksonConfig {

    private static final String DATE_TIME_PATTERN = DateUtils.DATETIME_PATTERN;

    /**
     * 全局 LocalDateTime 序列化/反序列化自定义配置
     * @return Jackson构建器自定义器
     */
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer localDateTimeCustomizer() {
        return builder -> builder
                .serializerByType(LocalDateTime.class, new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(DATE_TIME_PATTERN)))
                .deserializerByType(LocalDateTime.class, new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern(DATE_TIME_PATTERN)));
    }
}
