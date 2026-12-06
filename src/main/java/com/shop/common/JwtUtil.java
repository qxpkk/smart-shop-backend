package com.shop.common;

import com.shop.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 签发与校验工具。
 */
@Component
public class JwtUtil {

    private final SecretKey secretKey;
    private final long expireMillis;

    /** 读取配置并构建 HMAC 签名密钥。 */
    public JwtUtil(@Value("${shop.jwt.secret}") String secret,
                   @Value("${shop.jwt.expire-hours:24}") long expireHours) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireMillis = expireHours * 60 * 60 * 1000;
    }

    /** 为登录成功的用户签发 JWT。 */
    public String generateToken(User user) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(String.valueOf(user.getId()))
                .claim("username", user.getUsername())
                .claim("role", user.getRole())
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expireMillis))
                .signWith(secretKey)
                .compact();
    }

    /** 校验 JWT 并提取用户 ID 与角色；无效或过期时返回 null。 */
    public TokenUser parseUser(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return new TokenUser(
                    Long.valueOf(claims.getSubject()),
                    claims.get("role", String.class)
            );
        } catch (JwtException | IllegalArgumentException exception) {
            return null;
        }
    }

    /**
     * JWT 中携带的最小身份信息。
     */
    public record TokenUser(Long userId, String role) {
    }
}
