package com.yolen.common.core.util;

import cn.hutool.crypto.digest.BCrypt;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: BCrypt密码工具
 **/
public class BCryptUtil {

    private BCryptUtil() {}

    /**
     * BCrypt 加密明文密码<br/>
     * 强度（logRounds）可通过 {@code bcrypt.strength} 配置项指定，默认 12
     *
     * @param rawPassword 明文密码
     * @return 加密后的密文
     */
    public static String encode(String rawPassword) {
        String strengthStr = SpringContextUtil.getProperty("bcrypt.strength");
        int strength = 12;
        if (strengthStr != null && !strengthStr.isEmpty()) {
            try {
                strength = Integer.parseInt(strengthStr);
            } catch (NumberFormatException ignored) {
            }
        }
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(strength));
    }

    /**
     * 校验明文密码与 BCrypt 密文是否匹配
     *
     * @param rawPassword     明文密码
     * @param encodedPassword BCrypt 密文
     * @return true 匹配，false 不匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return BCrypt.checkpw(rawPassword, encodedPassword);
    }

    /**
     * 命令行入口：对输入的明文密码进行 BCrypt 加密并输出密文
     *
     * @param args 命令行参数，args[0] 为明文密码
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("用法: BCryptUtil <明文密码>");
            return;
        }
        System.out.println(encode(args[0]));
    }
}
