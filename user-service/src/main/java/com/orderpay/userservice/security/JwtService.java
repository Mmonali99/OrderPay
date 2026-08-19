package com.orderpay.userservice.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class JwtService {

    private static final String SECRET =
            "OrderPaySuperSecretKey2026OrderPaySuperSecretKey2026";

    private static final long EXPIRATION_HOURS = 8;

    private final SecretKey secretKey;

    public JwtService() {

        this.secretKey =
                Keys.hmacShaKeyFor(
                        SECRET.getBytes(
                                StandardCharsets.UTF_8
                        )
                );
    }

    public String generateToken(
            String username,
            Long userId) {

        Instant now = Instant.now();

        return Jwts.builder()
                .subject(username)
                .claim("userId", userId)
                .issuedAt(Date.from(now))
                .expiration(
                        Date.from(
                                now.plus(
                                        EXPIRATION_HOURS,
                                        ChronoUnit.HOURS
                                )
                        )
                )
                .signWith(
                        secretKey,
                        io.jsonwebtoken.SignatureAlgorithm.HS384
                )
                .compact();
    }

    public SecretKey getSecretKey() {

        return secretKey;
    }
}