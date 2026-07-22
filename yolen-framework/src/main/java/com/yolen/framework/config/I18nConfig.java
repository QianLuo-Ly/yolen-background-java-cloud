package com.yolen.framework.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * @Author: YoLen
 * @Date: 2026/07/22 10:00
 * @Describe: 国际化配置 — 基于 Accept-Language 请求头自动切换语言
 * <p>
 * 支持语言：zh_CN（中文，默认）、en_US（英文）
 * 消息文件按领域拆分：classpath:i18n/error（状态码）、classpath:i18n/exception（异常消息）
 * 新增业务模块可在自身 resources/i18n/ 下创建独立文件，并在下方 BASENAMES 中追加
 */
@Configuration
public class I18nConfig {

    private static final String[] BASENAMES = {
            "classpath:i18n/error",
            "classpath:i18n/exception"
    };

    /** 缓存时间（秒），开发环境建议设为 0 以实时生效 */
    private static final long CACHE_SECONDS = 3600;

    /** 默认语言 */
    private static final Locale DEFAULT_LOCALE = Locale.CHINA;

    /** 支持的语言列表 */
    private static final List<Locale> SUPPORTED_LOCALES = List.of(Locale.CHINA, Locale.ENGLISH);

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource source = new ReloadableResourceBundleMessageSource();
        source.setBasenames(BASENAMES);
        source.setDefaultEncoding(StandardCharsets.UTF_8.name());
        source.setCacheSeconds((int) CACHE_SECONDS);
        return source;
    }

    @Bean
    public AcceptHeaderLocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver resolver = new AcceptHeaderLocaleResolver();
        resolver.setDefaultLocale(DEFAULT_LOCALE);
        resolver.setSupportedLocales(SUPPORTED_LOCALES);
        return resolver;
    }
}
