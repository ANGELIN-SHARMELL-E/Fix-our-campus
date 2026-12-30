package com.example.fixourcampus.config;

import com.example.fixourcampus.repository.UserRepository;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecretKey jwtKey() throws Exception {

        KeyGenerator keyGenerator =
                KeyGenerator.getInstance("HmacSHA256");

        keyGenerator.init(256);

        return keyGenerator.generateKey();
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey key) {

        return new NimbusJwtEncoder(
                new ImmutableSecret<>(key)
        );
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey key) {

        NimbusJwtDecoder decoder =
                NimbusJwtDecoder.withSecretKey(key)
                        .macAlgorithm(MacAlgorithm.HS256)
                        .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(
                        "fixourcampus"
                )
        );

        return decoder;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            UserRepository userRepository
    ) throws Exception {

        http

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/register",
                                "/api/auth/login"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/auth/me"
                        ).authenticated()

                        .requestMatchers(
                                "/api/users",
                                "/api/users/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/departments",
                                "/api/categories"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/departments",
                                "/api/departments/{id}",
                                "/api/categories",
                                "/api/categories/{id}"
                        ).authenticated()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/complaints"
                        ).hasRole("STUDENT")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/complaints"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/complaints/student/{id}"
                        ).hasAnyRole("STUDENT", "ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/complaints/department/{id}",
                                "/api/complaints/department/{id}/stats"
                        ).hasAnyRole("STAFF", "ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/complaints/{id}",
                                "/api/complaints/{id}/image"
                        ).authenticated()

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/complaints/{id}/status"
                        ).hasRole("STAFF")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/complaints/{id}/image"
                        ).hasRole("STUDENT")

                        .anyRequest().denyAll()
                )

                .oauth2ResourceServer(oauth -> oauth

                        .jwt(jwt -> jwt.jwtAuthenticationConverter(token -> {

                            Long id;

                            try {
                                id = Long.valueOf(token.getSubject());
                            } catch (RuntimeException e) {
                                throw new OAuth2AuthenticationException(
                                        "invalid_token"
                                );
                            }

                            var user = userRepository.findById(id)
                                    .orElseThrow(() ->
                                            new OAuth2AuthenticationException(
                                                    "invalid_token"
                                            )
                                    );

                            if (user.getPassword() == null
                                    || user.getRole() == null) {

                                throw new OAuth2AuthenticationException(
                                        "invalid_token"
                                );
                            }

                            return new JwtAuthenticationToken(
                                    token,
                                    List.of(
                                            new SimpleGrantedAuthority(
                                                    "ROLE_" + user.getRole().name()
                                            )
                                    )
                            );
                        }))
                );

        return http.build();
    }
}