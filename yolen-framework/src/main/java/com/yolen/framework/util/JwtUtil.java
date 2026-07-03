package com.yolen.framework.util;

import com.yolen.common.util.DateUtils;
import com.yolen.framework.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: JWT工具类 — 令牌生成、解析、校验
 */
@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final JwtProperties jwtProperties;

    /** 根据配置生成HMAC-SHA256签名密钥 */
    private SecretKey getSecretKey() {
        byte[] keyBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        return new SecretKeySpec(keyBytes, jwtProperties.getAlgorithm());
    }

    /** 生成JWT令牌，sub=用户ID */
    public String generateToken(String userId) {
        Date now = DateUtils.nowUtilDate();
        Date expiration = DateUtils.toDate(now.getTime() + jwtProperties.getExpire());

        return Jwts.builder()
                .subject(userId)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSecretKey())
                .compact();
    }

    /** 从令牌中提取用户ID */
    public String getUserId(String token) {
        Claims claims = parseToken(token);
        return claims != null ? claims.getSubject() : null;
    }

    /** 校验令牌是否有效（签名正确 + 未过期） */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** 解析令牌负载，失败返回null */
    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
