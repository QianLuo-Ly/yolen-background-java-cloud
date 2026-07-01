package com.yolen.common.core.annotation;

import java.lang.annotation.*;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 权限校验注解
 **/
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {

    String value() default "";

    boolean requireAll() default true;
}
