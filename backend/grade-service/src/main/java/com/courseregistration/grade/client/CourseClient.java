package com.courseregistration.grade.client;

import com.courseregistration.grade.dto.CourseCreditResponse;

import org.springframework.cloud.openfeign.FeignClient;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "course-service")
public interface CourseClient {

    @GetMapping("/api/courses/{courseId}")
    CourseCreditResponse getCourseById(

            @PathVariable("courseId")
            Long courseId,

            @RequestHeader("Authorization")
            String authorization
    );
}
