package com.example.demoNegr.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.*;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class BearerTokenGenerator {

    @Value("${jwt.secret:mySecretKeyWhichShouldBeAtLeast32CharactersLong}")
    private String jwtSecret;

    @Value("${jwt.expiration-ms:86400000}")
    private long jwtExpirationMs;

    public String generateToken(String username) {
        return generateToken(username, jwtExpirationMs);
    }

    public String generateToken(String username, long expirationMs) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + jwtExpirationMs);
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("generatedAt", now.getTime());

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    private SecretKey getSigningKey() {
            if (jwtSecret == null || jwtSecret.trim().isEmpty() || jwtSecret.length() < 32) {
                SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
                jwtSecret = Base64.getEncoder().encodeToString(key.getEncoded());
                System.out.println("Generated new JWT secret: " + jwtSecret);
            }

            try {
                byte[] keyBytes = Base64.getDecoder().decode(jwtSecret);
                if (keyBytes.length < 32) {
                    byte[] paddedBytes = new byte[32];
                    System.arraycopy(keyBytes, 0, paddedBytes, 0, Math.min(keyBytes.length, 32));
                    keyBytes = paddedBytes;
                }

                return Keys.hmacShaKeyFor(keyBytes);

            } catch (IllegalArgumentException e) {
                System.err.println("Invalid Base64 string, generating new key");
                SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
                jwtSecret = Base64.getEncoder().encodeToString(key.getEncoded());
                byte[] keyBytes = Base64.getDecoder().decode(jwtSecret);
                return Keys.hmacShaKeyFor(keyBytes);
            }
        }

    public String getUsernameFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            String username = claims.get("username", String.class);
            return username != null ? username : claims.getSubject();
        }catch (Exception e) {
            return null;
        }
    }

    public Date getExpirationDateFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.getExpiration();
        } catch (Exception e) {
            return null;
        }
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }


}
