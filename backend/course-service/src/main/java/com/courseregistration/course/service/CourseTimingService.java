package com.courseregistration.course.service;

import com.courseregistration.course.dto.request.CourseScheduleRequest;
import com.courseregistration.course.dto.request.RegistrationPeriodRequest;
import com.courseregistration.course.dto.response.CourseTimingResponse;

import com.courseregistration.course.entity.Course;

import com.courseregistration.course.exception.BusinessRuleException;
import com.courseregistration.course.exception.ResourceNotFoundException;

import com.courseregistration.course.repository.CourseRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

@Service
public class CourseTimingService {

    private static final ZoneId UNIVERSITY_ZONE =
            ZoneId.of("Africa/Cairo");

    private final CourseRepository courseRepository;

    public CourseTimingService(
            CourseRepository courseRepository) {

        this.courseRepository = courseRepository;
    }

    // Get Course Timing

    @Transactional(readOnly = true)
    public CourseTimingResponse getTiming(
            Long courseId) {

        validateCourseId(courseId);

        Course course = courseRepository
                .findById(courseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found with ID: "
                                + courseId
                        )
                );

        return toResponse(course);
    }

    // Update Course Schedule

    @Transactional
    public CourseTimingResponse updateSchedule(
            Long courseId,
            CourseScheduleRequest request) {

        Course course =
                findCourseForUpdate(courseId);

        if (course.isArchived()) throw new BusinessRuleException("Archived courses cannot be edited");

        DayOfWeek day = request.dayOfWeek();

        LocalTime start = request.startTime();

        LocalTime end = request.endTime();

        boolean allNull =
                day == null
                && start == null
                && end == null;

        if (!allNull) {

            if (day == null
                    || start == null
                    || end == null) {

                throw new BusinessRuleException(
                        "Day, start time and end time "
                        + "must be provided together"
                );
            }

            if (!start.isBefore(end)) {

                throw new BusinessRuleException(
                        "Start time must be before end time"
                );
            }
        }

        if (course.getSeatsTaken() > 0
                && (!java.util.Objects.equals(
                        course.getDayOfWeek(), day)
                    || !java.util.Objects.equals(
                        course.getStartTime(), start)
                    || !java.util.Objects.equals(
                        course.getEndTime(), end))) {

            throw new BusinessRuleException(
                    "Cannot change schedule while "
                    + "students are enrolled"
            );
        }

        course.setDayOfWeek(day);

        course.setStartTime(start);

        course.setEndTime(end);

        Course updatedCourse =
                courseRepository.saveAndFlush(course);

        return toResponse(updatedCourse);
    }

    // Update Registration Period

    @Transactional
    public CourseTimingResponse updateRegistrationPeriod(
            Long courseId,
            RegistrationPeriodRequest request) {

        Course course =
                findCourseForUpdate(courseId);

        if (course.isArchived()) throw new BusinessRuleException("Archived courses cannot be edited");

        LocalDateTime start =
                request.registrationStart();

        LocalDateTime end =
                request.registrationEnd();

        boolean allNull =
                start == null && end == null;

        if (!allNull) {

            if (start == null || end == null) {

                throw new BusinessRuleException(
                        "Registration start and end "
                        + "must be provided together"
                );
            }

            if (!start.isBefore(end)) {

                throw new BusinessRuleException(
                        "Registration start must be "
                        + "before registration end"
                );
            }
        }

        course.setRegistrationStart(start);

        course.setRegistrationEnd(end);

        Course updatedCourse =
                courseRepository.saveAndFlush(course);

        return toResponse(updatedCourse);
    }

    // Find Course With Lock

    private Course findCourseForUpdate(Long courseId) {

        validateCourseId(courseId);

        return courseRepository
                .findByIdForUpdate(courseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found with ID: "
                                + courseId
                        )
                );
    }

    // Validate Course ID

    private void validateCourseId(Long courseId) {

        if (courseId == null || courseId <= 0) {

            throw new BusinessRuleException(
                    "Course ID must be greater than zero"
            );
        }
    }

    // Map Response

    private CourseTimingResponse toResponse(
            Course course) {

        LocalDateTime now =
                LocalDateTime.now(UNIVERSITY_ZONE);

        return new CourseTimingResponse(

                course.getId(),

                course.getCourseCode(),

                course.getSemester(),

                course.getCreditHours(),

                course.getDayOfWeek(),

                course.getStartTime(),

                course.getEndTime(),

                course.getRegistrationStart(),

                course.getRegistrationEnd(),

                course.isRegistrationOpen(now)
        );
    }
}
