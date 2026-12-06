package com.nsu.rds.service;

import com.nsu.rds.model.Course;
import java.math.BigDecimal;
import java.util.List;

/**
 * CourseSearchTest
 *
 * Functionalities:
 * 1. Test searching by course code.
 * 2. Test searching by course title.
 * 3. Test filtering by department.
 * 4. Test filtering by course status.
 * 5. Test filtering by credit hours.
 * 6. Test combining multiple filters.
 *
 * This class tests the search functionality of CourseService.
 */

public class CourseSearchTest {

    public static void main(String[] args) {

        CourseService service = new CourseService();

        try {

            // TEST 1: Search by course code
            System.out.println("TEST 1: Search by keyword");

            List<Course> results = service.searchCourses(
                    "CSE215", null, null, null);

            displayCourses(results);

            // TEST 2: Search by title
            System.out.println("\nTEST 2: Search by title");

            results = service.searchCourses(
                    "Programming", null, null, null);

            displayCourses(results);

            // TEST 3: Filter by department
            System.out.println("\nTEST 3: Filter by department");

            results = service.searchCourses(
                    null, "ECE", null, null);

            displayCourses(results);

            // TEST 4: Filter by status
            System.out.println("\nTEST 4: Filter by status");

            results = service.searchCourses(
                    null, null, "ACTIVE", null);

            displayCourses(results);

            // TEST 5: Filter by credits
            System.out.println("\nTEST 5: Filter by credits");

            results = service.searchCourses(
                    null, null, null, new BigDecimal("3.0"));

            displayCourses(results);

            // TEST 6: Combine filters
            System.out.println("\nTEST 6: Combined filters");

            results = service.searchCourses(
                    "Programming",
                    "ECE",
                    "ACTIVE",
                    new BigDecimal("3.0"));

            displayCourses(results);

        } catch (Exception e) {

            System.out.println("Search test failed!");
            e.printStackTrace();
        }
    }

    // Display search results
    private static void displayCourses(List<Course> courses) {

        if (courses.isEmpty()) {
            System.out.println("No courses found.");
            return;
        }

        for (Course course : courses) {

            System.out.println(
                    course.getCourseCode() + " | "
                    + course.getTitle() + " | "
                    + course.getDepartmentCode() + " | "
                    + course.getCredits() + " credits | "
                    + course.getStatus()
            );
        }

        System.out.println("Results found: " + courses.size());
    }
}