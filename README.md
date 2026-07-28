# Payroll Management System

A backend-driven Payroll Management System built with Spring Boot, Spring Security (JWT), Spring Data JPA and PostgreSQL. A lightweight HTML/CSS/JS frontend is included so the whole thing runs as one deployable app.

Built as a learning / portfolio project — layered architecture, clean code, and standard Spring Boot conventions.

---

## Tech Stack

- Java 21
- Spring Boot 3.3
- Spring Data JPA / Hibernate
- PostgreSQL
- Spring Security + JWT (jjwt)
- Maven
- Lombok
- Bean Validation (Jakarta Validation)
- Swagger / OpenAPI (springdoc)
- Plain HTML, CSS, vanilla JavaScript (frontend)
- JUnit 5 + Mockito (tests)

---

## Project Structure

```
src/main/java/com/payroll/payrollsystem/
├── controller/    REST API endpoints
├── service/       Business logic
├── repository/    Spring Data JPA interfaces
├── entity/        JPA entities (DB tables)
├── dto/           Request/response objects
├── exception/     Custom exceptions + global handler
├── config/        Swagger config
└── security/      JWT filter, security config, user details service

src/main/resources/
├── application.properties
└── static/        Frontend (HTML/CSS/JS)
    ├── index.html      Login page
    ├── register.html   Registration page
    ├── css/style.css
    ├── js/api.js       Fetch wrapper + auth helpers
    ├── js/layout.js    Sidebar/topbar builder
    └── pages/          Dashboard, Employees, Departments, Attendance, Leaves, Payroll
```

---

## Modules Implemented

| Module | Description |
|---|---|
| Authentication | Register/login with JWT, roles: `ADMIN`, `EMPLOYEE` |
| Employee Management | CRUD for employee records |
| Department Management | CRUD for departments (admin only) |
| Attendance | Mark daily attendance (Present/Absent/Half Day), view history |
| Leave Management | Apply for leave, admin approve/reject |
| Payroll Calculation | Auto-calculates salary from attendance (deducts per absent day) |
| Payslip Generation | View a generated payroll record as a payslip, printable |
| Admin Dashboard | Summary stats: employee count, pending leaves, today's attendance, monthly payroll total |
| Reports | Monthly payroll report across all employees |

---

## How Payroll Is Calculated

For a given employee + month:

1. Get total days in that month (e.g. 31 for January).
2. Per-day salary = `baseSalary / totalDaysInMonth`.
3. Deductions = `perDaySalary * numberOfAbsentDays`.
4. Net Salary = `baseSalary - deductions + allowances`.

This is intentionally simple (fresher-level, not a full statutory payroll engine with PF/tax/etc.) but demonstrates the core logic clearly, and it's covered by unit tests in `PayrollServiceTest`.

---

## Setup Instructions

### 1. Prerequisites
- JDK 21
- Maven (or use your IDE's bundled Maven)
- PostgreSQL running locally

### 2. Create the database
```sql
CREATE DATABASE payroll_db;
```

### 3. Configure `application.properties`
Located at `src/main/resources/application.properties`. Update the username/password:
```properties
spring.datasource.username=postgres
spring.datasource.password=yourpassword
```

### 4. Run the app

**From Eclipse:**
1. `File → Import → Maven → Existing Maven Projects` → select the extracted `payroll-system` folder.
2. Wait for Maven to download dependencies.
3. Right-click `PayrollSystemApplication.java` → `Run As → Java Application`.

**From terminal:**
```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080`.

### 5. Open the app
- Frontend: `http://localhost:8080/index.html`
- Swagger API docs: `http://localhost:8080/swagger-ui.html`

---

## Using the App

1. Go to `/register.html`, create an **ADMIN** account.
2. Log in — you'll land on the Admin Dashboard.
3. Create a Department first (Employees need a department).
4. Add Employees.
5. Mark Attendance for employees across a few days.
6. Generate Payroll for an employee for a given month — it will calculate based on their attendance.
7. Click "View Payslip" to see the generated payslip.
8. Try applying for leave and approving/rejecting it.

---

## API Overview

All endpoints are prefixed with `/api`. JWT token must be sent as `Authorization: Bearer <token>` for protected routes (everything except `/api/auth/**`).

| Method | Endpoint | Role |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET/POST/PUT/DELETE | `/api/departments` | ADMIN |
| GET/POST/PUT/DELETE | `/api/employees` | Authenticated |
| POST/GET/PUT | `/api/attendance` | Authenticated |
| POST/GET | `/api/leaves` | Authenticated |
| PUT | `/api/leaves/{id}/approve`, `/reject` | ADMIN |
| POST | `/api/payroll/generate` | ADMIN |
| GET | `/api/payroll/employee/{id}`, `/api/payroll/{id}/payslip` | Authenticated |
| GET | `/api/admin/dashboard` | Authenticated |

Full interactive docs available at `/swagger-ui.html` once the app is running.

---

## Known Simplifications (good talking points for interviews)

- `ddl-auto=update` is used for convenience in dev — a real production system would use Flyway/Liquibase migrations instead.
- The JWT secret is in `application.properties` for simplicity — in production this should come from an environment variable or a secrets manager.
- There's no direct link between a logged-in `EMPLOYEE` user account and their `Employee` record yet (the `Employee.user` field exists for this, but the register flow doesn't auto-link them). A natural next step: when an employee registers, either auto-create their `Employee` row or let an admin link an existing employee to a login.
- Payroll calculation is simplified (no tax slabs, PF, HRA breakdown) — kept intentionally basic to focus on the core CRUD + calculation flow.
- No pagination on list endpoints yet — fine for small datasets, but a real system would paginate `/api/employees`, `/api/attendance`, etc.

---

## Running Tests

```bash
mvn test
```

`PayrollServiceTest` covers the salary calculation logic (deduction for absences, allowances added correctly) using Mockito to mock the repository layer.

---

## Suggested Git Commit History

If you want your commit history to look incremental (recommended for a portfolio repo):

```
chore: initial project setup with layered architecture and DB config
feat: implement JWT authentication with register/login and role-based security
feat: add department management CRUD
feat: add employee management CRUD
feat: add attendance marking and history
feat: add leave application and approval workflow
feat: add payroll calculation engine based on attendance
feat: add payslip retrieval endpoint
feat: add admin dashboard summary endpoint
feat: add frontend pages for all modules
test: add unit tests for payroll calculation
docs: add README with setup instructions
```

---

## Roadmap / Ideas to Extend This Further

- Link login accounts to employee records (true employee self-service)
- Add pagination + filtering on list endpoints
- Export payslip as PDF
- Add monthly/yearly reports with charts
- Dockerize (Dockerfile + docker-compose with Postgres)
- Deploy backend to Render/Railway and package frontend separately (or as a WebView) if wrapping for mobile via Play Store
