package com.yolen.system.sys.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 角色状态枚举
 **/
@Getter
@AllArgsConstructor
public enum RoleStatusEnum {

    ENABLED(0, "启用"),
    DISABLED(1, "禁用");

    /** 状态码 */
    @EnumValue
    private final int code;

    /** 描述 */
    private final String desc;
}
