package com.example.demo.client;

import com.example.demo.dto.CourseAvailabilityResponse;

import org.springframework.cloud.openfeign.FeignClient;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

@FeignClient(name = "course-service")
public interface CourseClient {

    @PostMapping(
            "/internal/courses/{courseId}/reserve/{reservationId}"
    )
    CourseAvailabilityResponse reserveSeat(

            @PathVariable("courseId")
            Long courseId,

            @PathVariable("reservationId")
            UUID reservationId,

            @RequestHeader("X-Internal-Api-Key")
            String internalApiKey
    );

    @PostMapping(
            "/internal/courses/{courseId}/release/{reservationId}"
    )
    CourseAvailabilityResponse releaseSeat(

            @PathVariable("courseId")
            Long courseId,

            @PathVariable("reservationId")
            UUID reservationId,

            @RequestHeader("X-Internal-Api-Key")
            String internalApiKey
    );
}
