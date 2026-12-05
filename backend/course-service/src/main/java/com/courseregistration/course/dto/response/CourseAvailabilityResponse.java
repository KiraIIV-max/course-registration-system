package com.courseregistration.course.dto.response;

public record CourseAvailabilityResponse(

        Long courseId,

        String courseCode,

        Integer capacity,

        Integer seatsTaken,

        Integer availableSeats,

        boolean available

) {
}