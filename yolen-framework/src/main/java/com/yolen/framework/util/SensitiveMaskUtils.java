package com.yolen.framework.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.regex.Pattern;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 日志敏感字段脱敏工具，将 SQL 参数中的密码等替换为 ***
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SensitiveMaskUtils {

    /** 敏感字段关键词列表 */
    private static final String[] SENSITIVE_KEYS = {
            "password", "passwd", "pwd",
            "secret", "token", "credential",
            "newPassword", "newPasswd", "newPwd",
            "oldPassword", "oldPasswd", "oldPwd",
            "payPassword", "tradePassword",
            "accessKey", "secretKey",
            "idCard", "idcard",
            "phone", "mobile", "telephone",
            "email", "mail",
            "bankCard", "bankcard", "bankNo"
    };

    /**
     * 匹配模式：可选引号 + 敏感字段名 + 可选引号 + 分隔符(=或:) + 值
     * $1=key前引号 $2=字段名 $3=分隔符 $4=值
     */
    private static final Pattern MASK_PATTERN;

    static {
        String keys = String.join("|", SENSITIVE_KEYS);
        MASK_PATTERN = Pattern.compile(
                "(?i)([\"']?)(" + keys + ")\\1(\\s*[=:]\\s*)(([\"'])[^\"']*\\5|[^\\s,;})\\]]+)"
        );
    }

    /**
     * 对日志文本中的敏感字段值进行脱敏处理
     * @param text 原始日志文本（如 SQL 参数 toString）
     * @return 脱敏后的文本，null 输入返回 null
     */
    public static String mask(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return MASK_PATTERN.matcher(text).replaceAll("$1$2$1$3***");
    }
}
