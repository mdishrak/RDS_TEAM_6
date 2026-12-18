# NSU RDS — Team 06

## Course Catalog & Prerequisite Management System

A JavaFX desktop application for managing university courses, course information, prerequisites, and corequisites using PostgreSQL.

**Institution:** North South University  
**Project:** RDS — Course Catalog & Prerequisite Management  
**Team:** Team 06  
**Module:** Module 06

---

# 1. Project Overview

The Course Catalog & Prerequisite Management System provides an administrative interface for maintaining a university course catalog.

The application allows users to:

- View all available courses.
- Add new courses.
- Edit existing courses.
- Delete courses.
- Search for courses.
- Manage prerequisites and corequisites.
- Modify minimum required grades.
- Activate or deactivate courses.

The application follows a layered architecture:

**JavaFX GUI → Service Layer → DAO Layer → PostgreSQL Database**

---

# 2. Technologies

| Technology      | Purpose                             |
| --------------- | ----------------------------------- |
| Java 21         | Application development             |
| JavaFX 21       | Desktop GUI                         |
| PostgreSQL      | Database                            |
| JDBC            | Database connectivity               |
| Maven           | Dependency management and execution |
| Git/GitHub      | Version control                     |
| Apache NetBeans | Development environment             |

**Note:** JavaFX dependencies are managed automatically through Maven. A separate JavaFX SDK installation is not required.

---

# 3. Project Structure

```text
RDS_TEAM_6/
│
├── README.md
├── MODULE_06_GUI.md
│
├── database/
│   ├── 06_courses.sql
│   └── 06_courses_data.sql
│
└── RDS_TEAM_6/
    │
    ├── pom.xml
    │
    └── src/
        └── main/
            ├── java/
            │   └── com/nsu/rds/
            │       ├── controller/
            │       ├── dao/
            │       ├── model/
            │       ├── service/
            │       ├── view/
            │       └── rds_team_6/
            │
            └── resources/
                ├── nsu-logo.png
                └── styles.css
```

**Important:** All Maven commands must be executed from the inner `RDS_TEAM_6` directory containing `pom.xml`.

---

# 4. Database Configuration

The application uses PostgreSQL.

Default database connection settings:

| Setting  | Value              |
| -------- | ------------------ |
| Host     | localhost          |
| Port     | 5432               |
| Database | rds_team_6         |
| Username | postgres           |
| Password | Configured locally |

These settings are defined in `DatabaseConnection.java`.

If your local PostgreSQL configuration differs, update the connection settings accordingly.

## Database Initialization

If the database schema has not already been created, create a database named:

```text
rds_team_6
```

Execute the supplied SQL files in this order:

1. `06_courses.sql`
2. `06_courses_data.sql`

The schema also requires the shared `departments` table. In the integrated project, this should be provided by the relevant shared module.

The demonstration dataset contains:

- 23 courses.
- 22 ACTIVE courses.
- 1 INACTIVE course.
- 14 prerequisite/corequisite relationships.

To verify the course records:

```sql
SELECT * FROM courses ORDER BY course_code;
```

To count courses:

```sql
SELECT COUNT(*) FROM courses;
```

To count requisite relationships:

```sql
SELECT COUNT(*) FROM course_requisites;
```

If the database is already initialized, do not execute the SQL scripts again unnecessarily.

---

# 5. Database Password Configuration

The application reads the PostgreSQL password through an environment variable:

```text
RDS_DB_PASSWORD
```

The password is not hardcoded into the application.

Set this variable using the terminal before launching the application.

### Windows PowerShell

```powershell
$env:RDS_DB_PASSWORD = "YOUR_POSTGRES_PASSWORD"
```

### Windows Git Bash

```bash
export RDS_DB_PASSWORD='YOUR_POSTGRES_PASSWORD'
```

### NetBeans Terminal

```powershell
$env:RDS_DB_PASSWORD = "YOUR_POSTGRES_PASSWORD"
```

### macOS Terminal

```bash
export RDS_DB_PASSWORD='YOUR_POSTGRES_PASSWORD'
```

Replace `YOUR_POSTGRES_PASSWORD` with the password for the PostgreSQL user configured in `DatabaseConnection.java`.

These commands configure the variable for the current terminal session.

---

# 6. Running the Application

Navigate to the inner Maven project directory:

```text
RDS_TEAM_6/RDS_TEAM_6
```

This is the directory containing `pom.xml`.

The configured JavaFX application entry point is:

```text
com.nsu.rds.view.CourseCatalogApp
```

## Windows PowerShell

Set the database password:

```powershell
$env:RDS_DB_PASSWORD = "YOUR_POSTGRES_PASSWORD"
```

Run:

```powershell
mvn clean compile javafx:run
```

If Maven is available only through NetBeans, use its bundled Maven executable:

```powershell
& "C:\Netbeans\netbeans-32-bin\netbeans\java\maven\bin\mvn.cmd" clean compile javafx:run
```

## Windows Git Bash

Set the database password:

```bash
export RDS_DB_PASSWORD='YOUR_POSTGRES_PASSWORD'
```

Run:

```bash
mvn clean compile javafx:run
```

## NetBeans Terminal

Set the database password:

```powershell
$env:RDS_DB_PASSWORD = "YOUR_POSTGRES_PASSWORD"
```

Run:

```bash
mvn clean compile javafx:run
```

## macOS Terminal

Set the database password:

```bash
export RDS_DB_PASSWORD='YOUR_POSTGRES_PASSWORD'
```

Run:

```bash
mvn clean compile javafx:run
```

If necessary, select Java 21 for the current terminal session:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

---

# 7. Application Features

## Course Catalog

- Display courses in a table.
- Search courses by course code.
- Add courses.
- Edit courses.
- Delete courses.
- View course credits, departments, and status.

## Requisite Management

- View course prerequisites and corequisites.
- Add requisite relationships.
- Edit minimum required grades.
- Remove requisite relationships.
- Validate requisite relationships.
- Prevent duplicate relationships.
- Prevent self-referencing relationships.
- Detect circular prerequisite relationships.

## Graphical Interface

- NSU-branded application header.
- JavaFX desktop interface.
- Course catalog table.
- Course management forms.
- Requisite management panel.
- Confirmation dialogs.
- CSS styling.

---

# 8. Testing

The project contains the following standalone test classes:

```text
DatabaseTest.java
CourseDAOTest.java
CourseRequisiteDAOTest.java
CourseServiceTest.java
CourseSearchTest.java
```

Previously verified backend functionality includes:

- Database connectivity.
- Course creation, retrieval, updating, and deletion.
- Keyword and title searches.
- Department filtering.
- Status filtering.
- Credit filtering.
- Combined search filters.
- Requisite management.
- Duplicate requisite validation.
- Circular prerequisite validation.

The JavaFX application has also been successfully launched and connected to the demonstration PostgreSQL database.

The standalone test classes are not a formal JUnit 5 test suite.

---

# 9. Troubleshooting

### Maven is not recognized

Run Maven through the Maven installation bundled with NetBeans, or use the configured Maven executable available on your system.

### Release version 21 not supported

Ensure Maven is using JDK 21.

Check:

```bash
java -version
```

```bash
mvn -version
```

### Database password not configured

Set the `RDS_DB_PASSWORD` environment variable before running the application.

### Database connection refused

Check that PostgreSQL is running and that the connection settings in `DatabaseConnection.java` are correct.

### Courses table does not exist

Ensure the database schema SQL files have been executed successfully.

### JavaFX dependencies cannot be downloaded

Check the internet connection and run:

```bash
mvn -U clean compile javafx:run
```

---

# 10. Project Scope

This module focuses on administrative course catalog and prerequisite/corequisite management.

Student registration, enrollment management, and student academic records are outside the scope of this module.

The supplied course records are demonstration data.

---

**NSU RDS — Team 06**  
**Course Catalog & Prerequisite Management System**
