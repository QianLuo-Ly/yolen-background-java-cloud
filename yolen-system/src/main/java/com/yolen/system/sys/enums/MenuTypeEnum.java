package com.yolen.system.sys.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 菜单类型枚举
 **/
@Getter
@AllArgsConstructor
public enum MenuTypeEnum {

    CATALOG(0, "目录"),
    MENU(1, "菜单"),
    BUTTON(2, "按钮");

    /** 类型码 */
    @EnumValue
    private final int code;

    /** 描述 */
    private final String desc;
}
