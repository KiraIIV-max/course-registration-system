
package com.courseregistration.grade.config;

import com.courseregistration.grade.security.RestAuthenticationEntryPoint;
import com.courseregistration.grade.security.RestAccessDeniedHandler;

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
                        "/actuator/health/**",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/v3/api-docs",
                        "/v3/api-docs/**"
                ).permitAll()

                // Administrator Grade Creation

                .requestMatchers(
                        HttpMethod.POST,
                        "/api/grades"
                ).hasRole("ADMIN")

                // Administrator Grade Update

                .requestMatchers(
                        HttpMethod.PUT,
                        "/api/grades/*"
                ).hasRole("ADMIN")

                // Administrator Grade Deletion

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

                // Administrator Retrieval Operations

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
