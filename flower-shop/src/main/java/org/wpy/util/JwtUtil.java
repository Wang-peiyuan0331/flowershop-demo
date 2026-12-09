package org.wpy.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类（jjwt 0.12.x 新 API）
 * payload 约定：
 *   userId     Long   用户主键
 *   username   String 登录账号
 *   role       String CUSTOMER / MERCHANT / ADMIN
 *   merchantId Long   仅商家角色携带（用于商家数据隔离）
 */
@Component
public class JwtUtil {

    public static final String CLAIM_USER_ID = "userId";
    public static final String CLAIM_USERNAME = "username";
    public static final String CLAIM_ROLE = "role";
    public static final String CLAIM_MERCHANT_ID = "merchantId";
    public static final String CLAIM_TOKEN_VERSION = "tv";

    @Value("${jwt.secret-key}")
    private String secretKeyStr;

    /** 有效期（毫秒） */
    @Getter
    @Value("${jwt.expire-time}")
    private Long expireTime;

    private SecretKey secretKey() {
        return Keys.hmacShaKeyFor(secretKeyStr.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 token
     *
     * @param userId     用户 id
     * @param username   账号
     * @param role       角色编码
     * @param merchantId 商家 id，非商家传 null
     */
    public String generateToken(Long userId, String username, String role, Long merchantId, Integer tokenVersion) {
        Date now = new Date();
        Date expireAt = new Date(now.getTime() + expireTime);
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim(CLAIM_USER_ID, userId)
                .claim(CLAIM_USERNAME, username)
                .claim(CLAIM_ROLE, role)
                .claim(CLAIM_MERCHANT_ID, merchantId)
                .claim(CLAIM_TOKEN_VERSION, tokenVersion == null ? 0 : tokenVersion)
                .issuedAt(now)
                .expiration(expireAt)
                .signWith(secretKey(), Jwts.SIG.HS256)
                .compact();
    }

    /** 解析 token（失败抛 JwtException 及其子类） */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** 校验 token 是否有效（签名正确且未过期） */
    public boolean validateToken(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Long getUserId(Claims claims) {
        Object v = claims.get(CLAIM_USER_ID);
        return v == null ? null : Long.valueOf(v.toString());
    }

    public Long getMerchantId(Claims claims) {
        Object v = claims.get(CLAIM_MERCHANT_ID);
        return v == null ? null : Long.valueOf(v.toString());
    }

    public String getUsername(Claims claims) {
        Object v = claims.get(CLAIM_USERNAME);
        return v == null ? null : v.toString();
    }

    public String getRole(Claims claims) {
        Object v = claims.get(CLAIM_ROLE);
        return v == null ? null : v.toString();
    }

    /** token 中的令牌版本号，缺失按 0 处理（兼容旧 token） */
    public Integer getTokenVersion(Claims claims) {
        Object v = claims.get(CLAIM_TOKEN_VERSION);
        return v == null ? 0 : Integer.valueOf(v.toString());
    }
}
