package com.garden.security;

import com.garden.config.GardenProperties;
import com.garden.exception.BusinessException;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final GardenProperties properties;
    private SecretKey key;

    @PostConstruct
    public void init() {
        key = Keys.hmacShaKeyFor(properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(UUID userId) {
        return buildToken(userId, "access", properties.getJwt().getAccessExpiration());
    }

    public String generateRefreshToken(UUID userId) {
        return buildToken(userId, "refresh", properties.getJwt().getRefreshExpiration());
    }

    public UUID parseAccessToken(String token) {
        return parseToken(token, "access");
    }

    public UUID parseRefreshToken(String token) {
        return parseToken(token, "refresh");
    }

    private String buildToken(UUID userId, String type, long expirationMs) {
        return Jwts.builder()
                .subject(userId.toString())
                .claim("type", type)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(key)
                .compact();
    }

    private UUID parseToken(String token, String expectedType) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            if (!expectedType.equals(claims.get("type"))) {
                throw new BusinessException(401, "令牌类型无效");
            }
            return UUID.fromString(claims.getSubject());
        } catch (ExpiredJwtException e) {
            throw new BusinessException(401, "令牌已过期");
        } catch (JwtException e) {
            throw new BusinessException(401, "令牌无效");
        }
    }
}
