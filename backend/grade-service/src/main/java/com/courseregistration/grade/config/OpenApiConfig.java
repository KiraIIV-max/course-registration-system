package com.courseregistration.grade.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;

import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import io.swagger.v3.oas.models.servers.Server;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI gradeOpenAPI() {

        String securitySchemeName = "bearerAuth";

        return new OpenAPI()

            .info(

                new Info()

                    .title(
                        "Course Registration - Grade Service"
                    )

                    .version("1.0.0")

                    .description("""
                        Academic grade management microservice.

                        Features:

                        - Create student grades.
                        - Update and delete grades.
                        - Retrieve academic grades.
                        - Validate confirmed enrollments.
                        - Prevent duplicate grades.
                        - Enforce student grade ownership.
                        - Apply JWT authentication.
                        - Communicate with Auth and Enrollment
                          services using OpenFeign.
                        """)
            )

            .servers(

                List.of(

                    new Server()

                        .url("http://localhost:8090")

                        .description("API Gateway"),

                    new Server()

                        .url("http://localhost:8084")

                        .description("Direct Grade Service")
                )
            )

            .components(

                new Components()

                    .addSecuritySchemes(

                        securitySchemeName,

                        new SecurityScheme()

                            .name(securitySchemeName)

                            .type(
                                SecurityScheme.Type.HTTP
                            )

                            .scheme("bearer")

                            .bearerFormat("JWT")
                    )
            )

            .addSecurityItem(

                new SecurityRequirement()

                    .addList(securitySchemeName)
            );
    }
}
