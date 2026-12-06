/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.nsu.rds.dao;

import com.nsu.rds.model.Course;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    // READ: Retrieve all courses
    public List<Course> getAllCourses() throws SQLException {

        List<Course> courses = new ArrayList<>();

        String sql = "SELECT * FROM courses ORDER BY course_code";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Course course = new Course();

                course.setCourseCode(rs.getString("course_code"));
                course.setTitle(rs.getString("title"));
                course.setCredits(rs.getBigDecimal("credits"));
                course.setDepartmentCode(rs.getString("department_code"));
                course.setStatus(rs.getString("status"));

                courses.add(course);
            }
        }

        return courses;
    }

    // READ: Retrieve one course using its course code
    public Course getCourseByCode(String code) throws SQLException {

        String sql = "SELECT * FROM courses WHERE course_code = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, code);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Course course = new Course();

                    course.setCourseCode(rs.getString("course_code"));
                    course.setTitle(rs.getString("title"));
                    course.setCredits(rs.getBigDecimal("credits"));
                    course.setDepartmentCode(rs.getString("department_code"));
                    course.setStatus(rs.getString("status"));

                    return course;
                }
            }
        }

        return null;
    }

    // CREATE: Add a new course
    public boolean addCourse(Course course) throws SQLException {

        String sql = """
                INSERT INTO courses
                (course_code, title, credits, department_code, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getTitle());
            ps.setBigDecimal(3, course.getCredits());
            ps.setString(4, course.getDepartmentCode());
            ps.setString(5, course.getStatus());

            return ps.executeUpdate() > 0;
        }
    }

    // UPDATE: Modify an existing course
    public boolean updateCourse(Course course) throws SQLException {

        String sql = """
                UPDATE courses
                SET title = ?, credits = ?, department_code = ?, status = ?
                WHERE course_code = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, course.getTitle());
            ps.setBigDecimal(2, course.getCredits());
            ps.setString(3, course.getDepartmentCode());
            ps.setString(4, course.getStatus());
            ps.setString(5, course.getCourseCode());

            return ps.executeUpdate() > 0;
        }
    }

    // DELETE: Remove a course
    public boolean deleteCourse(String code) throws SQLException {

        String sql = "DELETE FROM courses WHERE course_code = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, code);

            return ps.executeUpdate() > 0;
        }
    }
        /**
     * SEARCH AND FILTER:
     *
     * Functionalities:
     * 1. Search courses by course code.
     * 2. Search courses by course title.
     * 3. Filter courses by department.
     * 4. Filter courses by status.
     * 5. Filter courses by credit hours.
     * 6. Combine multiple search criteria.
     *
     * * @param keyword Search term for course code or title.
 * @param departmentCode Department filter.
 * @param status Course status filter.
 * @param credits Credit hours filter.
 * @return List of courses matching the search criteria.
 * @throws SQLException If a database error occurs.
     */

    public List<Course> searchCourses(
            String keyword,
            String departmentCode,
            String status,
            BigDecimal credits) throws SQLException {

        List<Course> courses = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT * FROM courses WHERE 1=1"
        );

        List<Object> parameters = new ArrayList<>();

        // Search by course code or title
        if (keyword != null && !keyword.isBlank()) {

            sql.append(
                    " AND (LOWER(course_code) LIKE ? "
                    + "OR LOWER(title) LIKE ?)"
            );

            String searchValue = "%" + keyword.toLowerCase() + "%";

            parameters.add(searchValue);
            parameters.add(searchValue);
        }

        // Filter by department
        if (departmentCode != null && !departmentCode.isBlank()) {

            sql.append(" AND department_code = ?");
            parameters.add(departmentCode);
        }

        // Filter by status
        if (status != null && !status.isBlank()) {

            sql.append(" AND status = ?");
            parameters.add(status);
        }

        // Filter by credit hours
        if (credits != null) {

            sql.append(" AND credits = ?");
            parameters.add(credits);
        }

        sql.append(" ORDER BY course_code");

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                ps.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Course course = new Course();

                    course.setCourseCode(rs.getString("course_code"));
                    course.setTitle(rs.getString("title"));
                    course.setCredits(rs.getBigDecimal("credits"));
                    course.setDepartmentCode(
                            rs.getString("department_code"));
                    course.setStatus(rs.getString("status"));

                    courses.add(course);
                }
            }
        }

        return courses;
    }
}