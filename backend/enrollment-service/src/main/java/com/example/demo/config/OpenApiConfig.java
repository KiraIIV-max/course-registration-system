package com.example.demo.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME =
            "bearerAuth";

    @Bean
    public OpenAPI enrollmentServiceOpenAPI() {

        return new OpenAPI()

                .info(new Info()

                        .title(
                                "Course Registration - Enrollment Service"
                        )

                        .version("1.0.0")

                        .description("""
                                Enrollment Service manages student course
                                registration and withdrawal.

                                Main Features:

                                - Student enrollment and withdrawal.
                                - Course capacity validation.
                                - Idempotent seat reservation.
                                - Duplicate enrollment prevention.
                                - Student ownership validation.
                                - Role-based access control.
                                - Communication with Auth Service.
                                - Communication with Course Service.

                                Authentication:

                                All enrollment endpoints require a valid
                                JWT obtained from Auth Service.

                                Supported Roles:

                                - STUDENT: Manage own enrollments.
                                - ADMIN: Manage student enrollments.

                                Enrollment States:

                                - PENDING
                                - ENROLLED
                                - WITHDRAWING

                                Incomplete operations can be retried
                                manually using the same student and
                                course identifiers.
                                """)
                )

                .servers(List.of(

                        new Server()
                                .url("http://localhost:8090")
                                .description("API Gateway"),

                        new Server()
                                .url("http://localhost:8083")
                                .description("Direct Enrollment Service")
                ))

                .addSecurityItem(
                        new SecurityRequirement()
                                .addList(SECURITY_SCHEME_NAME)
                )

                .components(

                        new Components()

                                .addSecuritySchemes(

                                        SECURITY_SCHEME_NAME,

                                        new SecurityScheme()

                                                .name(
                                                        SECURITY_SCHEME_NAME
                                                )

                                                .type(
                                                        SecurityScheme.Type.HTTP
                                                )

                                                .scheme("bearer")

                                                .bearerFormat("JWT")

                                                .description(
                                                        "JWT access token from Auth Service"
                                                )
                                )
                );
    }
}
