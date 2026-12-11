# tasks-api

A small REST CRUD service for a `tasks` resource. I built it as a sample of how I usually structure a Spring Boot backend: thin controller, service layer, DTOs, validation, one place for error handling, and tests at each level.

Published by Alpha Solutions as a portfolio sample. MIT licensed, so use whatever is useful.

## Stack

- Java 21, Spring Boot 3.5
- Spring Web, Spring Data JPA, Bean Validation
- H2 in-memory database (swap the datasource for Postgres/MySQL when you need persistence)
- springdoc-openapi for Swagger UI
- JUnit 5, Mockito, MockMvc

## Run it

```bash
mvn spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:tasks`, user `SA`, empty password)

With Docker:

```bash
docker build -t tasks-api .
docker run --rm -p 8080:8080 tasks-api
```

## Endpoints

| Method | Path | Notes |
|--------|------|-------|
| GET | `/api/tasks` | Paged. Optional `status`, `page`, `size`, `sort` |
| GET | `/api/tasks/{id}` | 404 if missing |
| POST | `/api/tasks` | 201 with a `Location` header |
| PUT | `/api/tasks/{id}` | Replaces title, description, due date; status only changes if sent |
| DELETE | `/api/tasks/{id}` | 204, or 404 if missing |

A `task` has `title` (required, max 120), `description` (max 1000), `status` (`TODO`, `IN_PROGRESS`, `DONE`) and `dueDate`.

Example:

```bash
curl -i -X POST localhost:8080/api/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title": "Write README", "dueDate": "2027-01-10"}'
```

Errors come back as `application/problem+json`:

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Validation failed",
  "instance": "/api/tasks",
  "errors": { "title": "title is required" }
}
```

## Tests

```bash
mvn test
```

- `TaskServiceTest`: plain JUnit + Mockito, no Spring context
- `TaskControllerTest`: `@WebMvcTest` with a mocked service, covers status codes, validation and error bodies
- `TaskApiIntegrationTest`: `@SpringBootTest` against H2, full create/read/update/delete round trip

## Layout

```
src/main/java/dev/alphasolutions/tasks
  domain/    Task entity, TaskStatus
  repo/      Spring Data repository
  service/   TaskService, TaskNotFoundException
  web/       controller, request/response records, GlobalExceptionHandler
```

## Things I'd change for a real project

- Replace H2 with Postgres and use Flyway instead of `ddl-auto=update`
- Add authentication (Spring Security, JWT or OAuth2 depending on the setup)
- Turn off the H2 console and Swagger UI outside dev

## Need something similar?

This is the kind of backend I build and fix: Java, Spring Boot, AWS and microservices.

- [Fix a Spring Boot bug or add a REST API](https://www.fiverr.com/alphasolutionsw/fix-a-java-spring-boot-bug-or-add-a-rest-api)
- [Upgrade your Java app to 17 or 21 and Spring Boot 3](https://www.fiverr.com/alphasolutionsw/upgrade-your-java-app-to-17-or-21-and-spring-boot-3)
- [Alpha Solutions on Fiverr](https://www.fiverr.com/alphasolutionsw)

See also: [spring-boot-2-to-3-migration](https://github.com/alphasolutionsw/spring-boot-2-to-3-migration), a worked example of the upgrade.
