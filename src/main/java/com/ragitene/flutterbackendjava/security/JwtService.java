package com.ragitene.flutterbackendjava.security;

import com.ragitene.flutterbackendjava.common.AppException;
import com.ragitene.flutterbackendjava.config.AppProperties;
import com.ragitene.flutterbackendjava.user.UserRole;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final AppProperties properties;

    public JwtService(AppProperties properties) {
        this.properties = properties;
    }

    public TokenPair generateTokenPair(JwtPayload payload) {
        return new TokenPair(
                sign(payload, properties.jwt().accessSecret(), properties.jwt().accessExpiresIn()),
                sign(payload, properties.jwt().refreshSecret(), properties.jwt().refreshExpiresIn())
        );
    }

    public String generateAccessToken(JwtPayload payload) {
        return sign(payload, properties.jwt().accessSecret(), properties.jwt().accessExpiresIn());
    }

    public JwtPayload verifyAccessToken(String token) {
        return verify(token, properties.jwt().accessSecret(), "Invalid or expired access token");
    }

    public JwtPayload verifyRefreshToken(String token) {
        return verify(token, properties.jwt().refreshSecret(), "Invalid or expired refresh token");
    }

    private String sign(JwtPayload payload, String secret, String expiresIn) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(parseDuration(expiresIn));
        return Jwts.builder()
                .subject(payload.subject().toString())
                .claim("role", payload.role().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(secretKey(secret))
                .compact();
    }

    private JwtPayload verify(String token, String secret, String errorMessage) {
        try {
            var claims = Jwts.parser()
                    .verifyWith(secretKey(secret))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            UUID subject = UUID.fromString(claims.getSubject());
            UserRole role = UserRole.valueOf(String.valueOf(claims.get("role")));
            return new JwtPayload(subject, role);
        } catch (RuntimeException exception) {
            throw new AppException(errorMessage, HttpStatus.UNAUTHORIZED);
        }
    }

    private SecretKey secretKey(String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new AppException("JWT secret must be at least 32 bytes", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return Keys.hmacShaKeyFor(bytes);
    }

    private Duration parseDuration(String value) {
        String normalized = value.trim().toLowerCase();
        long amount = Long.parseLong(normalized.substring(0, normalized.length() - 1));
        return switch (normalized.charAt(normalized.length() - 1)) {
            case 's' -> Duration.ofSeconds(amount);
            case 'm' -> Duration.ofMinutes(amount);
            case 'h' -> Duration.ofHours(amount);
            case 'd' -> Duration.ofDays(amount);
            default -> throw new AppException("Invalid JWT duration: " + value, HttpStatus.INTERNAL_SERVER_ERROR);
        };
    }
}
