package com.yolen.system.sys.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 数据权限枚举
 * @Author: YoLen
 * @Date: 2026-07-24 15:52
 */
@Getter
@AllArgsConstructor
public enum DataScopeEnum {

    /** 全部数据 */
    ALL(0, "全部数据"),
    /** 本部门及子部门 */
    DEPT_AND_CHILD(1, "本部门及子部门"),
    /** 仅本部门 */
    DEPT(2, "仅本部门"),
    /** 仅本人 */
    SELF(3, "仅本人");

    /** 权限码 */
    @EnumValue
    private final int code;

    /** 描述 */
    private final String desc;
}
