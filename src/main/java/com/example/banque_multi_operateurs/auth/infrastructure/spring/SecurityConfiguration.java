package com.example.banque_multi_operateurs.auth.infrastructure.spring;

import com.example.banque_multi_operateurs.auth.application.ports.out.JWTService;
import com.example.banque_multi_operateurs.auth.application.ports.out.TokenBlacklist;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@EnableWebSecurity
@Configuration
public class SecurityConfiguration {

    @Bean
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http, JWTService jwtService, TokenBlacklist tokenBlacklist) throws Exception {
        http
                .authorizeHttpRequests(it -> it
                        .requestMatchers(HttpMethod.GET, "/operators/**").authenticated()
                        .requestMatchers("/operators/**").hasRole("ADMIN")
                        .requestMatchers("/accounts/**").authenticated()
                        .requestMatchers("/transactions/**").authenticated()
                        .anyRequest().permitAll())
                .anonymous(it -> it.disable())
                .formLogin(it -> it.disable())
                .httpBasic(it -> it.disable())
                .exceptionHandling(it -> it.authenticationEntryPoint(
                        (request, response, authException) -> response.sendError(HttpServletResponse.SC_UNAUTHORIZED)
                ))
                .csrf(it -> it.disable())
                .sessionManagement(it -> it.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new JwtAuthenticationFilter(jwtService, tokenBlacklist), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
