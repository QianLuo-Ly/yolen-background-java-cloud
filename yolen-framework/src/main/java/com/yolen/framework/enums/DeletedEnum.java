package com.yolen.framework.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 逻辑删除状态枚举（归属 framework 层，供所有业务模块共用）
 */
@Getter
@AllArgsConstructor
public enum DeletedEnum {

    NORMAL(0, "正常"),
    DELETED(1, "已删除");

    /** 状态码 */
    @EnumValue
    private final int code;

    /** 描述 */
    private final String desc;
}
