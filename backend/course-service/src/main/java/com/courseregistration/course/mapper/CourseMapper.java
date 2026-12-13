package com.courseregistration.course.mapper;

import com.courseregistration.course.entity.Course;
import com.courseregistration.course.dto.response.CourseResponse;
import com.courseregistration.course.dto.response.CourseAvailabilityResponse;

public final class CourseMapper {

    private CourseMapper() {
    }

    public static CourseResponse toResponse(Course course) {

        return new CourseResponse(
                course.getId(),
                course.getCourseCode(),
                course.getTitle(),
                course.getDescription(),
                course.getCreditHours(),
                course.getCapacity(),
                course.getSeatsTaken(),
                course.getAvailableSeats(),
                course.isAvailable(),
                course.getInstructorName(),
                course.getSemester(),
                course.isArchived()
        );
    }

    public static CourseAvailabilityResponse toAvailabilityResponse(
            Course course
    ) {

        return new CourseAvailabilityResponse(
                course.getId(),
                course.getCourseCode(),
                course.getCapacity(),
                course.getSeatsTaken(),
                course.getAvailableSeats(),
                course.isAvailable()
        );
    }
}