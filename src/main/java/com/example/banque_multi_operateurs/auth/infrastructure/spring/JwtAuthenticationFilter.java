package com.example.banque_multi_operateurs.auth.infrastructure.spring;

import com.example.banque_multi_operateurs.auth.application.ports.out.JWTService;
import com.example.banque_multi_operateurs.auth.application.ports.out.TokenBlacklist;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JWTService jwtService;
    private final TokenBlacklist tokenBlacklist;

    public JwtAuthenticationFilter(JWTService jwtService, TokenBlacklist tokenBlacklist) {
        this.jwtService = jwtService;
        this.tokenBlacklist = tokenBlacklist;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        var authorization = request.getHeader("Authorization");

        if (authorization != null && authorization.startsWith("Bearer ")) {
            var token = authorization.substring("Bearer ".length());

            if (!this.tokenBlacklist.isRevoked(token)) {
                try {
                    var authUser = this.jwtService.parse(token);
                    var authority = new SimpleGrantedAuthority("ROLE_" + authUser.role().name());
                    var authentication = new UsernamePasswordAuthenticationToken(authUser, token, List.of(authority));

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } catch (JwtException | IllegalArgumentException ignored) {
                    // invalid, expired or empty token: request stays unauthenticated
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
