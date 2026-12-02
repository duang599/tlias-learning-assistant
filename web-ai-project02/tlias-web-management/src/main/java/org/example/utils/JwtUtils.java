package org.example.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

public class JwtUtils {

    /** 签名密钥：32 个字符 = 32 字节 = 256 位，满足 HS256 最低强度要求 */
    private static final String SECRET_KEY = "ADB8E3D5838A0AE8E274014928CE2CEE";
    private static final long EXPIRE_MILLIS = 12 * 60 * 60 * 1000L;

    private static final SecretKey KEY =
            Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));

    private JwtUtils() {
    }

    /**
     * 生成 JWT 令牌
     */
    public static String createToken(Map<String, Object> claims) {
        Date issuedAt = new Date();                                    // 签发时间
        Date expiresAt = new Date(issuedAt.getTime() + EXPIRE_MILLIS); // 过期时间 = 现在 + 12 小时

        return Jwts.builder()
                .claims(claims)            // 业务声明：id、username 等
                .issuedAt(issuedAt)        // iat：签发时间
                .expiration(expiresAt)     // exp：过期时间
                .signWith(KEY)             // 算法由密钥长度自动推断为 HS256
                .compact();
    }

    public static Claims parseToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(KEY)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return claims;
        } catch (JwtException | IllegalArgumentException e) {
            // 签名不匹配 / 令牌过期 / 格式非法，统一视为无效令牌
            return null;
        }
    }

}
