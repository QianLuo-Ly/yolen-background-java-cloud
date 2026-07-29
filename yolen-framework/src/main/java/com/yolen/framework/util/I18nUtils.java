package com.yolen.framework.util;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * @Author: YoLen
 * @Date: 2026/07/22 10:00
 * @Describe: 国际化消息工具类 — 根据 Accept-Language 请求头自动解析多语言消息
 * <p>
 * 使用方式：
 * {@code I18nUtil.getMessage("user.notFound")}
 * {@code I18nUtil.getMessage(ResultCodeEnum.SUCCESS.name(), ResultCodeEnum.SUCCESS.getMsg())}
 * {@code I18nUtil.getMessage("user.exists", "用户不存在")}
 */
@Component
public class I18nUtils {

    private static MessageSource messageSource;

    @Resource
    private MessageSource injectedMessageSource;

    @PostConstruct
    public void init() {
        I18nUtils.messageSource = injectedMessageSource;
    }

    /**
     * 根据 key 解析国际化消息
     * @param key  消息 key
     * @param args 占位符参数（可选）
     * @return 国际化消息，未找到时返回 key 本身
     */
    public static String getMessage(String key, Object... args) {
        return resolve(key, null, args);
    }

    /**
     * 根据 key 解析国际化消息，带默认值兜底
     * @param key            消息 key
     * @param defaultMessage 默认消息
     * @param args           占位符参数（可选）
     * @return 国际化消息
     */
    public static String getMessage(String key, String defaultMessage, Object... args) {
        return resolve(key, defaultMessage, args);
    }

    /**
     * 获取当前请求的 Locale
     */
    public static Locale getCurrentLocale() {
        return LocaleContextHolder.getLocale();
    }

    private static String resolve(String key, String defaultMessage, Object... args) {
        if (messageSource == null) {
            return defaultMessage != null ? defaultMessage : key;
        }
        try {
            return messageSource.getMessage(key, args, defaultMessage, getCurrentLocale());
        } catch (Exception e) {
            return defaultMessage != null ? defaultMessage : key;
        }
    }
}
