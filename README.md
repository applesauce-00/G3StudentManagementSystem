# AcadTrack

AcadTrack is a Java Swing desktop application backed by MySQL/MariaDB for managing student records, subject grades, and weekly attendance through dedicated **Student** and **Faculty** portals.

## Features

### Student Portal
- **Authentication**: Students sign in using their Student ID and password (`students` table). Inactive accounts (`is_active = 0`) are blocked from logging in.
- **Profile**: Displays the student's formatted name, Student ID, and section/year level.
- **Grades**: Shows final grades and status (`PENDING`, `PASSED`, or `FAILED`) for **English**, **Math**, and **Science**.
- **Subjects**: Lists enrolled subjects alongside assigned instructors from the `faculty` table and class schedules.
- **Report Card**: Computes the overall average across Math, Science, and English, overall pass/fail/pending status, and academic honors (`President's List` for `1.00–1.45`, `Dean's List` for `> 1.45–1.75`, otherwise `None`).
- **Attendance**: Displays 10-week attendance status (`week_1` to `week_10`) per subject.

### Faculty Portal
- **Subject-Scoped Authentication**: Faculty members sign in with their Faculty ID and password; `SessionManager` tracks their assigned subject (`Math`, `Science`, or `English`).
- **Student Manager**:
  - View and search active students by last name.
  - Add new students with auto-generated Student IDs, personal details, birth date picker (`BirthDatePanel`), and active status.
  - Edit existing student records and toggle active/inactive status.
  - Manage **Inactive Students** (`InactiveStudentsPage`) and reactivate accounts.
- **Grades Manager & Editor**:
  - View active students' Math, Science, English grades, GWA, and grade status (`PENDING`, `PASSED`, `FAILED`).
  - Edit only the grade column matching the logged-in faculty member's assigned subject.
- **Attendance Tracker**:
  - View and update 10-week attendance (`Absent`, `Present`, `Excused`) for active students in the faculty member's subject.

## Tech Stack

- **Language**: Java (Maven `maven.compiler.release` `25`)
- **UI**: Java Swing (`javax.swing`, `java.awt`)
- **Database**: MySQL / MariaDB (`mysql-connector-java` `8.0.33`)
- **Build Tool**: Apache Maven

## Project Structure

```text
├── pom.xml
└── src/
    └── main/
        └── java/
            ├── com/mycompany/acadtrack/
            │   ├── AcadTrack.java                  # Application entry point
            │   ├── LandingPageGUI.java             # Role selection screen
            │   ├── FacultyLogInPage.java           # Faculty login
            │   ├── StudentLogInPage.java           # Student login
            │   ├── StudentLandingPage.java         # Student dashboard
            │   ├── StudentManagerPage.java         # Active student roster management
            │   ├── AddStudentPage.java             # Add student form
            │   ├── EditStudentPage.java            # Edit student form
            │   ├── InactiveStudentsPage.java       # Inactive student reactivation
            │   ├── GradesManagerPage.java          # Grades overview table
            │   ├── GradesEditorPage.java           # Subject-restricted grade editor
            │   ├── BaseAttendancePage.java         # Shared attendance portal base frame
            │   ├── AttendanceMathPage.java         # Math attendance view
            │   ├── AttendanceSciencePage.java      # Science attendance view
            │   ├── AttendanceEnglishPage.java      # English attendance view
            │   ├── BirthDatePanel.java             # Date selector component
            │   ├── FrameSizeNavigation.java        # Window navigation helper
            │   ├── SessionManager.java             # Active faculty session state
            │   ├── Student.java                    # Student model
            │   ├── Faculty.java                    # Faculty model
            │   ├── StudentDataManager.java         # Student queries and auth
            │   ├── FacultyDataManager.java         # Faculty queries and auth
            │   ├── GradesDataManager.java          # Grade persistence logic
            │   ├── ui/
            │   │   └── UITheme.java                # Shared modern theme & Swing components
            │   ├── attendancedatamanager/
            │   │   ├── AttendanceDataManager.java  # Attendance DB queries
            │   │   └── TableandDataLogic.java      # Attendance table setup/save logic
            │   └── databaseconnection/
            │       └── ConnectionString.java       # JDBC connection configuration
            └── database/
                └── g3studentmanagementsystem.sql     # Database schema, trigger, and seed data
```

## Prerequisites

- **JDK 25** (or compatible with `pom.xml`)
- **Apache Maven**
- **MySQL** or **MariaDB** server running on `localhost:3306`

## Database Setup

1. Start your MySQL/MariaDB server (for example via XAMPP, WAMP, or a standalone MySQL service).
2. Import the schema script [`src/main/java/database/g3studentmanagementsystem.sql`](src/main/java/database/g3studentmanagementsystem.sql) using phpMyAdmin or the MySQL CLI:

   ```bash
   mysql -u root -p < src/main/java/database/g3studentmanagementsystem.sql
   ```

   This creates the `g3studentmanagementsystem` database with four tables (`faculty`, `students`, `student_attendance`, `student_grades`), an `after_student_insert` trigger that initializes attendance and grade rows for newly added students, and default faculty accounts.

3. Check [`ConnectionString.java`](src/main/java/com/mycompany/acadtrack/databaseconnection/ConnectionString.java) and update the JDBC credentials if your MySQL setup differs from the defaults:

   ```java
   public static final String URL = "jdbc:mysql://localhost:3306/g3studentmanagementsystem";
   public static final String USER = "root";
   public static final String PASSWORD = "";
   ```

### Default Faculty Accounts

| Faculty ID | Name | Password | Subject |
| --- | --- | --- | --- |
| `eng` | Mr. Santos | `eng` | English |
| `math` | Ms. Olviga | `math` | Math |
| `sci` | Mr. Nasem | `sci` | Science |

## Building and Running

Compile the project with Maven:

```bash
mvn clean compile
```

Run the application:

```bash
mvn exec:java
```

Or run `com.mycompany.acadtrack.AcadTrack` directly from your IDE (such as Apache NetBeans or IntelliJ IDEA).
