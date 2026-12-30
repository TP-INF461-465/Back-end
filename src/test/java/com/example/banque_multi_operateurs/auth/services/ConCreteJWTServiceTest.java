package com.example.banque_multi_operateurs.auth.services;

import com.example.banque_multi_operateurs.auth.domaine.model.AuthUser;
import com.example.banque_multi_operateurs.auth.infrastructure.service.ConCreteJWTService;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConCreteJWTServiceTest {

    private static final String SECRET = "test-secret-with-at-least-32-characters";
    private static final String OTHER_SECRET = "other-secret-with-at-least-32-characters";

    private final ConCreteJWTService jwtService = new ConCreteJWTService(3600L, SECRET);

    private final User user = new User(
            "1", "Marie", "Dupont", new Email("marie@example.com"), "+237600000000", "hash", Role.CLIENT);

    @Test
    void shouldTokenizeAndParseUser() {
        String token = jwtService.tokenize(user);

        AuthUser authUser = jwtService.parse(token);

        assertEquals("1", authUser.id());
        assertEquals(new Email("marie@example.com"), authUser.email());
        assertEquals(Role.CLIENT, authUser.role());
    }

    @Test
    void shouldRejectExpiredToken() {
        String token = new ConCreteJWTService(-10L, SECRET).tokenize(user);

        assertThrows(ExpiredJwtException.class, () -> jwtService.parse(token));
    }

    @Test
    void shouldRejectTokenSignedWithAnotherSecret() {
        String token = new ConCreteJWTService(3600L, OTHER_SECRET).tokenize(user);

        assertThrows(SignatureException.class, () -> jwtService.parse(token));
    }

    @Test
    void shouldRejectMalformedToken() {
        assertThrows(MalformedJwtException.class, () -> jwtService.parse("not-a-token"));
    }
}
