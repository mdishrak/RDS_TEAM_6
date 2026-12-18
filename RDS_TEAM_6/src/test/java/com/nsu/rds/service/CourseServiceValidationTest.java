package com.nsu.rds.service;

import com.nsu.rds.model.Course;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests input validation performed by CourseService.
 *
 * These tests intentionally use invalid inputs that should be rejected
 * before CourseService attempts to access PostgreSQL.
 */
class CourseServiceValidationTest {

    private CourseService service;

    @BeforeEach
    void setUp() {
        service = new CourseService();
    }

    private Course validCourse() {
        return new Course(
                "TST900",
                "JUnit Validation Test",
                new BigDecimal("3.0"),
                "ECE",
                "ACTIVE"
        );
    }

    @Test
    void shouldRejectNullCourse() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.addCourse(null)
        );
    }

    @Test
    void shouldRejectBlankCourseCode() {
        Course course = validCourse();
        course.setCourseCode(" ");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addCourse(course)
        );
    }

    @Test
    void shouldRejectBlankCourseTitle() {
        Course course = validCourse();
        course.setTitle("");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addCourse(course)
        );
    }

    @Test
    void shouldRejectMissingDepartmentCode() {
        Course course = validCourse();
        course.setDepartmentCode(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addCourse(course)
        );
    }

    @Test
    void shouldRejectNullCredits() {
        Course course = validCourse();
        course.setCredits(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addCourse(course)
        );
    }

    @Test
    void shouldRejectCreditsBelowDatabaseMinimum() {
        Course course = validCourse();
        course.setCredits(new BigDecimal("0.4"));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addCourse(course)
        );
    }

    @Test
    void shouldRejectZeroCredits() {
        Course course = validCourse();
        course.setCredits(BigDecimal.ZERO);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addCourse(course)
        );
    }

    @Test
    void shouldRejectNegativeCredits() {
        Course course = validCourse();
        course.setCredits(new BigDecimal("-1.0"));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addCourse(course)
        );
    }

    @Test
    void shouldRejectCreditsAboveDatabaseMaximum() {
        Course course = validCourse();
        course.setCredits(new BigDecimal("12.1"));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addCourse(course)
        );
    }

    @Test
    void shouldRejectUnsupportedCourseStatus() {
        Course course = validCourse();
        course.setStatus("PENDING");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addCourse(course)
        );
    }

    @Test
    void shouldRejectInvalidStatusInSearch() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.searchCourses(
                        null,
                        null,
                        "PENDING",
                        null
                )
        );
    }

    @Test
    void shouldRejectBlankCourseCodeWhenRetrieving() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.getCourseByCode(" ")
        );
    }

    @Test
    void shouldRejectBlankCourseCodeWhenDeleting() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.deleteCourse(" ")
        );
    }
}
