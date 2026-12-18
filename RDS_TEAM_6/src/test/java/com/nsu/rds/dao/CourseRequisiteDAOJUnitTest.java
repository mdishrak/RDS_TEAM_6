package com.nsu.rds.dao;

import com.nsu.rds.model.Course;
import com.nsu.rds.model.CourseRequisite;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CourseRequisiteDAOJUnitTest {

    private final CourseDAO courseDAO = new CourseDAO();
    private final CourseRequisiteDAO requisiteDAO = new CourseRequisiteDAO();

    private String mainCourseCode;
    private String prerequisiteCourseCode;

    @BeforeEach
    void setUp() throws Exception {
        String suffix = UUID.randomUUID()
                .toString().replace("-", "").substring(0, 7).toUpperCase();

        mainCourseCode = "M" + suffix;
        prerequisiteCourseCode = "P" + suffix;

        courseDAO.addCourse(new Course(
                mainCourseCode, "JUnit Main Course",
                new BigDecimal("3.0"), "ECE", "ACTIVE"
        ));

        courseDAO.addCourse(new Course(
                prerequisiteCourseCode, "JUnit Requisite Course",
                new BigDecimal("3.0"), "ECE", "ACTIVE"
        ));
    }

    @AfterEach
    void tearDown() throws Exception {
        if (mainCourseCode != null) {
            requisiteDAO.deleteAllRequisites(mainCourseCode);
            courseDAO.deleteCourse(mainCourseCode);
        }
        if (prerequisiteCourseCode != null) {
            requisiteDAO.deleteAllRequisites(prerequisiteCourseCode);
            courseDAO.deleteCourse(prerequisiteCourseCode);
        }
    }

    private CourseRequisite createRequisite(String type) {
        return new CourseRequisite(
                mainCourseCode,
                prerequisiteCourseCode,
                type,
                "C"
        );
    }

    @Test
    void shouldAddRequisiteAndFindIt() throws Exception {
        assertTrue(requisiteDAO.addRequisite(createRequisite("PREREQUISITE")));

        assertTrue(requisiteDAO.requisiteExists(
                mainCourseCode, prerequisiteCourseCode));
    }

    @Test
    void shouldRetrieveAllRequisitesForCourse() throws Exception {
        requisiteDAO.addRequisite(createRequisite("PREREQUISITE"));

        List<CourseRequisite> results =
                requisiteDAO.getRequisitesByCourse(mainCourseCode);

        assertEquals(1, results.size());
        assertEquals(prerequisiteCourseCode,
                results.get(0).getRequisiteCode());
        assertEquals("PREREQUISITE", results.get(0).getRequisiteType());
    }

    @Test
    void shouldRetrievePrerequisitesOnly() throws Exception {
        requisiteDAO.addRequisite(createRequisite("PREREQUISITE"));

        List<CourseRequisite> results =
                requisiteDAO.getPrerequisites(mainCourseCode);

        assertEquals(1, results.size());
        assertEquals("PREREQUISITE", results.get(0).getRequisiteType());
    }

    @Test
    void shouldRetrieveCorequisitesOnly() throws Exception {
        requisiteDAO.addRequisite(createRequisite("COREQUISITE"));

        List<CourseRequisite> results =
                requisiteDAO.getCorequisites(mainCourseCode);

        assertEquals(1, results.size());
        assertEquals("COREQUISITE", results.get(0).getRequisiteType());
    }

    @Test
    void shouldUpdateMinimumGrade() throws Exception {
        requisiteDAO.addRequisite(createRequisite("PREREQUISITE"));

        List<CourseRequisite> before =
                requisiteDAO.getRequisitesByCourse(mainCourseCode);
        long requisiteId = before.get(0).getRequisiteId();

        assertTrue(requisiteDAO.updateMinimumGrade(requisiteId, "B"));

        List<CourseRequisite> after =
                requisiteDAO.getRequisitesByCourse(mainCourseCode);
        assertEquals("B", after.get(0).getMinGrade());
    }

    @Test
    void shouldDeleteSpecificRequisite() throws Exception {
        requisiteDAO.addRequisite(createRequisite("PREREQUISITE"));

        long requisiteId = requisiteDAO
                .getRequisitesByCourse(mainCourseCode)
                .get(0).getRequisiteId();

        assertTrue(requisiteDAO.deleteRequisite(requisiteId));
        assertFalse(requisiteDAO.requisiteExists(
                mainCourseCode, prerequisiteCourseCode));
        assertFalse(requisiteDAO.deleteRequisite(requisiteId));
    }

    @Test
    void shouldDeleteAllRequisitesForCourse() throws Exception {
        requisiteDAO.addRequisite(createRequisite("PREREQUISITE"));

        assertTrue(requisiteDAO.deleteAllRequisites(mainCourseCode));
        assertTrue(requisiteDAO.getRequisitesByCourse(mainCourseCode).isEmpty());
    }

    @Test
    void shouldReturnFalseWhenRequisiteDoesNotExist() throws Exception {
        assertFalse(requisiteDAO.requisiteExists(
                mainCourseCode, prerequisiteCourseCode));
    }
}
