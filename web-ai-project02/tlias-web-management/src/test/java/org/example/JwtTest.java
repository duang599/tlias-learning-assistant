package org.example;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JwtTest {

    @Test
    public void testGenerateJwt(){
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("id", 1);
        dataMap.put("username", "admin");

        SecretKey key = Keys.hmacShaKeyFor(
                "12345678901234567890123456789012".getBytes(StandardCharsets.UTF_8));

        //Jwts.builder()生成令牌
        String jwt = Jwts.builder()
                .claims(dataMap)
                .expiration(new Date(System.currentTimeMillis() + 3600 * 1000))
                .signWith(key)
                .compact();
        System.out.println(jwt);
    }

    @Test
    public void testParseJWT(){
        String token = "eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MSwidXNlcm5hbWUiOiJhZG1pbiIsImV4cCI6MTc5MjU5MzQ1NH0.Hx58JJ8Sqfg8yCs0Yv0Xk5xZ3qwlNj35o1T04wh72Pk";
        // 密钥必须是 SecretKey 对象，且 ≥ 32 字节
        SecretKey key = Keys.hmacShaKeyFor(
                "12345678901234567890123456789012".getBytes(StandardCharsets.UTF_8));

        //Jwts.parser（）--解析令牌
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        System.out.println(claims);
    }


}
