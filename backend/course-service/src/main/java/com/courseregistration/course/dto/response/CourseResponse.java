package com.courseregistration.course.dto.response;

public record CourseResponse(

        Long id,

        String courseCode,

        String title,

        String description,

        Integer creditHours,

        Integer capacity,

        Integer seatsTaken,

        Integer availableSeats,

        boolean available,

        String instructorName,

        String semester

) {
}