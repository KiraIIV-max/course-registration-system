package com.example.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class JwtConfig {

        @Bean
        public JwtDecoder jwtDecoder(
                        @Value("${jwt.secret}") String jwtSecret,
                        @Value("${jwt.issuer:auth-service}") String issuer) {

                byte[] keyBytes;
                try {
                        keyBytes = Base64.getDecoder().decode(jwtSecret);
                } catch (IllegalArgumentException ex) {
                        throw new IllegalArgumentException("JWT secret must be Base64 encoded", ex);
                }

                if (keyBytes.length < 32) {
                        throw new IllegalArgumentException("JWT secret must contain at least 32 bytes");
                }

                SecretKey secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");

                NimbusJwtDecoder decoder = NimbusJwtDecoder
                                .withSecretKey(secretKey)
                                .macAlgorithm(MacAlgorithm.HS256)
                                .build();

                decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));
                return decoder;
        }
}