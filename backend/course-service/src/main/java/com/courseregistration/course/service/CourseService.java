package com.courseregistration.course.service;

import com.courseregistration.course.dto.request.CreateCourseRequest;
import com.courseregistration.course.dto.request.UpdateCourseRequest;
import com.courseregistration.course.dto.response.CourseResponse;
import com.courseregistration.course.dto.response.CourseAvailabilityResponse;
import com.courseregistration.course.entity.Course;
import com.courseregistration.course.entity.ReservationStatus;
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
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class CourseService {
    private final CourseRepository courseRepository;
    private final CourseSeatReservationRepository reservationRepository;

    private final CourseDependencies dependencies;

    public CourseService(CourseRepository courseRepository, CourseSeatReservationRepository reservationRepository, CourseDependencies dependencies) {
        this.courseRepository = courseRepository;
        this.reservationRepository = reservationRepository;
        this.dependencies = dependencies;
    }

    @Transactional
    public CourseResponse createCourse(CreateCourseRequest request) {
        String courseCode = normalizeCourseCode(request.courseCode());
        validateCourseData(courseCode, request.title(), request.creditHours(), request.capacity());
        if (request.creditHours() > 18) throw new BusinessRuleException("Credit hours cannot exceed 18");
        if (courseRepository.existsByCourseCode(courseCode)) throw new DuplicateResourceException("Course code already exists: " + courseCode);
        Course course = new Course(courseCode, request.title().trim(), normalizeOptional(request.description()),
            request.creditHours(), request.capacity(), normalizeOptional(request.instructorName()), normalizeOptional(request.semester()));
        return CourseMapper.toResponse(courseRepository.saveAndFlush(course));
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream().filter(c -> !c.isArchived()).map(CourseMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> searchCourses(String keyword, String semester, Boolean available, Integer creditHours, String instructorName) {
        if (creditHours != null && creditHours <= 0) throw new BusinessRuleException("Credit hours must be greater than zero");
        if ((keyword == null || keyword.isBlank()) && (semester == null || semester.isBlank()) && available == null && creditHours == null && (instructorName == null || instructorName.isBlank())) return getAllCourses();
        Specification<Course> specification = CourseSpecification.withFilters(keyword, semester, available, creditHours, instructorName);
        return courseRepository.findAll(specification).stream().map(CourseMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long courseId) {
        return CourseMapper.toResponse(findCourseById(courseId));
    }

    @Transactional(readOnly = true)
    public CourseAvailabilityResponse getCourseAvailability(Long courseId) {
        return CourseMapper.toAvailabilityResponse(findCourseById(courseId));
    }

    @Transactional
    public CourseResponse updateCourse(Long courseId, UpdateCourseRequest request) {
        Course course = findCourseByIdForUpdate(courseId);
        if (course.isArchived()) throw new BusinessRuleException("Archived courses cannot be edited");
        String courseCode = normalizeCourseCode(request.courseCode());
        validateCourseData(courseCode, request.title(), request.creditHours(), request.capacity());
        if (request.creditHours() > 18 && !Objects.equals(course.getCreditHours(), request.creditHours())) throw new BusinessRuleException("Credit hours cannot exceed 18");
        if (courseRepository.existsByCourseCodeAndIdNot(courseCode, courseId)) throw new DuplicateResourceException("Course code already exists: " + courseCode);
        if (request.capacity() < course.getSeatsTaken()) throw new CourseCapacityException("Capacity cannot be less than occupied seats");
        String semester = normalizeOptional(request.semester());
        if (!Objects.equals(course.getCreditHours(), request.creditHours()) || !Objects.equals(course.getSemester(), semester)) {
            requireNoActiveReservations(courseId, course);
            dependencies.requireNoEnrollments(courseId);
            dependencies.requireNoGrades(courseId);
        }
        course.setCourseCode(courseCode);
        course.setTitle(request.title().trim());
        course.setDescription(normalizeOptional(request.description()));
        course.setCreditHours(request.creditHours());
        course.setCapacity(request.capacity());
        course.setInstructorName(normalizeOptional(request.instructorName()));
        course.setSemester(semester);
        return CourseMapper.toResponse(courseRepository.saveAndFlush(course));
    }

    @Transactional
    public void deleteCourse(Long courseId) {
        Course course = findCourseByIdForUpdate(courseId);
        if (course.isArchived()) return;
        requireNoActiveReservations(courseId, course);
        dependencies.requireNoEnrollments(courseId);
        // Soft deletion preserves reservation UUIDs and course credits for historic grades.
        course.archive();
        courseRepository.saveAndFlush(course);
    }

    @Transactional
    public CourseAvailabilityResponse reserveSeat(Long courseId) {
        Course course = findCourseByIdForUpdate(courseId);
        if (!course.isRegistrationOpen(LocalDateTime.now(ZoneId.of("Africa/Cairo")))) throw new CourseCapacityException("Course registration period is closed");
        if (!course.isAvailable()) throw new CourseCapacityException("No available seats for this course");
        course.setSeatsTaken(course.getSeatsTaken() + 1);
        return CourseMapper.toAvailabilityResponse(courseRepository.saveAndFlush(course));
    }

    @Transactional
    public CourseAvailabilityResponse releaseSeat(Long courseId) {
        Course course = findCourseByIdForUpdate(courseId);
        if (course.getSeatsTaken() <= 0) throw new CourseCapacityException("No occupied seats to release");
        course.setSeatsTaken(course.getSeatsTaken() - 1);
        return CourseMapper.toAvailabilityResponse(courseRepository.saveAndFlush(course));
    }

    private void requireNoActiveReservations(Long courseId, Course course) {
        if (course.getSeatsTaken() > 0 || reservationRepository.existsByCourse_IdAndStatus(courseId, ReservationStatus.RESERVED)) {
            throw new CourseCapacityException("Course has occupied seats or active reservations; complete withdrawals first");
        }
    }

    private Course findCourseById(Long courseId) {
        validateCourseId(courseId);
        return courseRepository.findById(courseId).orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + courseId));
    }

    private Course findCourseByIdForUpdate(Long courseId) {
        validateCourseId(courseId);
        return courseRepository.findByIdForUpdate(courseId).orElseThrow(() -> new ResourceNotFoundException("Course not found with ID: " + courseId));
    }

    private void validateCourseId(Long courseId) {
        if (courseId == null || courseId <= 0) throw new BusinessRuleException("Course ID must be greater than zero");
    }

    private void validateCourseData(String courseCode, String title, Integer creditHours, Integer capacity) {
        if (courseCode == null || courseCode.isBlank() || courseCode.length() > 20) throw new BusinessRuleException("Course code must contain 1 to 20 characters");
        if (title == null || title.isBlank()) throw new BusinessRuleException("Course title is required");
        if (creditHours == null || creditHours <= 0) throw new BusinessRuleException("Credit hours must be greater than zero");
        if (capacity == null || capacity <= 0) throw new BusinessRuleException("Capacity must be greater than zero");
    }

    private String normalizeCourseCode(String courseCode) {
        return courseCode == null ? null : courseCode.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
