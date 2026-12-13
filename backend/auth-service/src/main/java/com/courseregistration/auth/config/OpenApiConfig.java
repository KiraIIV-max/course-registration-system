
package com.courseregistration.auth.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI authOpenAPI() {

        return new OpenAPI()

                .info(new Info()
                        .title("Course Registration - Auth Service")
                        .description(
                                "Authentication, authorization "
                                + "and student profile management APIs"
                        )
                        .version("1.0.0")
                )

                .servers(List.of(
                        new Server()
                                .url("http://localhost:8090")
                                .description("API Gateway - Unified Entry Point")
                ))

                .components(new Components()
                        .addSecuritySchemes(
                                "bearerAuth",
                                new SecurityScheme()
                                        .name("bearerAuth")
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        )
                );
    }
}
