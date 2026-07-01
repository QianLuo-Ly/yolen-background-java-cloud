package com.yolen.common.core.util;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: Spring上下文工具
 **/
@Component
@RequiredArgsConstructor
public class SpringContextUtil {

    private static SpringContextUtil instance;

    private final ApplicationContext applicationContext;

    @PostConstruct
    private void init() {
        SpringContextUtil.instance = this;
    }

    /**
     * 按类型获取 Spring Bean
     *
     * @param clazz Bean 类型
     * @param <T>   泛型
     * @return Bean 实例，不存在时返回 null
     */
    public static <T> T getBean(Class<T> clazz) {
        try {
            return instance.applicationContext.getBean(clazz);
        } catch (BeansException e) {
            return null;
        }
    }

    /**
     * 按名称获取 Spring Bean
     *
     * @param name Bean 名称
     * @return Bean 实例，不存在时返回 null
     */
    public static Object getBean(String name) {
        try {
            return instance.applicationContext.getBean(name);
        } catch (BeansException e) {
            return null;
        }
    }

    /**
     * 读取配置项
     *
     * @param key 配置键
     * @return 配置值，不存在时返回 null
     */
    public static String getProperty(String key) {
        return instance.applicationContext.getEnvironment().getProperty(key);
    }

    /**
     * 获取当前激活的 Spring Profile
     *
     * @return profile 名称，无激活配置时返回 "default"
     */
    public static String getActiveProfile() {
        String[] profiles = instance.applicationContext.getEnvironment().getActiveProfiles();
        return profiles.length > 0 ? profiles[0] : "default";
    }
}
