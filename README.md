# Task API

Simple REST API for task management built with Spring Boot.

## Tech Stack
- Java 21
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Maven
- JUnit 5
- Swagger

## Run Project

### 1. Create database (PostgreSQL)

```sql
CREATE DATABASE taskapi;
```

### 2. Configure DB

Edit `application.yaml`:

```properties
spring:
profiles:
active: dev
datasource:
url: jdbc:postgresql://localhost:5432/taskapi
username: yourUserName
password: yourPassword

---
spring:
config:
activate:
on-profile: dev
jpa:
hibernate:
ddl-auto: update
show-sql: true
```

### 3. Run app

```bash
./mvnw spring-boot:run
```

## API Docs

Swagger UI: http://localhost:8080/swagger-ui.html

## Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/task` | Create task |
| GET | `/api/task` | Get all tasks |
| GET | `/api/task/{id}` | Get task by id |
| PATCH | `/api/task/{id}` | Update task status |
| DELETE | `/api/task/{id}` | Delete task |

## Tests

```bash
./mvnw test
```