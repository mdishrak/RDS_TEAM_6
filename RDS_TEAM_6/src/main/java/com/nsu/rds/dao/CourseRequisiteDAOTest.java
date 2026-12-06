package com.nsu.rds.dao;

import com.nsu.rds.model.CourseRequisite;
import java.util.List;

/**
 * CourseRequisiteDAOTest
 *
 * Functionalities:
 * 1. Retrieve all prerequisites and corequisites for a course.
 * 2. Display prerequisite information.
 * 3. Display corequisite information.
 * 4. Display the total number of requisites.
 *
 * This class tests the READ functionalities of CourseRequisiteDAO.
 */

public class CourseRequisiteDAOTest {

    public static void main(String[] args) {

        CourseRequisiteDAO requisiteDAO = new CourseRequisiteDAO();

        // Test using an existing course
        String courseCode = "CSE215";

        try {

            // Retrieve all requisites
            List<CourseRequisite> requisites =
                    requisiteDAO.getRequisitesByCourse(courseCode);

            System.out.println("Requisites for " + courseCode);
            System.out.println("--------------------------------");

            for (CourseRequisite requisite : requisites) {

                System.out.println(
                        requisite.getRequisiteType() + " | "
                        + requisite.getRequisiteCode() + " | "
                        + "Minimum Grade: "
                        + requisite.getMinGrade()
                );
            }

            System.out.println("--------------------------------");
            System.out.println("Total requisites: " + requisites.size());

            // Retrieve prerequisites only
            List<CourseRequisite> prerequisites =
                    requisiteDAO.getPrerequisites(courseCode);

            System.out.println("\nTotal prerequisites: "
                    + prerequisites.size());

            // Retrieve corequisites only
            List<CourseRequisite> corequisites =
                    requisiteDAO.getCorequisites(courseCode);

            System.out.println("Total corequisites: "
                    + corequisites.size());

        } catch (Exception e) {

            System.out.println("Test failed!");
            e.printStackTrace();
        }
    }
}