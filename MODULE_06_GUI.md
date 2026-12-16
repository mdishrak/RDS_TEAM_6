# NSU RDS — Module 06

## Course Catalog & Prerequisite Management

### 1. Overview

Module 06 provides an administrative interface for managing the university course catalog, prerequisites, and corequisites. The graphical user interface is developed using JavaFX and integrated with the existing service and DAO layers connected to PostgreSQL.

### 2. Features

**Course Catalog Management**

- Display all available courses.
- Search courses by course code.
- Add new courses.
- Edit existing course information.
- Delete courses.
- Manage course credits, departments, and active/inactive status.

**Prerequisite and Corequisite Management**

- View requisites associated with a selected course.
- Add prerequisites and corequisites.
- Modify minimum required grades.
- Remove existing requisite relationships.
- Utilize backend validation to prevent duplicate, self-referencing, and circular prerequisite relationships.

**Graphical User Interface**

- Unified administrative interface.
- Dynamic course and requisite tables.
- Input validation and confirmation dialogs.
- Context-sensitive button states.
- External CSS stylesheet.
- NSU-branded application header.

### 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application development |
| JavaFX 21 | Graphical user interface |
| JavaFX CSS | Interface styling |
| PostgreSQL | Database management |
| JDBC | Database connectivity |
| Maven | Build and dependency management |
| Git and GitHub | Version control and collaboration |

### 4. Architecture

The application follows a layered architecture:

GUI → Service Layer → DAO Layer → PostgreSQL Database

The GUI communicates with the existing service layer rather than directly executing SQL queries. This separates presentation, business logic, and database operations.

### 5. GUI File Structure

| File | Responsibility |
|---|---|
| `CourseCatalogApp.java` | Main interface, course table, search and course management |
| `CourseForm.java` | Course creation and editing forms |
| `RequisiteManagementView.java` | Prerequisite and corequisite management |
| `styles.css` | Application styling |
| `nsu-logo.png` | University emblem |

Java interface classes are located in `src/main/java/com/nsu/rds/view/`.

Visual resources are located in `src/main/resources/`.

### 6. Installation and Execution

**Prerequisites**

- JDK 21 or later.
- Apache Maven.
- PostgreSQL.
- Git.

**Database setup**

Create a PostgreSQL database named `rds_team_6`.

For standalone module development, execute the supplied SQL scripts in the following order:

1. `database/departments.sql`
2. `database/06_courses.sql`
3. `database/06_courses_data.sql`

The demo dataset contains 23 fictional courses and 14 requisite relationships.

Configure the database connection according to the project's database configuration and provide the database password through the `RDS_DB_PASSWORD` environment variable.

Navigate to the Maven project directory containing `pom.xml`.

Run:

`mvn clean compile javafx:run`

### 7. Validation

The application integrates GUI, service-layer and database constraints for:

- Duplicate course codes.
- Mandatory course information.
- Invalid credit values.
- Invalid course status.
- Duplicate requisite relationships.
- Self-referencing requisites.
- Circular prerequisite relationships.

The existing service layer uses Breadth-First Search (BFS) for circular prerequisite detection.

### 8. Scope and Integration

This interface focuses exclusively on administrative course catalog and requisite management.

Student registration, student academic records and visual dependency graphs are outside the current GUI scope.

Integration with the shared `CourseCatalogService` contract and `common.Grades` grading scale remains subject to the complete project integration specification.

### 9. Contribution

GUI development includes the main course catalog interface, course management forms, requisite management panel, service-layer integration, input validation and application styling.

The existing backend, database schema and prerequisite validation algorithms were developed separately by the backend contributor.

### 10. Testing Status

The application has been successfully launched with the supplied PostgreSQL demo dataset.

Formal regression testing and cross-module integration verification remain pending.

### 11. Academic Use

Developed as part of the North South University RDS Team 6 academic project. The supplied course records are fictional demonstration data.