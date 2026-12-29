package com.miniwp.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expire-hours:24}")
    private long expireHours;

    public String createAccessToken(Long uid, String username, String role) {
        return createToken(uid, username, role, TYPE_ACCESS, expireHours);
    }

    public String createRefreshToken(Long uid, String username, String role) {
        return createToken(uid, username, role, TYPE_REFRESH, expireHours * 7);
    }

    private String createToken(Long uid, String username, String role, String type, long hours) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + hours * 3600_000L);
        return Jwts.builder()
                .setSubject(String.valueOf(uid))
                .claim("username", username)
                .claim("role", role)
                .claim("type", type)
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(SignatureAlgorithm.HS256, secret.getBytes(StandardCharsets.UTF_8))
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .setSigningKey(secret.getBytes(StandardCharsets.UTF_8))
                .parseClaimsJws(token)
                .getBody();
    }
}
