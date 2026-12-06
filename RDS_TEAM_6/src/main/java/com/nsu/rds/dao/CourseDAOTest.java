package com.nsu.rds.dao;

import com.nsu.rds.model.Course;
import java.math.BigDecimal;

public class CourseDAOTest {

    public static void main(String[] args) {

        CourseDAO courseDAO = new CourseDAO();

        try {

            // CREATE: Create a temporary course
            Course course = new Course();

            course.setCourseCode("TST100");
            course.setTitle("Temporary Test Course");
            course.setCredits(new BigDecimal("3.0"));
            course.setDepartmentCode("ECE");
            course.setStatus("ACTIVE");

            // Make sure this test course doesn't already exist
            if (courseDAO.getCourseByCode("TST100") != null) {
                System.out.println("TST100 already exists. Test stopped.");
                return;
            }

            boolean added = courseDAO.addCourse(course);
            System.out.println("CREATE: " + added);

            // READ: Check whether the course was added
            Course found = courseDAO.getCourseByCode("TST100");

            System.out.println("READ: " +
                    (found != null ? found.getTitle() : "Not found"));

            // UPDATE: Change the course title
            found.setTitle("Updated Test Course");

            boolean updated = courseDAO.updateCourse(found);
            System.out.println("UPDATE: " + updated);

            // DELETE: Remove the temporary course
            boolean deleted = courseDAO.deleteCourse("TST100");
            System.out.println("DELETE: " + deleted);

            // VERIFY: Check whether deletion worked
            Course deletedCourse = courseDAO.getCourseByCode("TST100");

            System.out.println("Deletion verified: " +
                    (deletedCourse == null));

        } catch (Exception e) {

            System.out.println("Test failed!");
            e.printStackTrace();
        }
    }
}