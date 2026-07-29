package com.yolen.framework.util;

import com.yolen.common.util.DateUtils;
import com.yolen.framework.config.properties.JwtProperties;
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
public class JwtUtils {

    private final JwtProperties jwtProperties;

    /** claim key: 用户名 */
    private static final String CLAIM_USERNAME = "username";

    /** claim key: 令牌类型 */
    private static final String CLAIM_TOKEN_TYPE = "type";

    /** 令牌类型: AccessToken */
    private static final String TYPE_ACCESS = "access";

    /** 令牌类型: RefreshToken */
    private static final String TYPE_REFRESH = "refresh";

    /**
     * 根据配置生成HMAC-SHA256签名密钥
     * @return 签名密钥
     */
    private SecretKey getSecretKey() {
        byte[] keyBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        return new SecretKeySpec(keyBytes, jwtProperties.getAlgorithm());
    }

    /**
     * 生成AccessToken，sub=用户ID，claim携带用户名和类型标识
     * @param userId   用户ID
     * @param username 用户名
     * @return AccessToken字符串
     */
    public String generateToken(String userId, String username) {
        return buildToken(userId, username, TYPE_ACCESS, jwtProperties.getExpire());
    }

    /**
     * 生成RefreshToken，sub=用户ID，claim携带用户名和类型标识
     * @param userId   用户ID
     * @param username 用户名
     * @return RefreshToken字符串
     */
    public String generateRefreshToken(String userId, String username) {
        return buildToken(userId, username, TYPE_REFRESH, jwtProperties.getRefreshExpire());
    }

    /**
     * 构建JWT令牌，统一签发逻辑
     * @param userId   用户ID
     * @param username 用户名
     * @param type     令牌类型（access/refresh）
     * @param expireMs 过期时间（毫秒）
     * @return JWT字符串
     */
    private String buildToken(String userId, String username, String type, long expireMs) {
        Date now = DateUtils.nowUtilDate();
        Date expiration = DateUtils.toDate(now.getTime() + expireMs);

        return Jwts.builder()
                .subject(userId)
                .claim(CLAIM_USERNAME, username)
                .claim(CLAIM_TOKEN_TYPE, type)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSecretKey())
                .compact();
    }

    /**
     * 从令牌中提取用户ID
     * @param token JWT令牌
     * @return 用户ID
     */
    public String getUserId(String token) {
        Claims claims = parseToken(token);
        return claims != null ? claims.getSubject() : null;
    }

    /**
     * 从令牌中提取用户名
     * @param token JWT令牌
     * @return 用户名
     */
    public String getUsername(String token) {
        Claims claims = parseToken(token);
        return claims != null ? claims.get(CLAIM_USERNAME, String.class) : null;
    }

    /**
     * 校验令牌是否无效（签名错误或已过期）
     * @param token JWT令牌
     * @return true=令牌无效
     */
    public boolean isTokenInvalid(String token) {
        try {
            parseToken(token);
            return false;
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * 判断令牌是否为RefreshToken
     * @param token JWT令牌
     * @return true=是RefreshToken
     */
    public boolean isRefreshToken(String token) {
        Claims claims = parseToken(token);
        return claims != null && TYPE_REFRESH.equals(claims.get(CLAIM_TOKEN_TYPE, String.class));
    }

    /**
     * 解析令牌负载，失败返回null
     * @param token JWT令牌
     * @return Claims负载
     */
    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
