package com.yolen.common.core.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.yolen.common.core.enums.MaskTypeEnum;
import com.yolen.common.core.serializer.MaskSerializer;

import java.lang.annotation.*;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 数据脱敏注解，标注在 String 字段上，Jackson 序列化时自动脱敏
 * <pre>
 *     // 手机号自动脱敏：138****5678
 *     {@code @Mask(type = MaskTypeEnum.MOBILE)}
 *     private String phone;
 *
 *     // 自定义脱敏：保留前2后3
 *     {@code @Mask(type = MaskTypeEnum.CUSTOM, prefixLen = 2, suffixLen = 3)}
 *     private String customField;
 * </pre>
 **/
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@JacksonAnnotationsInside
@JsonSerialize(using = MaskSerializer.class)
public @interface Mask {

    /** 脱敏类型，默认手机号 */
    MaskTypeEnum type() default MaskTypeEnum.MOBILE;

    /** 自定义脱敏时，前面保留的字符数（仅 CUSTOM 类型生效） */
    int prefixLen() default 3;

    /** 自定义脱敏时，后面保留的字符数（仅 CUSTOM 类型生效） */
    int suffixLen() default 4;
}
