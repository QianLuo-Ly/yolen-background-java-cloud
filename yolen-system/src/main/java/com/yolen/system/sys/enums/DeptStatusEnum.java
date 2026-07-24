package com.yolen.system.sys.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 部门状态枚举
 * @Author: YoLen
 * @Date: 2026-07-24 15:52
 */
@Getter
@AllArgsConstructor
public enum DeptStatusEnum {

    /** 正常 */
    ENABLED(0, "正常"),
    /** 禁用 */
    DISABLED(1, "禁用");

    /** 状态码 */
    @EnumValue
    private final int code;

    /** 描述 */
    private final String desc;
}
