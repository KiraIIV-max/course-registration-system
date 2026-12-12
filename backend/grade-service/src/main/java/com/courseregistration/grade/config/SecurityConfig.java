package com.courseregistration.grade.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

            .csrf(AbstractHttpConfigurer::disable)

            .formLogin(AbstractHttpConfigurer::disable)

            .httpBasic(AbstractHttpConfigurer::disable)

            .sessionManagement(session ->

                session.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Public Documentation and Health

                .requestMatchers(
                        HttpMethod.GET,
                        "/actuator/health",
                        "/actuator/health/**",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/v3/api-docs",
                        "/v3/api-docs/**"
                ).permitAll()

                // Admin Grade Operations

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/grades"
                ).hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.PUT,
                        "/api/grades/*"
                ).hasRole("ADMIN")

                .requestMatchers(
                        HttpMethod.DELETE,
                        "/api/grades/*"
                ).hasRole("ADMIN")

                // Student Operations

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/grades/me",
                        "/api/grades/me/gpa"
                ).hasRole("STUDENT")

                // Admin Retrieval Operations

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/grades",
                        "/api/grades/student/*",
                        "/api/grades/course/*",
                        "/api/grades/student/*/gpa"
                ).hasRole("ADMIN")

                // Get Grade By ID

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/grades/*"
                ).hasAnyRole(
                        "ADMIN",
                        "STUDENT"
                )

                .anyRequest().denyAll()
            )

            .oauth2ResourceServer(oauth2 -> oauth2

                .jwt(jwt ->
                        jwt.jwtAuthenticationConverter(
                                jwtAuthenticationConverter()
                        )
                )
            );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter
            jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName(
                "role"
        );

        authoritiesConverter.setAuthorityPrefix(
                "ROLE_"
        );

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return converter;
    }
}
