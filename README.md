# College Portal API — Landmine Soft LMS

A complete college management REST API backend built with Spring Boot.

Assignment: **LMS/S1/001** | Team: **Landmine Soft**

---

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 + Spring Boot 3.3.4 | Backend framework |
| MySQL | Database |
| Spring Security + JWT | Authentication & authorization |
| Spring Data JPA + Hibernate | ORM / database access |
| Swagger / OpenAPI | API documentation |
| JavaMailSender + Gmail SMTP | Password reset emails |
| Maven | Build tool |

---

## Project Structure

```
src/
├── main/java/com/portal/college_portal/
│   ├── config/          → SecurityConfig, OpenAPI/Swagger config
│   ├── controller/      → REST API endpoints (8 controllers)
│   ├── dto/             → Request/response data objects
│   ├── entity/          → Database table models (11 entities)
│   ├── exception/       → Custom error classes + global handler
│   ├── filter/          → JWT request filter
│   ├── repository/      → Database query interfaces
│   ├── service/         → Business logic
│   └── util/            → JWT utility
└── test/java/com/portal/college_portal/
    ├── AuthServiceTest.java       → 8 tests for auth logic
    ├── JwtUtilTest.java           → 12 tests for JWT token
    └── StudentProfileTest.java    → 10 tests for student profile
```

---

## API Modules

| Module | Base URL | Who can access |
|---|---|---|
| Authentication | `/api/auth` | Public (no token needed) |
| Student Profile | `/api/student` | STUDENT role |
| Subjects | `/api/subjects` | All authenticated users |
| Enrollment | `/api/enrollments` | STUDENT role |
| Attendance | `/api/attendance` | FACULTY / STUDENT |
| Marks | `/api/marks` | FACULTY / STUDENT |
| Fees | `/api/fees` | ADMIN / STUDENT |
| Announcements | `/api/announcements` | ADMIN / All |

---

## Live URLs

| Resource | URL |
|---|---|
| API Base | https://college-portal-3-63yz.onrender.com |
| Swagger UI | https://college-portal-3-63yz.onrender.com/swagger-ui.html |
| GitHub Repo | https://github.com/aishap21/college-portal |

---

## How to Run Locally

### Step 1 — Prerequisites

- Java 21 installed
- MySQL running on port 3306
- Maven installed

### Step 2 — Create the database

Open MySQL and run:
```sql
CREATE DATABASE College_Portal;
```

### Step 3 — Configure application.properties

Open `src/main/resources/application.properties` and update:

```properties
spring.datasource.username=root
spring.datasource.password=root
spring.mail.username=aishwaryapatil0021@gmail.com
spring.mail.password=bnevkiiksjvsbagi
```

> For Gmail App Password: go to myaccount.google.com → Security → 2-Step Verification → App Passwords → Generate

### Step 4 — Run the project

```bash
mvn spring-boot:run
```

Application starts on: `http://localhost:8989`

### Step 5 — Open Swagger UI

```
http://localhost:8989/swagger-ui.html
```

Click the **Authorize** button → paste your JWT token → test all APIs directly in the browser.

---

## How to Run Tests

```bash
mvn test
```

Expected output:
```
Tests run: 30, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## Environment Variables (for cloud deployment)

| Variable | Description | Example |
|---|---|---|
| `SPRING_DATASOURCE_URL` | Full JDBC MySQL URL | `jdbc:mysql://host:port/College-portal` |
| `SPRING_DATASOURCE_USERNAME` | DB username | `root` |
| `SPRING_DATASOURCE_PASSWORD` | DB password | `root` |
| `JWT_SECRET` | Secret key for signing tokens | `CollegePortal...` |
| `SPRING_MAIL_USERNAME` | Gmail address | `aishwaryapatil0021@gmail.com` |
| `SPRING_MAIL_PASSWORD` | Gmail App Password | `bnevkiiksjvsbagi` |

---

## Deployment

- **Database**: [Railway](https://railway.app) — free cloud MySQL
- **Server**: [Render](https://render.com) — free cloud hosting

### Build command (Render)
```bash
mvn clean package -DskipTests
```

### Start command (Render)
```bash
java -jar target/college-portal-0.0.1-SNAPSHOT.jar
```

---

## Key API Examples

### Register a student
```
POST /api/auth/student/register
{
  "name": "Rahul Kumar",
  "email": "rahul@college.edu",
  "phone": "9876543210",
  "password": "SecurePass@123",
  "branch": "CSE",
  "enrollmentYear": 2024
}
```

### Login and get JWT token
```
POST /api/auth/student/login
{
  "email": "rahul@college.edu",
  "password": "SecurePass@123"
}
```

### Mark attendance (Faculty)
```
POST /api/attendance/mark
Authorization: Bearer <faculty_token>
{
  "studentId": 1,
  "courseId": 1,
  "classDate": "2025-01-15",
  "status": "PRESENT"
}
```

### Pay fee (Student)
```
POST /api/fees/pay
Authorization: Bearer <student_token>
{
  "feeStructureId": 1,
  "amountPaid": 76000,
  "transactionId": "TXN123456"
}
```

---

## Test Results

| Test Class | Tests | Result |
|---|---|---|
| AuthServiceTest | 8 | PASSED |
| JwtUtilTest | 12 | PASSED |
| StudentProfileTest | 10 | PASSED |
| **Total** | **30** | **ALL PASSED** |

---

Built for Landmine Soft College — Assignment LMS/S1/001
