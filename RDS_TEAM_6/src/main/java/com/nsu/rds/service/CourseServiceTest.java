package com.nsu.rds.service;

import com.nsu.rds.model.Course;
import com.nsu.rds.model.CourseRequisite;

import java.math.BigDecimal;
import java.util.List;

/**
 * CourseServiceTest
 *
 * Functionalities:
 * 1. Test adding courses through CourseService.
 * 2. Test retrieving courses.
 * 3. Test updating course information.
 * 4. Test adding prerequisite relationships.
 * 5. Test circular prerequisite detection.
 * 6. Test duplicate course validation.
 * 7. Clean up temporary test records.
 *
 * This class tests the business logic implemented in CourseService.
 */

public class CourseServiceTest {

    public static void main(String[] args) {

        CourseService service = new CourseService();

        String code1 = "TST101";
        String code2 = "TST102";

        try {

            // CREATE: Prepare two temporary courses
            Course course1 = new Course();
            course1.setCourseCode(code1);
            course1.setTitle("Temporary Test Course 101");
            course1.setCredits(new BigDecimal("3.0"));
            course1.setDepartmentCode("ECE");
            course1.setStatus("ACTIVE");

            Course course2 = new Course();
            course2.setCourseCode(code2);
            course2.setTitle("Temporary Test Course 102");
            course2.setCredits(new BigDecimal("3.0"));
            course2.setDepartmentCode("ECE");
            course2.setStatus("ACTIVE");

            // Make sure the test codes are available
            if (service.getCourseByCode(code1) != null
                    || service.getCourseByCode(code2) != null) {

                System.out.println(
                        "Test stopped: TST101 or TST102 already exists.");
                return;
            }

            System.out.println("COURSE SERVICE TEST");
            System.out.println("------------------------------");

            // Test CREATE
            System.out.println("CREATE TST101: "
                    + service.addCourse(course1));

            System.out.println("CREATE TST102: "
                    + service.addCourse(course2));

            // Test READ
            Course found = service.getCourseByCode(code1);

            System.out.println("READ: "
                    + (found != null ? found.getTitle() : "Not found"));

            // Test UPDATE
            found.setTitle("Updated Temporary Course 101");

            System.out.println("UPDATE: "
                    + service.updateCourse(found));

            // Test duplicate validation
            try {
                service.addCourse(course1);
                System.out.println("DUPLICATE CHECK: FAILED");
            } catch (IllegalArgumentException e) {
                System.out.println("DUPLICATE CHECK: PASSED");
            }

            // Add a prerequisite:
            // TST101 is a prerequisite for TST102
            CourseRequisite requisite = new CourseRequisite();

            requisite.setCourseCode(code2);
            requisite.setRequisiteCode(code1);
            requisite.setRequisiteType("PREREQUISITE");
            requisite.setMinGrade("C");

            System.out.println("ADD PREREQUISITE: "
                    + service.addRequisite(requisite));

            // Test circular prerequisite detection:
            // TST102 cannot also be a prerequisite for TST101
            CourseRequisite circular = new CourseRequisite();

            circular.setCourseCode(code1);
            circular.setRequisiteCode(code2);
            circular.setRequisiteType("PREREQUISITE");
            circular.setMinGrade("C");

            try {
                service.addRequisite(circular);
                System.out.println("CIRCULAR CHECK: FAILED");
            } catch (IllegalArgumentException e) {
                System.out.println("CIRCULAR CHECK: PASSED");
                System.out.println("Reason: " + e.getMessage());
            }

            // Test retrieving prerequisites
            List<CourseRequisite> prerequisites =
                    service.getPrerequisites(code2);

            System.out.println("PREREQUISITES FOUND: "
                    + prerequisites.size());

        } catch (Exception e) {

            System.out.println("TEST ERROR!");
            e.printStackTrace();

        } finally {

            // CLEANUP: Remove temporary records
            try {
                service.deleteAllRequisites(code1);
                service.deleteAllRequisites(code2);

                service.deleteCourse(code1);
                service.deleteCourse(code2);

                System.out.println("------------------------------");
                System.out.println("Temporary test records cleaned up.");

            } catch (Exception e) {
                System.out.println("CLEANUP ERROR!");
                e.printStackTrace();
            }
        }
    }
}