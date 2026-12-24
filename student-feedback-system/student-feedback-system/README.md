# Student Feedback Analysis System

A full-stack Spring Boot 3 + Thymeleaf + MySQL 8 web application for managing and analyzing student course feedback across academic departments.

## 1. Architecture & Entity-Relationship Overview

```
+---------------+       1:N       +-------------------+
|  departments  |---------------->|       users       | (PRINCIPAL / HOD / STUDENT)
+---------------+                 +-------------------+
        |                                   | 1:1 (for STUDENT)
        | 1:N                               v
        +----> teachers           +-------------------+
        |         | 1:N           |     students      |
        |         v               +-------------------+
        +----> subjects                     |
                  | 1:N                     |
                  v                         |
        +---------------------+             |
        | subject_allocations |             |
        +---------------------+             |
                  | 1:N                     |
                  v                         |
        +---------------------+   1:N       v         1:N
        |   feedback_forms    |------> feedback_responses -------> feedback_answers
        +---------------------+       (UNIQUE form+student)               ^
                                                                          | 1:N
                                                                  feedback_questions
```

## 2. Prerequisites
- **Java 17+**
- **Maven 3.8+**
- **MySQL 8.0+**

## 3. Setup & Run Instructions
1. Start your MySQL 8 server.
2. Open `src/main/resources/application.properties` and update `spring.datasource.username` and `spring.datasource.password` to match your MySQL credentials (database `student_feedback_db` is auto-created via `createDatabaseIfNotExist=true`).
3. Run the application from the project root:
   ```bash
   mvn spring-boot:run
   ```
4. Open `http://localhost:8080` in your browser.

## 4. Default Seeded Login Credentials
On first startup, `DataInitializer` seeds 1 Principal, 3 Departments, 3 HODs, 15 Teachers, 15 Subjects, 30 Students, and 10 Feedback Questions:

| Role | Portal URL | Username | Password | Scope |
| :--- | :--- | :--- | :--- | :--- |
| **Principal** | `/principal/login` | `principal` | `principal123` | All Departments (Read-Only) |
| **HOD (CSE)** | `/hod/login` | `hod_cse` | `hod123` | Computer Science & Engineering |
| **HOD (ENTC)** | `/hod/login` | `hod_entc` | `hod123` | Electronics & Telecommunication |
| **HOD (MECH)** | `/hod/login` | `hod_mech` | `hod123` | Mechanical Engineering |
| **Student (CSE Sem 3)** | `/student/login` | `stu_cse1` .. `stu_cse5` | `student123` | CSE Sem 3 Sec A (`stu_cse4` & `stu_cse5` have pending forms) |
| **Student (CSE Sem 5)** | `/student/login` | `stu_cse6` .. `stu_cse10` | `student123` | CSE Sem 5 Sec A (`stu_cse9` & `stu_cse10` have pending forms) |
| **Student (ENTC)** | `/student/login` | `stu_entc1` .. `stu_entc10` | `student123` | ENTC Dept |
| **Student (MECH)** | `/student/login` | `stu_mech1` .. `stu_mech10` | `student123` | MECH Dept |

## 5. Verification & Test Checklist
1. **3 Separate Login Portals**: Verify `/principal/login`, `/hod/login`, and `/student/login` each display their distinct title and branding.
2. **Wrong-Role Rejection**: Attempt logging in with `hod_cse` / `hod123` on `/student/login` or `principal` / `principal123` on `/hod/login`. Confirm rejection with `"Invalid credentials for this login portal"`.
3. **Cross-Role 403 Protection**: While logged in as `stu_cse4`, navigate to `/hod/dashboard` or `/principal/dashboard` and verify the custom 403 Access Denied page renders.
4. **HOD Subject Allocation & Form Publishing**: Log in as `hod_cse` -> go to **Allot Subjects** -> allocate a subject to a teacher -> go to **Feedback Forms** -> create & publish a form for that allocation.
5. **Student Single-Submission Enforcement**: Log in as `stu_cse4` -> open **Pending Feedback** -> submit ratings (1-5) + comment -> verify the form moves to **Submitted Feedback** and cannot be submitted a second time.
6. **Analytics Updates**: Check **Dashboard & Analytics** as `hod_cse` and **Institute Overview -> Drill Down** as `principal` to verify updated bar charts and average ratings.
