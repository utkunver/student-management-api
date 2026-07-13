# Student Management API

Student Management API is a backend application built with Spring Boot.

It provides student and department management features using PostgreSQL, Hibernate/JPA, validation, global exception handling, pagination, sorting, soft delete, and Swagger/OpenAPI documentation.

## Tech Stack

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven
- Lombok
- Bean Validation
- Swagger / OpenAPI

## Features

### Student Management

- Create student
- Get student by id
- List students with pagination and sorting
- Update student
- Soft delete student
- Assign student to department
- Email uniqueness validation
- Active/inactive student filtering

### Department Management

- Create department
- Get department by id
- List active departments
- Update department
- Soft delete department
- Prevent department deletion if it has active students
- Department code uniqueness validation

### API Features

- DTO based request/response model
- Global exception handling
- Field-level validation errors
- Standard error response format
- Swagger UI documentation
- PostgreSQL persistence
- Hibernate dirty checking
- Lazy loading optimization with EntityGraph

## Project Structure

```text
src/main/java/com/utku/studentmanagementapi
├── config
├── controller
├── dto
│   ├── request
│   └── response
├── entity
├── exception
├── mapper
├── repository
├── service
└── StudentManagementApiApplication.java
```

## Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE student_management_db;
```

Example database configuration:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/student_management_db
    username: postgres
    password: postgres

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true
```

> Note: `ddl-auto: update` is used for development. In production-like environments, database migration tools such as Flyway or Liquibase should be used.

## Swagger UI

After running the application, Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI docs:

```text
http://localhost:8080/v3/api-docs
```

## Student Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/students` | Create a new student |
| GET | `/api/students` | Get paginated students |
| GET | `/api/students/{id}` | Get student by id |
| PUT | `/api/students/{id}` | Update student |
| DELETE | `/api/students/{id}` | Soft delete student |

### List Students Query Parameters

| Parameter | Default | Description |
|---|---:|---|
| `includeInactive` | `false` | Include inactive students |
| `page` | `0` | Page number |
| `size` | `10` | Page size |
| `sortBy` | `id` | Sort field |
| `direction` | `asc` | Sort direction |

Example:

```text
GET /api/students?page=0&size=10&sortBy=firstName&direction=asc
```

## Department Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/departments` | Create a new department |
| GET | `/api/departments` | Get active departments |
| GET | `/api/departments/{id}` | Get department by id |
| PUT | `/api/departments/{id}` | Update department |
| DELETE | `/api/departments/{id}` | Soft delete department |

## Sample Student Create Request

```json
{
  "firstName": "Utku",
  "lastName": "Ünver",
  "email": "utku@gmail.com",
  "birthDate": "1998-05-10",
  "phoneNumber": "05551234567",
  "departmentId": 1
}
```

## Sample Department Create Request

```json
{
  "name": "Computer Engineering",
  "code": "CENG"
}
```

## Standard Error Response

```json
{
  "timestamp": "2026-07-12T15:20:04.072316",
  "status": 409,
  "error": "Conflict",
  "message": "Department cannot be deleted because it has active students. Department id: 2",
  "path": "/api/departments/2",
  "errors": {}
}
```

## How to Run

1. Clone the repository.
2. Create PostgreSQL database:

```sql
CREATE DATABASE student_management_db;
```

3. Update database credentials in `application.yml`.
4. Run the application from IntelliJ IDEA.
5. Open Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

## Current Status

The project currently supports student and department management with PostgreSQL persistence and Swagger documentation.

Next planned improvements:

- Flyway database migrations
- Tests
- Authentication and authorization with Spring Security
- Docker support



A production-style Spring Boot REST API demonstrating layered architecture, JPA/Hibernate, PostgreSQL, Flyway migrations, validation, global exception handling, pagination, soft delete, and comprehensive testing (Unit, Web MVC, JPA Integration) with high code coverage.