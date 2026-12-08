package com.courseregistration.course.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;

import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;

import io.swagger.v3.oas.models.servers.Server;

import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;

import io.swagger.v3.oas.models.tags.Tag;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME =
            "bearerAuth";

    @Bean
    public OpenAPI courseServiceOpenAPI() {

        return new OpenAPI()

                // ==========================================
                // API INFORMATION
                // ==========================================

                .info(
                        new Info()

                                .title(
                                        "Course Registration - Course Service"
                                )

                                .version("1.0.0")

                                .description(
                                        """
                                        # Course Management REST API

                                        The Course Service is responsible for
                                        managing university courses within the
                                        Course Registration System.

                                        ## Features

                                        - Create new courses
                                        - Retrieve all courses
                                        - Retrieve a course by ID
                                        - Update existing courses
                                        - Delete courses
                                        - Check course availability
                                        - Dynamic search and filtering
                                        - Course capacity management
                                        - Concurrent seat reservation protection
                                        - JWT authentication
                                        - Role-based authorization

                                        ## Search and Filtering

                                        The course listing endpoint supports:

                                        - keyword: Search by title or course code
                                        - semester: Filter by semester
                                        - available: Filter by seat availability
                                        - creditHours: Filter by credit hours
                                        - instructorName: Search by instructor

                                        Multiple filters can be combined.

                                        Text matching is case-insensitive.

                                        ## Roles and Permissions

                                        ### ADMIN

                                        - Create courses
                                        - View and search courses
                                        - Update courses
                                        - Delete courses
                                        - Check course availability

                                        ### STUDENT

                                        - View courses
                                        - Search and filter courses
                                        - View course details
                                        - Check course availability

                                        ## Business Rules

                                        - Course codes must be unique.
                                        - Credit hours must be greater than zero.
                                        - Course capacity must be greater than zero.
                                        - Occupied seats cannot exceed capacity.
                                        - Occupied seats cannot be negative.
                                        - Capacity cannot be reduced below occupied seats.
                                        - Courses with occupied seats cannot be deleted.
                                        - Concurrent seat reservations use pessimistic locking.

                                        ## Authentication

                                        Obtain a JWT access token from:

                                        POST /api/auth/login

                                        Using the API Gateway:

                                        http://localhost:8090/api/auth/login

                                        Click Authorize and enter the JWT access token.

                                        ## Architecture

                                        - Spring Boot
                                        - Spring Data JPA
                                        - Hibernate ORM
                                        - PostgreSQL
                                        - Spring Security
                                        - JWT
                                        - Netflix Eureka
                                        - Spring Cloud Gateway
                                        - Docker

                                        Seat reservation and release are currently
                                        internal service operations, not public
                                        REST endpoints.
                                        """
                                )

                                .contact(
                                        new Contact()
                                                .name(
                                                        "Course Registration Development Team"
                                                )
                                                .url(
                                                        "https://github.com/KiraIIV-max/course-registration-system"
                                                )
                                )
                )

                // ==========================================
                // API SERVERS
                // ==========================================

                .servers(
                        List.of(

                                new Server()
                                        .url(
                                                "http://localhost:8082"
                                        )
                                        .description(
                                                "Direct Course Service - Development"
                                        ),

                                new Server()
                                        .url(
                                                "http://localhost:8090"
                                        )
                                        .description(
                                                "API Gateway - Unified Entry Point"
                                        )
                        )
                )

                // ==========================================
                // API TAGS
                // ==========================================

                .tags(
                        List.of(

                                new Tag()
                                        .name("Course Management")
                                        .description(
                                                """
                                                Course creation, retrieval,
                                                updates, deletion, search,
                                                filtering and availability.
                                                """
                                        )
                        )
                )

                // ==========================================
                // GLOBAL SECURITY
                // ==========================================

                .addSecurityItem(
                        new SecurityRequirement()
                                .addList(
                                        SECURITY_SCHEME_NAME
                                )
                )

                // ==========================================
                // JWT SECURITY SCHEME
                // ==========================================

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
                                                        """
                                                        JWT access token issued
                                                        by the Auth Service.

                                                        Login using
                                                        POST /api/auth/login.

                                                        Enter the access token
                                                        without the Bearer prefix.
                                                        """
                                                )
                                )
                );
    }
}