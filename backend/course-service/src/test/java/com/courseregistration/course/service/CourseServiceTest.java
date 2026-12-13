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

import com.courseregistration.course.repository.CourseRepository;
import com.courseregistration.course.repository.CourseSeatReservationRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private CourseSeatReservationRepository reservationRepository;

    @Mock
    private CourseDependencies dependencies;

    @InjectMocks
    private CourseService courseService;

    private Course course;

    private CreateCourseRequest createRequest;

    @BeforeEach
    void setUp() {

        course = new Course(
                "CS301",
                "Software Engineering II",
                "Software Design and Architecture",
                3,
                50,
                "Dr. Ahmed",
                "Fall 2026"
        );

        createRequest = new CreateCourseRequest(
                "CS301",
                "Software Engineering II",
                "Software Design and Architecture",
                3,
                50,
                "Dr. Ahmed",
                "Fall 2026"
        );
    }

    // ==========================================
    // CREATE COURSE TESTS
    // ==========================================

    @Test
    void createCourseSuccessfully() {

        when(courseRepository.existsByCourseCode("CS301"))
                .thenReturn(false);

        when(courseRepository.saveAndFlush(any(Course.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        CourseResponse response =
                courseService.createCourse(createRequest);

        assertNotNull(response);

        assertEquals("CS301", response.courseCode());

        assertEquals(50, response.capacity());

        assertEquals(0, response.seatsTaken());

        assertEquals(50, response.availableSeats());

        assertTrue(response.available());

        verify(courseRepository)
                .saveAndFlush(any(Course.class));
    }

    @Test
    void createCourseWithDuplicateCodeShouldFail() {

        when(courseRepository.existsByCourseCode("CS301"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> courseService.createCourse(createRequest)
        );

        verify(courseRepository, never())
                .saveAndFlush(any(Course.class));
    }

    @Test
    void createCourseWithInvalidCapacityShouldFail() {

        CreateCourseRequest invalidRequest =
                new CreateCourseRequest(
                        "CS301",
                        "Software Engineering II",
                        "Description",
                        3,
                        0,
                        "Dr. Ahmed",
                        "Fall 2026"
                );

        assertThrows(
                BusinessRuleException.class,
                () -> courseService.createCourse(invalidRequest)
        );

        verifyNoInteractions(courseRepository);
    }

    @Test
    void createCourseWithInvalidCreditHoursShouldFail() {

        CreateCourseRequest invalidRequest =
                new CreateCourseRequest(
                        "CS301",
                        "Software Engineering II",
                        "Description",
                        0,
                        50,
                        "Dr. Ahmed",
                        "Fall 2026"
                );

        assertThrows(
                BusinessRuleException.class,
                () -> courseService.createCourse(invalidRequest)
        );

        verifyNoInteractions(courseRepository);
    }

    @Test
    void createCourseShouldNormalizeCourseCode() {

        CreateCourseRequest request =
                new CreateCourseRequest(
                        " cs301 ",
                        "Software Engineering II",
                        null,
                        3,
                        50,
                        null,
                        null
                );

        when(courseRepository.existsByCourseCode("CS301"))
                .thenReturn(false);

        when(courseRepository.saveAndFlush(any(Course.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        CourseResponse response =
                courseService.createCourse(request);

        assertEquals("CS301", response.courseCode());
    }

    // ==========================================
    // GET COURSE TESTS
    // ==========================================

    @Test
    void getAllCoursesSuccessfully() {

        when(courseRepository.findAll())
                .thenReturn(List.of(course));

        List<CourseResponse> response =
                courseService.getAllCourses();

        assertEquals(1, response.size());

        assertEquals(
                "CS301",
                response.getFirst().courseCode()
        );

        verify(courseRepository).findAll();
    }

    @Test
    void getCourseByIdSuccessfully() {

        when(courseRepository.findById(1L))
                .thenReturn(Optional.of(course));

        CourseResponse response =
                courseService.getCourseById(1L);

        assertEquals("CS301", response.courseCode());

        assertEquals(50, response.capacity());
    }

    @Test
    void getNonExistingCourseShouldFail() {

        when(courseRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> courseService.getCourseById(99L)
        );
    }

    @Test
    void getCourseWithInvalidIdShouldFail() {

        assertThrows(
                BusinessRuleException.class,
                () -> courseService.getCourseById(0L)
        );

        verifyNoInteractions(courseRepository);
    }

    // ==========================================
    // UPDATE COURSE TESTS
    // ==========================================

    @Test
    void updateCourseSuccessfully() {

        UpdateCourseRequest request =
                new UpdateCourseRequest(
                        "CS301",
                        "Advanced Software Engineering",
                        "Updated Description",
                        4,
                        60,
                        "Dr. Ahmed",
                        "Spring 2027"
                );

        when(courseRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(course));

        when(courseRepository.existsByCourseCodeAndIdNot(
                "CS301", 1L
        )).thenReturn(false);

        when(courseRepository.saveAndFlush(course))
                .thenReturn(course);

        CourseResponse response =
                courseService.updateCourse(1L, request);

        assertEquals(
                "Advanced Software Engineering",
                response.title()
        );

        assertEquals(4, response.creditHours());

        assertEquals(60, response.capacity());
    }

    @Test
    void updateCourseWithDuplicateCodeShouldFail() {

        UpdateCourseRequest request =
                new UpdateCourseRequest(
                        "CS302",
                        "Updated Course",
                        null,
                        3,
                        50,
                        null,
                        null
                );

        when(courseRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(course));

        when(courseRepository.existsByCourseCodeAndIdNot(
                "CS302", 1L
        )).thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> courseService.updateCourse(1L, request)
        );

        verify(courseRepository, never())
                .saveAndFlush(any(Course.class));
    }

    @Test
    void reduceCapacityBelowReservedSeatsShouldFail() {

        course.setSeatsTaken(30);

        UpdateCourseRequest request =
                new UpdateCourseRequest(
                        "CS301",
                        "Software Engineering II",
                        null,
                        3,
                        20,
                        null,
                        null
                );

        when(courseRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(course));

        when(courseRepository.existsByCourseCodeAndIdNot(
                "CS301", 1L
        )).thenReturn(false);

        assertThrows(
                CourseCapacityException.class,
                () -> courseService.updateCourse(1L, request)
        );

        assertEquals(50, course.getCapacity());

        verify(courseRepository, never())
                .saveAndFlush(any(Course.class));
    }

    // ==========================================
    // DELETE COURSE TESTS
    // ==========================================

    @Test
    void deleteCourseSuccessfully() {
        when(courseRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(course));
        assertDoesNotThrow(() -> courseService.deleteCourse(1L));
        assertTrue(course.isArchived());
        assertFalse(course.isAvailable());
        verify(dependencies).requireNoEnrollments(1L);
        verify(courseRepository).saveAndFlush(course);
        verify(courseRepository, never()).delete(any(Course.class));
    }

    @Test
    void deleteCourseWithReservedSeatsShouldFail() {
        course.setSeatsTaken(10);
        when(courseRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(course));
        assertThrows(CourseCapacityException.class, () -> courseService.deleteCourse(1L));
        assertFalse(course.isArchived());
        verifyNoInteractions(dependencies);
        verify(courseRepository, never()).saveAndFlush(any(Course.class));
    }

    @Test
    void releasedReservationHistoryDoesNotPreventArchive() {
        when(courseRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(course));
        when(reservationRepository.existsByCourse_IdAndStatus(1L,
                com.courseregistration.course.entity.ReservationStatus.RESERVED)).thenReturn(false);
        courseService.deleteCourse(1L);
        assertTrue(course.isArchived());
        verify(courseRepository).saveAndFlush(course);
        verify(courseRepository, never()).delete(any(Course.class));
    }

    @Test
    void archiveWithOutstandingRequestsShouldFail() {
        when(courseRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(course));
        doThrow(new CourseCapacityException("Outstanding requests")).when(dependencies).requireNoEnrollments(1L);
        assertThrows(CourseCapacityException.class, () -> courseService.deleteCourse(1L));
        assertFalse(course.isArchived());
        verify(courseRepository, never()).saveAndFlush(any(Course.class));
    }

    @Test
    void editCreditsWithHistoricalGradesShouldFail() {
        when(courseRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(course));
        doThrow(new CourseCapacityException("Historical grades")).when(dependencies).requireNoGrades(1L);
        var request = new UpdateCourseRequest("CS301", "Software Engineering II", null, 4, 50, null, "Fall 2026");
        assertThrows(CourseCapacityException.class, () -> courseService.updateCourse(1L, request));
        assertEquals(3, course.getCreditHours());
        verify(courseRepository, never()).saveAndFlush(any(Course.class));
    }

    @Test
    void archivedCoursesAreHiddenFromCatalog() {
        course.archive();
        when(courseRepository.findAll()).thenReturn(List.of(course));
        assertTrue(courseService.getAllCourses().isEmpty());
    }

    @Test
    void rejectNewCourseWithMoreThan18Credits() {
        var request = new CreateCourseRequest("CS301", "Software Engineering II", null, 20, 50, null, "Fall 2026");
        assertThrows(BusinessRuleException.class, () -> courseService.createCourse(request));
    }

    // ==========================================
    // AVAILABILITY TESTS
    // ==========================================

    @Test
    void getCourseAvailabilitySuccessfully() {

        course.setSeatsTaken(15);

        when(courseRepository.findById(1L))
                .thenReturn(Optional.of(course));

        CourseAvailabilityResponse response =
                courseService.getCourseAvailability(1L);

        assertEquals(50, response.capacity());

        assertEquals(15, response.seatsTaken());

        assertEquals(35, response.availableSeats());

        assertTrue(response.available());
    }

    @Test
    void fullCourseShouldNotBeAvailable() {

        course.setSeatsTaken(50);

        when(courseRepository.findById(1L))
                .thenReturn(Optional.of(course));

        CourseAvailabilityResponse response =
                courseService.getCourseAvailability(1L);

        assertEquals(0, response.availableSeats());

        assertFalse(response.available());
    }

    // ==========================================
    // RESERVE SEAT TESTS
    // ==========================================

    @Test
    void reserveSeatSuccessfully() {

        course.setSeatsTaken(10);

        when(courseRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(course));

        when(courseRepository.saveAndFlush(course))
                .thenReturn(course);

        CourseAvailabilityResponse response =
                courseService.reserveSeat(1L);

        assertEquals(11, response.seatsTaken());

        assertEquals(39, response.availableSeats());

        verify(courseRepository)
                .findByIdForUpdate(1L);
    }

    @Test
    void reserveSeatInFullCourseShouldFail() {

        course.setSeatsTaken(50);

        when(courseRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(course));

        assertThrows(
                CourseCapacityException.class,
                () -> courseService.reserveSeat(1L)
        );

        assertEquals(50, course.getSeatsTaken());

        verify(courseRepository, never())
                .saveAndFlush(any(Course.class));
    }

    // ==========================================
    // RELEASE SEAT TESTS
    // ==========================================

    @Test
    void releaseSeatSuccessfully() {

        course.setSeatsTaken(10);

        when(courseRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(course));

        when(courseRepository.saveAndFlush(course))
                .thenReturn(course);

        CourseAvailabilityResponse response =
                courseService.releaseSeat(1L);

        assertEquals(9, response.seatsTaken());

        assertEquals(41, response.availableSeats());
    }

    @Test
    void releaseSeatWithoutReservationShouldFail() {

        course.setSeatsTaken(0);

        when(courseRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(course));

        assertThrows(
                CourseCapacityException.class,
                () -> courseService.releaseSeat(1L)
        );

        assertEquals(0, course.getSeatsTaken());

        verify(courseRepository, never())
                .saveAndFlush(any(Course.class));
    }
}
