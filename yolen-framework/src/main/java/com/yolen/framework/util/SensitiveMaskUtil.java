package com.yolen.framework.util;

import java.util.regex.Pattern;

/**
 * @Author: YoLen
 * @Date: 2026/07/03 10:00
 * @Describe: 日志敏感字段脱敏工具 — 将 SQL 参数日志中的密码等字段值替换为 ***
 * <p>
 * 支持多种常见格式的 key=value 匹配：
 * <ul>
 *   <li>标准格式：password=123456</li>
 *   <li>引号包裹：password='123456' 或 password="123456"</li>
 *   <li>JSON 风格："password":"123456"</li>
 *   <li>冒号分隔：password: 123456</li>
 * </ul>
 * 脱敏字段包括：password、secret、token、身份证、手机号、邮箱、银行卡等
 * </p>
 **/
public final class SensitiveMaskUtil {

    private SensitiveMaskUtil() {
        // 工具类禁止实例化
    }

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
     * 匹配模式：可选引号 + 敏感字段名 + 可选引号 + 分隔符(=或:) + 值<br/>
     * 分组说明：<br/>
     * $1 = key 前的引号（可选）<br/>
     * $2 = 敏感字段名<br/>
     * $3 = 分隔符及前后空白（如 " = "、":"、" : "）<br/>
     * $4 = 值（含引号或不含）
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
     *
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
