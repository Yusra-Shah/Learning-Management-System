# Learning Management System (LMS)

A Java Swing desktop application for managing courses, assignments, and student enrollments, connected to a MySQL database. Built as a semester 2 database systems project at Sukkur IBA University.

## Team

| Name | Module | Contribution |
|------|--------|-------------|
| Yusra | Student Module + Database | Student dashboard, enrollment, assignment submission, SQL schema design, DB connectivity |
| Mushahid | Teacher Module | Teacher dashboard, course management, assignment upload/management |

## Features

**Student**
- Register and log in as a student
- Search for available courses and send enrollment requests
- View enrolled courses and their teacher
- Download and submit assignments
- Track assignment submission status

**Teacher**
- Register and log in as a teacher
- Create and delete courses
- Upload assignments with title, deadline, and file
- View student submissions per assignment

**Shared**
- Role-based login (Teacher / Student)
- Account creation with email, username, and password
- MySQL-backed persistent data storage

## Screenshots

| Screen | Description |
|--------|-------------|
| Login Portal | Username/password login with role detection |
| Create Account | Register as Teacher or Student |
| Teacher Dashboard | Access course creation and management |
| Create Course | Add a new course |
| View Courses | See, open, or delete your courses |
| Upload Assignment | Add assignment with title, deadline, and file |
| Database Assignments | View and manage assignments per course |
| Student Dashboard | Search courses and view enrollments |
| Search Courses | Find and enroll in available courses |
| View Enrolled Courses | See enrolled courses with teacher info |
| Assignment Submission | Download and submit assignments |

## Database Schema

Database name: `project`

| Table | Description |
|-------|-------------|
| `users` | Stores all users (students and teachers) with role flag |
| `course` | Courses created by teachers |
| `student_course` | Many-to-many: students enrolled in courses |
| `enrollment_requests` | Pending/approved/rejected enrollment requests |
| `uploadedassignments` | Assignments uploaded by teachers |
| `studentsubmissions` | Files submitted by students |

## Tech Stack

| | |
|-|-|
| Language | Java (JDK 8+) |
| GUI | Java Swing |
| Database | MySQL 8.x |
| Connector | MySQL Connector/J (`com.mysql.cj.jdbc.Driver`) |
| Build | Single-file compile, no build tool |

## Setup and Run

**Prerequisites**
- Java JDK 8 or higher
- MySQL 8.x server running locally
- MySQL Connector/J JAR ([download here](https://dev.mysql.com/downloads/connector/j/))

**1. Set up the database**
```sql
CREATE DATABASE project;
USE project;
SOURCE projectDatabase.sql;
```

**2. Configure credentials**

Open `project.java` and update the `Connectivity` class:
```java
private static final String URL = "jdbc:mysql://localhost:3306/project";
private static final String USER = "your_mysql_username";
private static final String PASSWORD = "your_mysql_password";
```

**3. Compile**
```bash
javac -cp .;mysql-connector-j-x.x.x.jar project.java
```

**4. Run**
```bash
java -cp .;mysql-connector-j-x.x.x.jar project
```

On Linux/macOS, replace `;` with `:` in the classpath.

## Project Structure

```
LMS/
├── project.java          # All application code (single file)
├── projectDatabase.sql   # MySQL schema and seed data
└── README.md
```

## Screenshots

**Login Portal**
![Login Portal](1.png)

**Create Account**
![Create Account](2.png)

**Teacher Dashboard**
![Teacher Dashboard](3.png)

**Create Course**
![Create Course](4.png)

**View Courses**
![View Courses](5.png)

**Upload Assignment**
![Upload Assignment](6.png)

**Upload Assignment - File Picker**
![File Picker](7.png)

**Database Assignments**
![Database Assignments](8.png)

**Student Dashboard**
![Student Dashboard](9.png)

**Search Courses**
![Search Courses](10.png)

**View Enrolled Courses**
![View Enrolled Courses](11.png)

**Assignment Submission**
![Assignment Submission](12.png)

## Known Limitations

- Passwords are stored in plain text (no hashing)
- Single-file architecture, best suited for academic/demo use
- UI is functional but minimal (first GUI project, previously CLI-only)
- No input validation on some fields

## Learning Outcomes

This was our first step from a CLI-based project to a GUI desktop application with a live database backend. Key things we learned:

- Java Swing layout managers and event handling
- JDBC database connectivity with prepared statements
- MySQL schema design with foreign keys and constraints
- Storing and retrieving binary file data (LONGBLOB) in MySQL
- Role-based access control at the application layer

## License

Academic project, Sukkur IBA University, Semester 2.
