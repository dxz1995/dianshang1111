package com.commerce.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {
    // 密钥≥32字符，解决弱密钥异常
    private static final String SECRET_KEY_STR = "abc123456789abc123456789abc123456";
    private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET_KEY_STR.getBytes(StandardCharsets.UTF_8));
    // 过期时间 2小时
    private static final long EXPIRATION_TIME = 2 * 60 * 60 * 1000;

    public String generateToken(Long userId, String role){
        Date expireDate = new Date(System.currentTimeMillis() + EXPIRATION_TIME);
        return Jwts.builder()
                .claim("userId",userId)
                .claim("role",role)
                .setExpiration(expireDate)
                .signWith(KEY)
                .compact();
    }

    // 解析token
    public Claims parseToken(String token){
        return Jwts.parserBuilder()
                .setSigningKey(KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // 校验token true=有效
    public boolean verifyToken(String token){
        try{
            parseToken(token);
            return true;
        }catch (Exception e){
            return false;
        }
    }
}