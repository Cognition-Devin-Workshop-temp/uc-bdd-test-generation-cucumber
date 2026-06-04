# Bug Logging System

A web-based bug logging and tracking system built with **Spring Boot**, **Thymeleaf**, and **Spring Security**. Includes a comprehensive **Selenium Java** test suite covering the complete bug lifecycle.

## Features

- **User Authentication**: Login/logout with Spring Security
- **Bug Lifecycle Management**: Full status workflow
  - New → Assigned → In Progress → Fixed → Verified → Closed
  - Bugs can be Reopened at any stage and re-closed
- **Bug Operations**: Create, view, assign, resolve, and delete bugs
- **Priority Levels**: Low, Medium, High, Critical
- **In-Memory Database**: H2 database (no external setup required)
- **Pre-seeded Users**: Admin, Tester, and Developer accounts

## Tech Stack

- **Backend**: Spring Boot 3.2.5, Spring Security, Spring Data JPA
- **Frontend**: Thymeleaf templates with inline CSS
- **Database**: H2 (in-memory)
- **Testing**: Selenium WebDriver 4.18.1, JUnit 5, WebDriverManager
- **Build**: Maven

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.6+
- Chrome browser (for Selenium tests)

### Run the Application
```bash
mvn spring-boot:run
```
The app will start at **http://localhost:8080**

### Default Credentials

| Username  | Password   | Role      |
|-----------|------------|-----------|
| admin     | admin123   | ADMIN     |
| tester    | tester123  | TESTER    |
| developer | dev123     | DEVELOPER |

### Run Selenium Tests
```bash
mvn test
```

The test suite covers the complete flow:
1. Login page validation
2. Invalid login attempt
3. Successful login
4. Create a new bug
5. View bug details
6. Assign bug to developer
7. Transition to In Progress
8. Resolve bug (mark as Fixed)
9. Verify bug
10. Close bug
11. Reopen bug
12. Close reopened bug
13. Logout
14. Access denied after logout

## Project Structure
```
src/
├── main/
│   ├── java/com/bugtracker/
│   │   ├── BugLoggingApplication.java
│   │   ├── config/
│   │   │   ├── SecurityConfig.java
│   │   │   └── DataInitializer.java
│   │   ├── model/
│   │   │   ├── Bug.java
│   │   │   ├── BugStatus.java
│   │   │   ├── BugPriority.java
│   │   │   └── User.java
│   │   ├── repository/
│   │   │   ├── BugRepository.java
│   │   │   └── UserRepository.java
│   │   ├── service/
│   │   │   ├── BugService.java
│   │   │   └── CustomUserDetailsService.java
│   │   └── controller/
│   │       ├── AuthController.java
│   │       └── BugController.java
│   └── resources/
│       ├── application.properties
│       └── templates/
│           ├── login.html
│           ├── bug-list.html
│           ├── bug-form.html
│           └── bug-detail.html
└── test/
    └── java/com/bugtracker/selenium/
        └── BugLifecycleTest.java
```
