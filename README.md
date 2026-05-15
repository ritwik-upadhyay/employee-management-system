# Employee Management System

Employee Management System is a full-stack CRUD web application built with Java, Spring Boot, Spring MVC, MySQL, JDBC, REST APIs, and Thymeleaf. It manages employee records and department data with both browser-based views and JSON APIs.

## Features

- Employee CRUD operations with department mapping
- Department CRUD operations
- RESTful APIs for employees and departments
- Spring MVC views using Thymeleaf
- JDBC-based repository layer
- Request validation and centralized exception handling
- Seed data for quick local testing

## Tech Stack

- Java 21
- Spring Boot
- Spring MVC
- Spring JDBC
- MySQL
- Thymeleaf
- Maven

## Project Structure

```text
src/main/java/com/example/ems
|- controller
|- dto
|- exception
|- model
|- repository
|- service
```

## Database Setup

1. Ensure MySQL is running locally.
2. Update credentials in [application.properties](/Users/ritwikupadhyay/Desktop/ems/src/main/resources/application.properties) if needed.
3. The app creates the `ems_db` database automatically if your MySQL user has permission.
4. Schema and seed data are loaded from [schema.sql](/Users/ritwikupadhyay/Desktop/ems/src/main/resources/schema.sql) and [data.sql](/Users/ritwikupadhyay/Desktop/ems/src/main/resources/data.sql).

Default datasource configuration:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ems_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
```

## Run the Project

```bash
./mvnw spring-boot:run
```

Open:

- Web UI: `http://localhost:8080`
- Employee API: `http://localhost:8080/api/employees`
- Department API: `http://localhost:8080/api/departments`

## Sample API Payloads

Create department:

```json
{
  "name": "Operations",
  "location": "Hyderabad"
}
```

Create employee:

```json
{
  "firstName": "Riya",
  "lastName": "Verma",
  "email": "riya.verma@ems.com",
  "phone": "+91 9123456789",
  "jobTitle": "Business Analyst",
  "salary": 65000,
  "hireDate": "2025-02-10",
  "departmentId": 1
}
```

## Notes

- A Maven wrapper is included, so you can run the project with `./mvnw` even if Maven is not installed globally.
- The project is ready to connect to a local MySQL instance and follows a layered OOP-friendly design.
