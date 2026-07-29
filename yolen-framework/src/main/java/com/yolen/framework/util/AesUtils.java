package com.yolen.framework.util;

import com.yolen.framework.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: AES-256-GCM 加解密工具 — 支持静态模式（传key）和实例模式（读yml配置）
 */
@Slf4j
@Component
public class AesUtils {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;
    private static final int IV_LENGTH = 12;
    private static final int KEY_LENGTH = 32;

    @Value("${aes.key:}")
    private String configKey;

    // ==================== 静态工具方法（不依赖Spring） ====================

    /**
     * 生成随机AES-256密钥，返回Base64字符串
     * @return Base64编码的AES密钥
     */
    public static String generateKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
            keyGenerator.init(KEY_LENGTH * 8, new SecureRandom());
            SecretKey secretKey = keyGenerator.generateKey();
            return Base64.getEncoder().encodeToString(secretKey.getEncoded());
        } catch (Exception e) {
            log.error("生成AES密钥失败", e);
            throw new RuntimeException("生成AES密钥失败", e);
        }
    }

    /**
     * AES-256-GCM 加密
     * @param plaintext 明文
     * @param base64Key Base64 编码的密钥
     * @return Base64 编码的密文（含 IV 前缀）
     */
    public static String encrypt(String plaintext, String base64Key) {
        if (plaintext == null || plaintext.isEmpty()) {
            throw new BusinessException("明文不能为空");
        }
        if (base64Key == null || base64Key.isEmpty()) {
            throw new BusinessException("密钥不能为空");
        }
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64Key);
            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, ALGORITHM);

            byte[] iv = new byte[IV_LENGTH];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
            byte[] cipherBytes = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            byte[] combined = new byte[IV_LENGTH + cipherBytes.length];
            System.arraycopy(iv, 0, combined, 0, IV_LENGTH);
            System.arraycopy(cipherBytes, 0, combined, IV_LENGTH, cipherBytes.length);
            return Base64.getEncoder().encodeToString(combined);
        } catch (Exception e) {
            log.error("AES加密失败", e);
            throw new RuntimeException("AES加密失败", e);
        }
    }

    /**
     * AES-256-GCM 解密
     * @param ciphertext Base64 编码的密文（含 IV 前缀）
     * @param base64Key  Base64 编码的密钥
     * @return 明文
     */
    public static String decrypt(String ciphertext, String base64Key) {
        if (ciphertext == null || ciphertext.isEmpty()) {
            throw new BusinessException("密文不能为空");
        }
        if (base64Key == null || base64Key.isEmpty()) {
            throw new BusinessException("密钥不能为空");
        }
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64Key);
            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, ALGORITHM);

            byte[] combined = Base64.getDecoder().decode(ciphertext);
            if (combined.length < IV_LENGTH) {
                throw new BusinessException("密文格式错误");
            }

            byte[] iv = new byte[IV_LENGTH];
            byte[] cipherBytes = new byte[combined.length - IV_LENGTH];
            System.arraycopy(combined, 0, iv, 0, IV_LENGTH);
            System.arraycopy(combined, IV_LENGTH, cipherBytes, 0, cipherBytes.length);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
            return new String(cipher.doFinal(cipherBytes), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("AES解密失败", e);
            throw new RuntimeException("AES解密失败", e);
        }
    }

    /**
     * 验证密钥格式是否有效
     * @param base64Key Base64编码的密钥
     * @return true=密钥有效
     */
    public static boolean isValidKey(String base64Key) {
        try {
            return Base64.getDecoder().decode(base64Key).length == KEY_LENGTH;
        } catch (Exception e) {
            return false;
        }
    }

    // ==================== 实例方法（读yml中的 aes.key） ====================

    /**
     * 使用yml配置的密钥加密
     * @param plaintext 明文
     * @return Base64编码的密文
     */
    public String encrypt(String plaintext) {
        return encrypt(plaintext, requireKey());
    }

    /**
     * 使用yml配置的密钥解密
     * @param ciphertext Base64编码的密文
     * @return 明文
     */
    public String decrypt(String ciphertext) {
        return decrypt(ciphertext, requireKey());
    }

    /**
     * 校验并返回 yml 中配置的 aes.key，未配置时抛异常
     * @return aes密钥配置
     */
    private String requireKey() {
        if (configKey == null || configKey.isEmpty()) {
            throw new BusinessException("AES密钥未配置，请在yml中设置 aes.key，或使用 AesUtil.generateKey() 生成");
        }
        return configKey;
    }
}
