package com.yolen.common.core.util;

import cn.hutool.crypto.digest.BCrypt;
import com.yolen.common.core.config.BCryptProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: BCrypt密码工具 — 实例方法读 yml 中 bcrypt.strength 配置，静态方法保持独立可用
 **/
@Component
@RequiredArgsConstructor
public class BCryptUtil {

    private static int staticStrength = 12;

    private final BCryptProperties bcryptProperties;

    @jakarta.annotation.PostConstruct
    void initStrength() {
        staticStrength = bcryptProperties.getStrength();
    }

    /**
     * BCrypt 加密明文密码（实例方法，使用 yml 中 bcrypt.strength 配置）
     *
     * @param rawPassword 明文密码
     * @return 加密后的密文
     */
    public String encodeInstance(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(staticStrength));
    }

    /**
     * BCrypt 加密明文密码（静态方法，使用默认或 yml 注入的强度）
     *
     * @param rawPassword 明文密码
     * @return 加密后的密文
     */
    public static String encode(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(staticStrength));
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
