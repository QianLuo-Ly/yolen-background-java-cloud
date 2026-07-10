package com.yolen.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 数据脱敏类型枚举
 */
@Getter
@AllArgsConstructor
public enum MaskTypeEnum {

    /** 手机号：保留前3后4，138****5678 */
    MOBILE("手机号"),

    /** 邮箱：保留前2字符和@后域名，zh****@qq.com */
    EMAIL("邮箱"),

    /** 身份证：保留前4后4，1101********1234 */
    ID_CARD("身份证"),

    /** 姓名：保留姓，名用*替代，张* / 欧阳* */
    NAME("姓名"),

    /** 银行卡：保留前4后4，6222********7890 */
    BANK_CARD("银行卡"),

    /** 地址：保留前6后4，北京市朝阳区****8号 */
    ADDRESS("地址"),

    /** 自定义：通过 prefixLen / suffixLen 控制保留位数 */
    CUSTOM("自定义");

    /** 描述 */
    private final String description;
}
