package com.example.demo.dto;

public record CourseAvailabilityResponse(

        Long courseId,

        String courseCode,

        Integer capacity,

        Integer seatsTaken,

        Integer availableSeats,

        boolean available

) {
}
