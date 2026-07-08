package com.intern.finance.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtUtils {

    private final SecretKey key;
    private final long expireSeconds;

    public JwtUtils(
        @Value("${app.jwt.secret}") String secret,
        @Value("${app.jwt.expire-seconds}") long expireSeconds
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        //this.key = Keys.hmacSha512KeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireSeconds = expireSeconds;
    }

    public String createToken(AuthUser authUser) {
        Instant now = Instant.now();
        return Jwts.builder()
            .claim("userId", authUser.getUserId())
            .claim("username", authUser.getUsername())
            .claim("roleId", authUser.getRoleId())
            .claim("roleCode", authUser.getRoleCode())
            .claim("roleName", authUser.getRoleName())
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(expireSeconds)))
            .signWith(key)
            .compact();
    }

    public AuthUser parseToken(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return new AuthUser(
            toLong(claims.get("userId")),
            String.valueOf(claims.get("username")),
            toLong(claims.get("roleId")),
            String.valueOf(claims.get("roleCode")),
            String.valueOf(claims.get("roleName"))
        );
    }

    private Long toLong(Object value) {
        if (value instanceof Integer integer) {
            return integer.longValue();
        }
        if (value instanceof Long longValue) {
            return longValue;
        }
        return Long.parseLong(String.valueOf(value));
    }
}
