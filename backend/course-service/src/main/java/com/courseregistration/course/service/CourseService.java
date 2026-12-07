package com.courseregistration.course.service;

import com.courseregistration.course.dto.request.CreateCourseRequest;
import com.courseregistration.course.dto.request.UpdateCourseRequest;
import com.courseregistration.course.dto.response.CourseResponse;
import com.courseregistration.course.dto.response.CourseAvailabilityResponse;

import com.courseregistration.course.entity.Course;

import com.courseregistration.course.exception.BusinessRuleException;
import com.courseregistration.course.exception.CourseCapacityException;
import com.courseregistration.course.exception.DuplicateResourceException;
import com.courseregistration.course.exception.ResourceNotFoundException;

import com.courseregistration.course.mapper.CourseMapper;
import com.courseregistration.course.repository.CourseRepository;
import com.courseregistration.course.repository.CourseSeatReservationRepository;
import com.courseregistration.course.specification.CourseSpecification;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    private final CourseSeatReservationRepository reservationRepository;

    public CourseService(
            CourseRepository courseRepository,
            CourseSeatReservationRepository reservationRepository
    ) {
        this.courseRepository = courseRepository;
        this.reservationRepository = reservationRepository;
    }

    // ==========================================
    // CREATE COURSE
    // ==========================================

    @Transactional
    public CourseResponse createCourse(CreateCourseRequest request) {

        String courseCode = normalizeCourseCode(
                request.courseCode()
        );

        validateCourseData(
                courseCode,
                request.title(),
                request.creditHours(),
                request.capacity()
        );

        if (courseRepository.existsByCourseCode(courseCode)) {

            throw new DuplicateResourceException(
                    "Course code already exists: " + courseCode
            );
        }

        Course course = new Course(
                courseCode,
                request.title().trim(),
                normalizeOptional(request.description()),
                request.creditHours(),
                request.capacity(),
                normalizeOptional(request.instructorName()),
                normalizeOptional(request.semester())
        );

        Course savedCourse =
                courseRepository.saveAndFlush(course);

        return CourseMapper.toResponse(savedCourse);
    }

    // ==========================================
    // GET ALL COURSES
    // ==========================================

    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {

        return courseRepository.findAll()
                .stream()
                .map(CourseMapper::toResponse)
                .toList();
    }

    // ==========================================
    // SEARCH AND FILTER COURSES
    // ==========================================

    @Transactional(readOnly = true)
    public List<CourseResponse> searchCourses(
            String keyword,
            String semester,
            Boolean available,
            Integer creditHours,
            String instructorName
    ) {

        if (creditHours != null && creditHours <= 0) {

            throw new BusinessRuleException(
                    "Credit hours must be greater than zero"
            );
        }

        if ((keyword == null || keyword.isBlank())
                && (semester == null || semester.isBlank())
                && available == null
                && creditHours == null
                && (instructorName == null
                    || instructorName.isBlank())) {

            return getAllCourses();
        }

        Specification<Course> specification =
                CourseSpecification.withFilters(
                        keyword,
                        semester,
                        available,
                        creditHours,
                        instructorName
                );

        return courseRepository.findAll(specification)
                .stream()
                .map(CourseMapper::toResponse)
                .toList();
    }

    // ==========================================
    // GET COURSE BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long courseId) {

        Course course = findCourseById(courseId);

        return CourseMapper.toResponse(course);
    }

    // ==========================================
    // GET COURSE AVAILABILITY
    // ==========================================

    @Transactional(readOnly = true)
    public CourseAvailabilityResponse getCourseAvailability(
            Long courseId
    ) {

        Course course = findCourseById(courseId);

        return CourseMapper.toAvailabilityResponse(course);
    }

    // ==========================================
    // UPDATE COURSE
    // ==========================================

    @Transactional
    public CourseResponse updateCourse(
            Long courseId,
            UpdateCourseRequest request
    ) {

        Course course = findCourseByIdForUpdate(courseId);

        String courseCode = normalizeCourseCode(
                request.courseCode()
        );

        validateCourseData(
                courseCode,
                request.title(),
                request.creditHours(),
                request.capacity()
        );

        if (courseRepository.existsByCourseCodeAndIdNot(
                courseCode,
                courseId
        )) {

            throw new DuplicateResourceException(
                    "Course code already exists: " + courseCode
            );
        }

        if (request.capacity() < course.getSeatsTaken()) {

            throw new CourseCapacityException(
                    "Capacity cannot be less than occupied seats"
            );
        }

        course.setCourseCode(courseCode);

        course.setTitle(request.title().trim());

        course.setDescription(
                normalizeOptional(request.description())
        );

        course.setCreditHours(request.creditHours());

        course.setCapacity(request.capacity());

        course.setInstructorName(
                normalizeOptional(request.instructorName())
        );

        course.setSemester(
                normalizeOptional(request.semester())
        );

        Course updatedCourse =
                courseRepository.saveAndFlush(course);

        return CourseMapper.toResponse(updatedCourse);
    }

    // ==========================================
    // DELETE COURSE
    // ==========================================

    @Transactional
    public void deleteCourse(Long courseId) {

        Course course = findCourseByIdForUpdate(courseId);

        // Rule 1:
        // Courses with occupied seats cannot be deleted.

        if (course.getSeatsTaken() > 0) {

            throw new BusinessRuleException(
                    "Cannot delete a course with occupied seats"
            );
        }

        // Rule 2:
        // Preserve course reservation history.

        if (reservationRepository.existsByCourse_Id(courseId)) {

            throw new CourseCapacityException(
                    "Cannot delete a course with reservation history"
            );
        }

        // Rule 3:
        // Only courses without occupied seats or reservation
        // history can be deleted.

        courseRepository.delete(course);

        courseRepository.flush();
    }

    // ==========================================
    // RESERVE SEAT
    // ==========================================

    @Transactional
    public CourseAvailabilityResponse reserveSeat(Long courseId) {

        Course course = findCourseByIdForUpdate(courseId);

        if (!course.isAvailable()) {

            throw new CourseCapacityException(
                    "No available seats for this course"
            );
        }

        course.setSeatsTaken(
                course.getSeatsTaken() + 1
        );

        Course updatedCourse =
                courseRepository.saveAndFlush(course);

        return CourseMapper.toAvailabilityResponse(
                updatedCourse
        );
    }

    // ==========================================
    // RELEASE SEAT
    // ==========================================

    @Transactional
    public CourseAvailabilityResponse releaseSeat(Long courseId) {

        Course course = findCourseByIdForUpdate(courseId);

        if (course.getSeatsTaken() <= 0) {

            throw new CourseCapacityException(
                    "No occupied seats to release"
            );
        }

        course.setSeatsTaken(
                course.getSeatsTaken() - 1
        );

        Course updatedCourse =
                courseRepository.saveAndFlush(course);

        return CourseMapper.toAvailabilityResponse(
                updatedCourse
        );
    }

    // ==========================================
    // FIND COURSE
    // ==========================================

    private Course findCourseById(Long courseId) {

        validateCourseId(courseId);

        return courseRepository.findById(courseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found with ID: "
                                        + courseId
                        )
                );
    }

    // ==========================================
    // FIND COURSE WITH PESSIMISTIC LOCK
    // ==========================================

    private Course findCourseByIdForUpdate(Long courseId) {

        validateCourseId(courseId);

        return courseRepository.findByIdForUpdate(courseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found with ID: "
                                        + courseId
                        )
                );
    }

    // ==========================================
    // VALIDATION
    // ==========================================

    private void validateCourseId(Long courseId) {

        if (courseId == null || courseId <= 0) {

            throw new BusinessRuleException(
                    "Course ID must be greater than zero"
            );
        }
    }

    private void validateCourseData(
            String courseCode,
            String title,
            Integer creditHours,
            Integer capacity
    ) {

        if (courseCode == null
                || courseCode.isBlank()
                || courseCode.length() > 20) {

            throw new BusinessRuleException(
                    "Course code must contain 1 to 20 characters"
            );
        }

        if (title == null || title.isBlank()) {

            throw new BusinessRuleException(
                    "Course title is required"
            );
        }

        if (creditHours == null || creditHours <= 0) {

            throw new BusinessRuleException(
                    "Credit hours must be greater than zero"
            );
        }

        if (capacity == null || capacity <= 0) {

            throw new BusinessRuleException(
                    "Capacity must be greater than zero"
            );
        }
    }

    // ==========================================
    // NORMALIZATION
    // ==========================================

    private String normalizeCourseCode(String courseCode) {

        if (courseCode == null) {
            return null;
        }

        return courseCode.trim()
                .toUpperCase(Locale.ROOT);
    }

    private String normalizeOptional(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}
