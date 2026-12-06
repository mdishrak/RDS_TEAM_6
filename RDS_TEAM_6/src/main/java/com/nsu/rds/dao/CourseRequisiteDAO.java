package com.nsu.rds.dao;

import com.nsu.rds.model.CourseRequisite;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

 /**
  * CourseRequisiteDAO
  *
  * Functionalities:
  * 1. Add a prerequisite or corequisite to a course.
  * 2. Retrieve all requisites for a particular course.
  * 3. Retrieve prerequisites only.
  * 4. Retrieve corequisites only.
  * 5. Update the minimum grade required for a requisite.
  * 6. Delete a specific prerequisite or corequisite.
  * 7. Delete all requisites associated with a course.
  * 8. Check whether a particular requisite already exists.
  *
  * This class communicates directly with the PostgreSQL database
  * using JDBC and PreparedStatement.
  */

public class CourseRequisiteDAO {

    // CREATE: Add a prerequisite or corequisite
    public boolean addRequisite(CourseRequisite requisite)
            throws SQLException {

        String sql = """
                INSERT INTO course_requisites
                (course_code, requisite_code, requisite_type, min_grade)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, requisite.getCourseCode());
            ps.setString(2, requisite.getRequisiteCode());
            ps.setString(3, requisite.getRequisiteType());
            ps.setString(4, requisite.getMinGrade());

            return ps.executeUpdate() > 0;
        }
    }

    // READ: Retrieve all requisites for a course
    public List<CourseRequisite> getRequisitesByCourse(String courseCode)
            throws SQLException {

        List<CourseRequisite> requisites = new ArrayList<>();

        String sql = """
                SELECT * FROM course_requisites
                WHERE course_code = ?
                ORDER BY requisite_type, requisite_code
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, courseCode);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    CourseRequisite requisite = new CourseRequisite();

                    requisite.setRequisiteId(rs.getLong("requisite_id"));
                    requisite.setCourseCode(rs.getString("course_code"));
                    requisite.setRequisiteCode(rs.getString("requisite_code"));
                    requisite.setRequisiteType(rs.getString("requisite_type"));
                    requisite.setMinGrade(rs.getString("min_grade"));

                    requisites.add(requisite);
                }
            }
        }

        return requisites;
    }

    // READ: Retrieve prerequisites only
    public List<CourseRequisite> getPrerequisites(String courseCode)
            throws SQLException {

        List<CourseRequisite> requisites = new ArrayList<>();

        String sql = """
                SELECT * FROM course_requisites
                WHERE course_code = ?
                AND requisite_type = 'PREREQUISITE'
                ORDER BY requisite_code
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, courseCode);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    CourseRequisite requisite = new CourseRequisite();

                    requisite.setRequisiteId(rs.getLong("requisite_id"));
                    requisite.setCourseCode(rs.getString("course_code"));
                    requisite.setRequisiteCode(rs.getString("requisite_code"));
                    requisite.setRequisiteType(rs.getString("requisite_type"));
                    requisite.setMinGrade(rs.getString("min_grade"));

                    requisites.add(requisite);
                }
            }
        }

        return requisites;
    }

    // READ: Retrieve corequisites only
    public List<CourseRequisite> getCorequisites(String courseCode)
            throws SQLException {

        List<CourseRequisite> requisites = new ArrayList<>();

        String sql = """
                SELECT * FROM course_requisites
                WHERE course_code = ?
                AND requisite_type = 'COREQUISITE'
                ORDER BY requisite_code
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, courseCode);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    CourseRequisite requisite = new CourseRequisite();

                    requisite.setRequisiteId(rs.getLong("requisite_id"));
                    requisite.setCourseCode(rs.getString("course_code"));
                    requisite.setRequisiteCode(rs.getString("requisite_code"));
                    requisite.setRequisiteType(rs.getString("requisite_type"));
                    requisite.setMinGrade(rs.getString("min_grade"));

                    requisites.add(requisite);
                }
            }
        }

        return requisites;
    }

    // UPDATE: Change the minimum required grade
    public boolean updateMinimumGrade(long requisiteId, String minGrade)
            throws SQLException {

        String sql = """
                UPDATE course_requisites
                SET min_grade = ?
                WHERE requisite_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, minGrade);
            ps.setLong(2, requisiteId);

            return ps.executeUpdate() > 0;
        }
    }

    // DELETE: Remove a specific requisite
    public boolean deleteRequisite(long requisiteId)
            throws SQLException {

        String sql = """
                DELETE FROM course_requisites
                WHERE requisite_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, requisiteId);

            return ps.executeUpdate() > 0;
        }
    }

    // DELETE: Remove all requisites associated with a course
    public boolean deleteAllRequisites(String courseCode)
            throws SQLException {

        String sql = """
                DELETE FROM course_requisites
                WHERE course_code = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, courseCode);

            return ps.executeUpdate() >= 0;
        }
    }

    // CHECK: Check whether a particular requisite exists
    public boolean requisiteExists(String courseCode, String requisiteCode)
            throws SQLException {

        String sql = """
                SELECT 1 FROM course_requisites
                WHERE course_code = ?
                AND requisite_code = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, courseCode);
            ps.setString(2, requisiteCode);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}