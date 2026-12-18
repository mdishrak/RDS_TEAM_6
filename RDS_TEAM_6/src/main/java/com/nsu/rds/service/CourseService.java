package com.nsu.rds.service;

import com.nsu.rds.dao.CourseDAO;
import com.nsu.rds.dao.CourseRequisiteDAO;
import com.nsu.rds.model.Course;
import com.nsu.rds.model.CourseRequisite;

import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/**
 * CourseService
 *
 * Functionalities:
 * 1. Validate course information before database operations.
 * 2. Add new courses while preventing duplicate course codes.
 * 3. Retrieve all courses and individual courses.
 * 4. Update existing course information.
 * 5. Delete courses from the catalog.
 * 6. Add prerequisites and corequisites.
 * 7. Verify that prerequisite and corequisite courses exist.
 * 8. Prevent a course from being its own requisite.
 * 9. Prevent duplicate prerequisite/corequisite relationships.
 * 10. Detect circular prerequisite relationships.
 * 11. Retrieve prerequisites and corequisites.
 * 12. Update minimum required grades.
 * 13. Delete prerequisite/corequisite relationships.
 *
 * This class contains the business logic of the application.
 * It communicates with the database through DAO classes.
 */

public class CourseService {

    private final CourseDAO courseDAO;
    private final CourseRequisiteDAO requisiteDAO;

    // Constructor
    public CourseService() {
        this.courseDAO = new CourseDAO();
        this.requisiteDAO = new CourseRequisiteDAO();
    }

    // VALIDATION: Validate course information
    private void validateCourse(Course course) {

        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }

        if (course.getCourseCode() == null
                || course.getCourseCode().isBlank()) {
            throw new IllegalArgumentException("Course code is required.");
        }

        if (course.getTitle() == null || course.getTitle().isBlank()) {
            throw new IllegalArgumentException("Course title is required.");
        }

        if (course.getCredits() == null
        || course.getCredits().compareTo(new java.math.BigDecimal("0.5")) < 0
        || course.getCredits().compareTo(new java.math.BigDecimal("12.0")) > 0) {
    throw new IllegalArgumentException(
            "Credits must be between 0.5 and 12.0.");
}

        if (course.getDepartmentCode() == null
                || course.getDepartmentCode().isBlank()) {
            throw new IllegalArgumentException(
                    "Department code is required.");
        }

        if (course.getStatus() == null
                || !(course.getStatus().equals("ACTIVE")
                || course.getStatus().equals("INACTIVE"))) {
            throw new IllegalArgumentException(
                    "Status must be ACTIVE or INACTIVE.");
        }
    }

    // CREATE: Add a new course
    public boolean addCourse(Course course) throws SQLException {

        validateCourse(course);

        if (courseDAO.getCourseByCode(course.getCourseCode()) != null) {
            throw new IllegalArgumentException(
                    "A course with this code already exists.");
        }

        return courseDAO.addCourse(course);
    }

    // READ: Retrieve all courses
    public List<Course> getAllCourses() throws SQLException {
        return courseDAO.getAllCourses();
    }

    // READ: Retrieve a course by its code
    public Course getCourseByCode(String courseCode)
            throws SQLException {

        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Course code is required.");
        }

        return courseDAO.getCourseByCode(courseCode);
    }

    // UPDATE: Update an existing course
    public boolean updateCourse(Course course) throws SQLException {

        validateCourse(course);

        if (courseDAO.getCourseByCode(course.getCourseCode()) == null) {
            throw new IllegalArgumentException(
                    "Course does not exist.");
        }

        return courseDAO.updateCourse(course);
    }

    // DELETE: Delete a course
    public boolean deleteCourse(String courseCode)
            throws SQLException {

        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Course code is required.");
        }

        if (courseDAO.getCourseByCode(courseCode) == null) {
            throw new IllegalArgumentException(
                    "Course does not exist.");
        }

        return courseDAO.deleteCourse(courseCode);
    }

    // VALIDATION: Check whether both courses exist
    private void validateRequisiteCourses(
            String courseCode, String requisiteCode)
            throws SQLException {

        if (courseCode == null || requisiteCode == null
                || courseCode.isBlank() || requisiteCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Both course codes are required.");
        }

        if (courseCode.equals(requisiteCode)) {
            throw new IllegalArgumentException(
                    "A course cannot be its own requisite.");
        }

        if (courseDAO.getCourseByCode(courseCode) == null) {
            throw new IllegalArgumentException(
                    "The main course does not exist.");
        }

        if (courseDAO.getCourseByCode(requisiteCode) == null) {
            throw new IllegalArgumentException(
                    "The requisite course does not exist.");
        }
    }

    // VALIDATION: Detect circular prerequisite relationships
    private boolean createsCircularPrerequisite(
            String courseCode, String requisiteCode)
            throws SQLException {

        Queue<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();

        queue.add(requisiteCode);

        while (!queue.isEmpty()) {

            String currentCourse = queue.remove();

            if (!visited.add(currentCourse)) {
                continue;
            }

            if (currentCourse.equals(courseCode)) {
                return true;
            }

            List<CourseRequisite> prerequisites =
                    requisiteDAO.getPrerequisites(currentCourse);

            for (CourseRequisite prerequisite : prerequisites) {
                queue.add(prerequisite.getRequisiteCode());
            }
        }

        return false;
    }

    // CREATE: Add a prerequisite or corequisite
    public boolean addRequisite(CourseRequisite requisite)
            throws SQLException {

        if (requisite == null) {
            throw new IllegalArgumentException(
                    "Requisite cannot be null.");
        }

        String courseCode = requisite.getCourseCode();
        String requisiteCode = requisite.getRequisiteCode();
        String type = requisite.getRequisiteType();

        validateRequisiteCourses(courseCode, requisiteCode);

        if (type == null
                || !(type.equals("PREREQUISITE")
                || type.equals("COREQUISITE"))) {
            throw new IllegalArgumentException(
                    "Type must be PREREQUISITE or COREQUISITE.");
        }

        if (requisiteDAO.requisiteExists(courseCode, requisiteCode)) {
            throw new IllegalArgumentException(
                    "This requisite relationship already exists.");
        }

        if (type.equals("PREREQUISITE")
                && createsCircularPrerequisite(
                        courseCode, requisiteCode)) {

            throw new IllegalArgumentException(
                    "This prerequisite would create a circular dependency.");
        }

        if (requisite.getMinGrade() == null
                || requisite.getMinGrade().isBlank()) {
            requisite.setMinGrade("C");
        }

        return requisiteDAO.addRequisite(requisite);
    }

    // READ: Retrieve all requisites
    public List<CourseRequisite> getRequisites(String courseCode)
            throws SQLException {

        return requisiteDAO.getRequisitesByCourse(courseCode);
    }

    // READ: Retrieve prerequisites
    public List<CourseRequisite> getPrerequisites(String courseCode)
            throws SQLException {

        return requisiteDAO.getPrerequisites(courseCode);
    }

    // READ: Retrieve corequisites
    public List<CourseRequisite> getCorequisites(String courseCode)
            throws SQLException {

        return requisiteDAO.getCorequisites(courseCode);
    }

    // UPDATE: Change the minimum required grade
    public boolean updateMinimumGrade(long requisiteId, String minGrade)
            throws SQLException {

        if (minGrade == null || minGrade.isBlank()) {
            throw new IllegalArgumentException(
                    "Minimum grade cannot be empty.");
        }

        if (minGrade.length() > 2) {
            throw new IllegalArgumentException(
                    "Minimum grade cannot exceed 2 characters.");
        }

        return requisiteDAO.updateMinimumGrade(requisiteId, minGrade);
    }

    // DELETE: Remove a specific requisite
    public boolean deleteRequisite(long requisiteId)
            throws SQLException {

        return requisiteDAO.deleteRequisite(requisiteId);
    }

    // DELETE: Remove all requisites associated with a course
    public boolean deleteAllRequisites(String courseCode)
            throws SQLException {

        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Course code is required.");
        }

        return requisiteDAO.deleteAllRequisites(courseCode);
    }
        /**
     * SEARCH AND FILTER:
     *
     * Functionalities:
     * 1. Search courses using a keyword.
     * 2. Filter courses by department.
     * 3. Filter courses by status.
     * 4. Filter courses by credit hours.
     * 5. Combine multiple filters.
     *
     * Delegates database operations to CourseDAO.
     */

    public List<Course> searchCourses(
            String keyword,
            String departmentCode,
            String status,
            java.math.BigDecimal credits) throws SQLException {

        if (status != null && !status.isBlank()
                && !status.equals("ACTIVE")
                && !status.equals("INACTIVE")) {

            throw new IllegalArgumentException(
                    "Status must be ACTIVE or INACTIVE.");
        }

        return courseDAO.searchCourses(
                keyword, departmentCode, status, credits);
    }
}