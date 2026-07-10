package com.yolen.system.sys.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: 字典状态枚举
 **/
@Getter
@AllArgsConstructor
public enum DictStatusEnum {

    ENABLED(0, "启用"),
    DISABLED(1, "禁用");

    /** 状态码 */
    @EnumValue
    private final int code;

    /** 描述 */
    private final String desc;
}
