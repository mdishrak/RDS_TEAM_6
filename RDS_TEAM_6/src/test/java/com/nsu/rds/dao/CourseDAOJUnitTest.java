package com.nsu.rds.dao;

import com.nsu.rds.model.Course;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CourseDAOJUnitTest {

    private final CourseDAO courseDAO = new CourseDAO();
    private String testCourseCode;

    @BeforeEach
    void setUp() throws Exception {
        testCourseCode = "T" + UUID.randomUUID()
                .toString().replace("-", "").substring(0, 7).toUpperCase();

        assertTrue(courseDAO.addCourse(new Course(
                testCourseCode,
                "JUnit DAO Test Course",
                new BigDecimal("3.0"),
                "ECE",
                "ACTIVE"
        )));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (testCourseCode != null) {
            courseDAO.deleteCourse(testCourseCode);
        }
    }

    @Test
    void shouldRetrieveCourseByCode() throws Exception {
        Course found = courseDAO.getCourseByCode(testCourseCode);

        assertNotNull(found);
        assertEquals(testCourseCode, found.getCourseCode());
        assertEquals("JUnit DAO Test Course", found.getTitle());
        assertEquals(new BigDecimal("3.0"), found.getCredits());
        assertEquals("ECE", found.getDepartmentCode());
        assertEquals("ACTIVE", found.getStatus());
    }

    @Test
    void shouldReturnNullForUnknownCourseCode() throws Exception {
        assertNull(courseDAO.getCourseByCode("NO_SUCH_COURSE"));
    }

    @Test
    void shouldRetrieveAllCoursesIncludingTestCourse() throws Exception {
        List<Course> courses = courseDAO.getAllCourses();

        assertTrue(courses.stream()
                .anyMatch(course -> testCourseCode.equals(course.getCourseCode())));
    }

    @Test
    void shouldUpdateExistingCourse() throws Exception {
        Course course = courseDAO.getCourseByCode(testCourseCode);
        course.setTitle("Updated JUnit DAO Course");
        course.setCredits(new BigDecimal("4.0"));
        course.setStatus("INACTIVE");

        assertTrue(courseDAO.updateCourse(course));

        Course updated = courseDAO.getCourseByCode(testCourseCode);
        assertEquals("Updated JUnit DAO Course", updated.getTitle());
        assertEquals(new BigDecimal("4.0"), updated.getCredits());
        assertEquals("INACTIVE", updated.getStatus());
    }

    @Test
    void shouldReturnFalseWhenUpdatingUnknownCourse() throws Exception {
        Course missing = new Course(
                "NO_SUCH_COURSE",
                "Missing Course",
                new BigDecimal("3.0"),
                "ECE",
                "ACTIVE"
        );

        assertFalse(courseDAO.updateCourse(missing));
    }

    @Test
    void shouldSearchByCourseCodeOrTitle() throws Exception {
        List<Course> byCode = courseDAO.searchCourses(
                testCourseCode.toLowerCase(), null, null, null);

        List<Course> byTitle = courseDAO.searchCourses(
                "jUnIt dAo tEsT", null, null, null);

        assertTrue(byCode.stream()
                .anyMatch(course -> testCourseCode.equals(course.getCourseCode())));
        assertTrue(byTitle.stream()
                .anyMatch(course -> testCourseCode.equals(course.getCourseCode())));
    }

    @Test
    void shouldApplyCombinedSearchFilters() throws Exception {
        List<Course> results = courseDAO.searchCourses(
                "JUnit DAO Test",
                "ECE",
                "ACTIVE",
                new BigDecimal("3.0")
        );

        assertTrue(results.stream()
                .anyMatch(course -> testCourseCode.equals(course.getCourseCode())));
    }

    @Test
    void shouldDeleteCourse() throws Exception {
        assertTrue(courseDAO.deleteCourse(testCourseCode));
        assertNull(courseDAO.getCourseByCode(testCourseCode));
        testCourseCode = null;
    }

    @Test
    void shouldReturnFalseWhenDeletingUnknownCourse() throws Exception {
        assertFalse(courseDAO.deleteCourse("NO_SUCH_COURSE"));
    }
}
