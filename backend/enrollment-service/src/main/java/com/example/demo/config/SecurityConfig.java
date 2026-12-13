
package com.example.demo.config;

import com.example.demo.security.RestAuthenticationEntryPoint;
import com.example.demo.security.RestAccessDeniedHandler;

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

    private final RestAuthenticationEntryPoint authenticationEntryPoint;

    private final RestAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(
            RestAuthenticationEntryPoint authenticationEntryPoint,
            RestAccessDeniedHandler accessDeniedHandler
    ) {
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

            .csrf(AbstractHttpConfigurer::disable)

            .formLogin(AbstractHttpConfigurer::disable)

            .httpBasic(AbstractHttpConfigurer::disable)

            .sessionManagement(session ->
                    session.sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    )
            )

            .exceptionHandling(exception -> exception
                    .authenticationEntryPoint(authenticationEntryPoint)
                    .accessDeniedHandler(accessDeniedHandler)
            )

            .authorizeHttpRequests(auth -> auth

                // Public Documentation and Health

                .requestMatchers(
                        HttpMethod.GET,
                        "/actuator/health",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/v3/api-docs",
                        "/v3/api-docs/**",
                        "/v3/api-docs.yaml"
                ).permitAll()

                // Administrator Approval Operations

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/enrollments/*/approve",
                        "/api/enrollments/*/reject"
                ).hasRole("ADMIN")

                // Enrollment Creation

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/enrollments"
                ).hasAnyRole("ADMIN", "STUDENT")

                // Enrollment Withdrawal

                .requestMatchers(
                        HttpMethod.DELETE,
                        "/api/enrollments/withdraw"
                ).hasAnyRole("ADMIN", "STUDENT")

                // Student Operations

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/enrollments/me"
                ).hasRole("STUDENT")

                // Administrator Retrieval Operations

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/enrollments",
                        "/api/enrollments/requests",
                        "/api/enrollments/student/*",
                        "/api/enrollments/course/*"
                ).hasRole("ADMIN")

                // Get Enrollment By ID

                .requestMatchers(
                        HttpMethod.GET,
                        "/api/enrollments/*"
                ).hasAnyRole("ADMIN", "STUDENT")

                .anyRequest().denyAll()
            )

            .oauth2ResourceServer(oauth2 -> oauth2

                .jwt(jwt -> jwt.jwtAuthenticationConverter(
                        jwtAuthenticationConverter()
                ))

                .authenticationEntryPoint(authenticationEntryPoint)

                .accessDeniedHandler(accessDeniedHandler)
            );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authorities =
                new JwtGrantedAuthoritiesConverter();

        authorities.setAuthoritiesClaimName("role");

        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(authorities);

        return converter;
    }
}
