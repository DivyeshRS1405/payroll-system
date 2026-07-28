# Payroll Management System

A Payroll Management System developed using Spring Boot and PostgreSQL to automate employee payroll operations. This project includes employee management, department management, attendance tracking, leave management, payroll generation, and JWT-based authentication.

The main objective of this project was to understand how a real backend application is developed using Spring Boot by following a layered architecture and REST API design.

---

## Features

- User Registration and Login using JWT Authentication
- Role Based Authorization (Admin & Employee)
- Employee Management (CRUD)
- Department Management (CRUD)
- Attendance Management
- Leave Request and Approval System
- Payroll Generation
- Payslip Generation
- Dashboard with Employee Statistics
- Swagger API Documentation

---

## Technologies Used

- Java 21
- Spring Boot
- Spring Security
- JWT Authentication
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven
- Lombok
- Swagger OpenAPI
- HTML
- CSS
- JavaScript

---

## Project Structure

```
src
 ├── controller
 ├── service
 ├── repository
 ├── entity
 ├── dto
 ├── security
 ├── exception
 ├── config
 └── resources
```

The project follows a layered architecture where each layer has its own responsibility.

---

## Database

Database Used

PostgreSQL

Database Name

```
payroll_db
```

---

## How to Run

Clone the repository

```
git clone https://github.com/DivyeshRS1405/payroll-system.git
```

Open the project in Eclipse or IntelliJ.

Create PostgreSQL database

```
CREATE DATABASE payroll_db;
```

Update your database username and password inside

```
src/main/resources/application.properties
```

Run

```
PayrollSystemApplication.java
```

Application will start on

```
http://localhost:8080
```

---

## API Documentation

Swagger UI

```
http://localhost:8080/swagger-ui.html
```

---

## Modules

### Authentication

- Register User
- Login User
- JWT Token Generation

### Employee

- Add Employee
- Update Employee
- Delete Employee
- View Employee

### Department

- Add Department
- Update Department
- Delete Department

### Attendance

- Mark Attendance
- View Attendance History

### Leave

- Apply Leave
- Approve Leave
- Reject Leave

### Payroll

- Generate Payroll
- View Payslip

---

## Payroll Calculation

The payroll is generated based on employee attendance.

Calculation Logic

```
Per Day Salary = Monthly Salary / Total Days

Deduction = Per Day Salary × Absent Days

Net Salary = Monthly Salary - Deduction + Allowances
```

---

## Future Improvements

- Export Payslip as PDF
- Email Notification
- Employee Profile Management
- Docker Support
- Cloud Deployment
- Monthly Reports
- Pagination
- Search & Filter

---

## Author

Divyesh Sonawane

GitHub

https://github.com/DivyeshRS1405
