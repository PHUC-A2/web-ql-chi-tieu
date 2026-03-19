package com.example.ql_chi_tieu.utils;

import com.example.ql_chi_tieu.entity.VaiTro;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.UUID;

/**
 * Cung cấp các phương thức tạo và xác thực JWT token
 */
@Component
public class JwtTokenProvider {

    @Value("${app.remember-me.key}")
    private String jwtSecret;

    @Value("${app.security.jwt.token-validity-seconds:1800}")
    private long tokenValiditySeconds;

    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        // Đảm bảo key đủ dài cho HMAC-SHA256 (256 bit = 32 bytes)
        if (keyBytes.length < 32) {
            byte[] paddedKey = new byte[32];
            System.arraycopy(keyBytes, 0, paddedKey, 0, keyBytes.length);
            return Keys.hmacShaKeyFor(paddedKey);
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Tạo JWT token từ email và vai trò
     */
    public String taoToken(String email, VaiTro vaiTro) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + tokenValiditySeconds * 1000L);

        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(email)
                .claim("vaiTro", vaiTro.name())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Lấy email từ token
     */
    public String layEmail(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * Lấy vai trò từ token
     */
    public String layVaiTro(String token) {
        return parseClaims(token).get("vaiTro", String.class);
    }

    public String layJti(String token) {
        return parseClaims(token).getId();
    }

    public LocalDateTime layThoiDiemHetHan(String token) {
        Date expiration = parseClaims(token).getExpiration();
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(expiration.getTime()), ZoneId.systemDefault());
    }

    public int layThoiLuongTokenGiay() {
        return Math.toIntExact(tokenValiditySeconds);
    }

    /**
     * Kiểm tra token có hợp lệ không
     */
    public boolean kiemTraToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
