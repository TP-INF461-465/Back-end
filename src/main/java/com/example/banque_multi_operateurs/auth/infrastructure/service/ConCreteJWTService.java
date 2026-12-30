package com.example.banque_multi_operateurs.auth.infrastructure.service;

import com.example.banque_multi_operateurs.auth.application.ports.out.JWTService;
import com.example.banque_multi_operateurs.auth.domaine.model.AuthUser;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public class ConCreteJWTService implements JWTService {
    private final Long expiration;
    private final SecretKey secretKey;

    public ConCreteJWTService(Long expiration, String secret) {
        this.expiration = expiration;
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
    }

    @Override
    public String tokenize(User user) {
        var claim = Jwts.claims()
                .subject(user.getId())
                .add("email", user.getEmail().value())
                .add("role", user.getRole().name())
                .build();

        var createdAt = LocalDateTime.now();
        var expirationAt = createdAt.plusSeconds(this.expiration);

        return Jwts.builder()
                .claims(claim)
                .issuedAt(
                        Date.from(createdAt.atZone(ZoneId.systemDefault()).toInstant())
                )
                .expiration(
                        Date.from(expirationAt.atZone(ZoneId.systemDefault()).toInstant())
                )
                .signWith(this.secretKey)
                .compact();
    }

    @Override
    public AuthUser parse(String token) {
        var jwtParser = Jwts.parser().verifyWith(this.secretKey).build();
        var claim = jwtParser.parseSignedClaims(token).getPayload();

        return new AuthUser(
                claim.getSubject(),
                new Email(claim.get("email", String.class)),
                Role.valueOf(claim.get("role", String.class))
        );
    }
}
