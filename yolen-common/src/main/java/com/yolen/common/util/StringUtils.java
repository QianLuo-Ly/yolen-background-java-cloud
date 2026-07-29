package com.yolen.common.util;

import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.IdUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 字符串工具类（补充 commons-lang3 和 Hutool 未覆盖的常用操作）
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class StringUtils {

    // ==========================================
    // 常量定义
    // ==========================================

    /** 下划线字符 */
    public static final char UNDERLINE = '_';

    /** 中划线字符 */
    public static final char DASH = '-';

    /** 点号字符 */
    public static final char DOT = '.';

    /** 冒号字符 */
    public static final char COLON = ':';

    /** 逗号字符 */
    public static final char COMMA = ',';



    // ==========================================
    // 脱敏处理
    // ==========================================

    /**
     * 手机号脱敏：保留前3后4，示例：13812345678 → 138****5678，基于 Hutool DesensitizedUtil
     */
    public static String maskMobile(String mobile) {
        if (org.apache.commons.lang3.StringUtils.isEmpty(mobile) || mobile.length() < 7) {
            return mobile;
        }
        return DesensitizedUtil.mobilePhone(mobile);
    }

    /**
     * 邮箱脱敏：基于 Hutool DesensitizedUtil，示例：zhangsan@qq.com → z****@qq.com
     */
    public static String maskEmail(String email) {
        if (org.apache.commons.lang3.StringUtils.isEmpty(email)) {
            return email;
        }
        return DesensitizedUtil.email(email);
    }

    /**
     * 身份证号脱敏：基于 Hutool DesensitizedUtil，保留前4后4
     */
    public static String maskIdCard(String idCard) {
        if (org.apache.commons.lang3.StringUtils.isEmpty(idCard) || idCard.length() < 8) {
            return idCard;
        }
        return DesensitizedUtil.idCardNum(idCard, 4, 4);
    }

    /**
     * 姓名脱敏：基于 Hutool DesensitizedUtil，示例：张三 → 张*，欧阳锋 → 欧*
     */
    public static String maskName(String name) {
        if (org.apache.commons.lang3.StringUtils.isEmpty(name)) {
            return name;
        }
        return DesensitizedUtil.chineseName(name);
    }

    /**
     * 银行卡号脱敏：基于 Hutool DesensitizedUtil，示例：6222021234567890 → 6222******7890
     */
    public static String maskBankCard(String bankCard) {
        if (org.apache.commons.lang3.StringUtils.isEmpty(bankCard) || bankCard.length() < 8) {
            return bankCard;
        }
        return DesensitizedUtil.bankCard(bankCard);
    }

    /**
     * 通用脱敏：保留前prefixLen后suffixLen，中间用****替代
     */
    public static String mask(String str, int prefixLen, int suffixLen) {
        if (org.apache.commons.lang3.StringUtils.isEmpty(str) || str.length() <= prefixLen + suffixLen) {
            return str;
        }
        return str.substring(0, prefixLen) + "****" + str.substring(str.length() - suffixLen);
    }

    // ==========================================
    // UUID 生成
    // ==========================================

    /**
     * 生成UUID（去掉横线，32位小写）
     */
    public static String uuid() {
        return IdUtil.simpleUUID();
    }
}
