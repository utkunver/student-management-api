# Student Management API

A production-style Spring Boot REST API for managing students and departments. It demonstrates a layered architecture, JPA/Hibernate with PostgreSQL, Flyway migrations, validation, global exception handling, pagination, soft delete, and unit, Web MVC and JPA integration tests.

## Tech Stack

- Java 21
- Spring Boot 4
- Spring Web
- Spring Data JPA
- Hibernate
- PostgreSQL
- Flyway
- Maven
- Lombok
- Bean Validation
- Swagger / OpenAPI
- JUnit 5, Mockito, MockMvc
- JaCoCo (test coverage)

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
CREATE DATABASE student_management_flyway_db;
```

Database configuration (`src/main/resources/application.yml`):

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/student_management_flyway_db
    username: postgres
    password: postgres

  jpa:
    hibernate:
      ddl-auto: validate

  flyway:
    enabled: true
    locations: classpath:db/migration
```

### Database Migrations

The schema is managed by Flyway. Hibernate only validates the schema (`ddl-auto: validate`) and never changes it.

| Version | Description |
|---|---|
| V1 | Create `departments` table |
| V2 | Create `students` table |
| V3 | Insert initial departments |
| V4 | Add indexes for common queries |
| V5 | Make student department required |

Migrations run automatically when the application starts.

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
CREATE DATABASE student_management_flyway_db;
```

3. Adjust the database credentials in `application.yml` if yours differ.
4. Start the application:

```bash
./mvnw spring-boot:run
```

5. Open Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

## Tests

```bash
./mvnw verify
```

The test suite includes:

- **Service unit tests** for student and department business rules, using Mockito
- **Web MVC tests** for the controllers, using MockMvc
- **Mapper tests** for entity ↔ DTO conversion
- **JPA integration test** for entity lifecycle behavior against PostgreSQL

`./mvnw verify` also generates a JaCoCo coverage report at `target/site/jacoco/index.html`.

> The integration tests need a running PostgreSQL database, configured as described above.

## Current Status

Version 1.0.0 covers student and department management with PostgreSQL persistence, Flyway migrations, Swagger documentation and automated tests.

Planned improvements:

- Authentication and authorization with Spring Security
- Docker support
- Testcontainers for database integration tests
