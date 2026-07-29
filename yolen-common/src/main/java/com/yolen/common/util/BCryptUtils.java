package com.yolen.common.util;

import cn.hutool.crypto.digest.BCrypt;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: BCrypt密码工具 — 加密强度固定为 12（安全常量，修改会导致已有密码失效）
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BCryptUtils {

    private static final int STRENGTH = 12;

    /**
     * BCrypt 加密明文密码
     * @param rawPassword 明文密码
     * @return 加密后的密文
     */
    public static String encode(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(STRENGTH));
    }

    /**
     * 校验明文密码与 BCrypt 密文是否匹配
     * @param rawPassword     明文密码
     * @param encodedPassword BCrypt 密文
     * @return true 匹配，false 不匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return BCrypt.checkpw(rawPassword, encodedPassword);
    }
}
