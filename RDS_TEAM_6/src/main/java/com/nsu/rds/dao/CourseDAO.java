/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.nsu.rds.dao;

import com.nsu.rds.model.Course;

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
}