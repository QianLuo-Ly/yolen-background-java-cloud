package com.yolen.common.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 逻辑删除状态枚举
 **/
@Getter
@AllArgsConstructor
public enum DeletedEnum {

    NORMAL(0, "正常"),
    DELETED(1, "已删除");

    @EnumValue
    private final int code;
    private final String desc;
}
