# DevConnect — Spring Boot Lab 01

## 1. Project Overview
**DevConnect** is a Spring Boot REST API backend for managing developer profiles and software projects, including developer skills, project required skills, and many-to-many assignments between developers and projects.

The application follows a clean layered architecture:
`HTTP Request -> Controller -> Request DTO -> Service -> Repository -> Database -> Entity -> Response DTO -> HTTP Response`

## 2. Group Name & Package Structure
- **Maven Group ID:** `com.devconnect`
- **Artifact ID:** `devconnect`
- **Base Package:** `com.devconnect`
- **Packages:**
  - `com.devconnect.controller` — REST controllers (`DeveloperController`, `ProjectController`)
  - `com.devconnect.dto` — Request and Response DTOs
  - `com.devconnect.entity` — JPA entities (`Developer`, `Project`)
  - `com.devconnect.repository` — Spring Data JPA repositories (`DeveloperRepository`, `ProjectRepository`)
  - `com.devconnect.service` / `com.devconnect.service.impl` — Service interfaces and implementations
  - `com.devconnect.exception` — Custom exceptions and `GlobalExceptionHandler`

## 3. Technologies Used
- Java 25
- Spring Boot 4.0.11
- Spring Web MVC (`spring-boot-starter-webmvc`)
- Spring Data JPA & Hibernate (`spring-boot-starter-data-jpa`)
- MySQL (`mysql-connector-j`) for primary local persistence
- H2 (`com.h2database:h2`) for automated tests and optional file-backed local fallback (`h2` profile)
- Maven Wrapper (`./mvnw`)
- JUnit 5 & Spring MockMvc for integration testing

## 4. Prerequisites
- **JDK 25** (e.g. `/Library/Java/JavaVirtualMachines/jdk-25.jdk/Contents/Home`)
- **MySQL 8.x / 9.x** running locally on port `3306` (or the optional `h2` profile)
- **Maven** or the included `./mvnw` wrapper

## 5. Java & Spring Boot Versions
- **Java Version:** `25`
- **Spring Boot Version:** `4.0.11`

## 6. Database Installation & Setup
1. Start your local MySQL server on `localhost:3306`.
2. Ensure your MySQL user has permission to create/access the `devconnect` schema (the JDBC URL includes `createDatabaseIfNotExist=true`).
3. Hibernate uses `spring.jpa.hibernate.ddl-auto=update`, so tables (`developers`, `developer_skills`, `projects`, `project_skills`, `project_developers`) are automatically created/updated and data persists across application restarts.

> **Optional file-backed H2 profile:** If MySQL credentials are unavailable during local testing, you can run with `--spring.profiles.active=h2` (`-Dspring-boot.run.profiles=h2`), which persists data to `./data/devconnect.mv.db` in MySQL compatibility mode.

## 7. Environment Variable Configuration
Database credentials are never hardcoded in `application.properties`. Configure them with environment variables:

| Variable | Default Value | Description |
| :--- | :--- | :--- |
| `DB_URL` | `jdbc:mysql://localhost:3306/devconnect?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` | JDBC connection URL |
| `DB_USERNAME` | `root` | Database username |
| `DB_PASSWORD` | *(empty)* | Database password |
| `SERVER_PORT` | `8080` | HTTP server port |

Example (macOS/Linux `zsh`):
```bash
export DB_URL="jdbc:mysql://localhost:3306/devconnect?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USERNAME="root"
export DB_PASSWORD="your_mysql_password"
```

## 8. How to Run the Application
Run tests:
```bash
./mvnw clean test
```

Run the Spring Boot server (MySQL):
```bash
export DB_PASSWORD="your_mysql_password"
./mvnw spring-boot:run
```

Run the Spring Boot server (optional file-backed H2 profile):
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

*(If `java` is not on your default `PATH`, prefix commands with `JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-25.jdk/Contents/Home`.)*

## 9. Developer Endpoints
Base path: `/api/developers`

| Operation | HTTP Method | URL | Success Status |
| :--- | :--- | :--- | :--- |
| Create Developer | `POST` | `/api/developers` | `201 Created` |
| Get All Developers | `GET` | `/api/developers` | `200 OK` |
| Get Developer By ID | `GET` | `/api/developers/{id}` | `200 OK` |
| Full Update Developer | `PUT` | `/api/developers/{id}` | `200 OK` |
| Partial Update Developer | `PATCH` | `/api/developers/{id}` | `200 OK` |
| Search Developers By Skill | `GET` | `/api/developers/search?skill={skill}` | `200 OK` |

## 10. Project Endpoints
Base path: `/api/projects`

| Operation | HTTP Method | URL | Success Status |
| :--- | :--- | :--- | :--- |
| Create Project | `POST` | `/api/projects` | `201 Created` |
| Get All Projects | `GET` | `/api/projects` | `200 OK` |
| Get Project By ID | `GET` | `/api/projects/{id}` | `200 OK` |
| Full Update Project | `PUT` | `/api/projects/{id}` | `200 OK` |
| Partial Update Project | `PATCH` | `/api/projects/{id}` | `200 OK` |
| Search Projects By Skill | `GET` | `/api/projects/search?skill={skill}` | `200 OK` |
| Get Projects By Developer ID | `GET` | `/api/projects/developer/{developerId}` | `200 OK` |

## 11. HTTP Methods & Example URLs
- `POST http://localhost:8080/api/developers`
- `GET http://localhost:8080/api/developers`
- `GET http://localhost:8080/api/developers/1`
- `PUT http://localhost:8080/api/developers/1`
- `PATCH http://localhost:8080/api/developers/1`
- `GET http://localhost:8080/api/developers/search?skill=Java`
- `POST http://localhost:8080/api/projects`
- `GET http://localhost:8080/api/projects`
- `GET http://localhost:8080/api/projects/1`
- `PUT http://localhost:8080/api/projects/1`
- `PATCH http://localhost:8080/api/projects/1`
- `GET http://localhost:8080/api/projects/search?skill=Spring%20Boot`
- `GET http://localhost:8080/api/projects/developer/1`

## 12. Request DTO Field Descriptions

### Developer Request DTOs
- **`DeveloperCreateRequestDTO`** (`POST`):
  - `name` (`String`, required, non-blank)
  - `email` (`String`, required, non-blank, unique case-insensitively)
  - `bio` (`String`, optional)
  - `githubUrl` (`String`, optional)
  - `skills` (`List<String>`, optional; blank entries are ignored, duplicates deduplicated)
- **`DeveloperUpdateRequestDTO`** (`PUT`):
  - Same fields as create; `name` and `email` are required. `bio`, `githubUrl`, and `skills` replace existing values (`null` clears `bio`/`githubUrl`, `null` or `[]` clears `skills`).
- **`DeveloperPatchRequestDTO`** (`PATCH`):
  - All fields optional (`name`, `email`, `bio`, `githubUrl`, `skills`). Only non-null fields are updated.

*(Server-controlled fields `id` and `createdAt` are excluded from all request DTOs.)*

### Project Request DTOs
- **`ProjectCreateRequestDTO`** (`POST`):
  - `title` (`String`, required, non-blank, unique case-insensitively)
  - `description` (`String`, optional)
  - `status` (`String`, optional; defaults to `"PLANNING"` when `null`, must be non-blank if supplied)
  - `repoUrl` (`String`, optional)
  - `requiredSkills` (`List<String>`, optional)
  - `developerIds` (`List<Long>`, optional; each ID must exist in `developers` and must not be duplicated)
- **`ProjectUpdateRequestDTO`** (`PUT`):
  - Same fields as create; `title` is required. `description`, `repoUrl`, `requiredSkills`, and `developerIds` replace existing values; `status` defaults to `"PLANNING"` if `null`.
- **`ProjectPatchRequestDTO`** (`PATCH`):
  - All fields optional (`title`, `description`, `status`, `repoUrl`, `requiredSkills`, `developerIds`). Only non-null fields are updated.

## 13. Response DTO Field Descriptions
- **`DeveloperResponseDTO`**:
  - `id` (`Long`) — server-generated primary key
  - `name` (`String`)
  - `email` (`String`)
  - `bio` (`String`)
  - `githubUrl` (`String`)
  - `skills` (`Set<String>`)
  - `projectIds` (`List<Long>`) — IDs of assigned projects (avoids recursive entity serialization)
  - `createdAt` (`LocalDateTime`) — server-managed creation timestamp
- **`ProjectResponseDTO`**:
  - `id` (`Long`) — server-generated primary key
  - `title` (`String`)
  - `description` (`String`)
  - `status` (`String`)
  - `repoUrl` (`String`)
  - `requiredSkills` (`Set<String>`)
  - `developerIds` (`List<Long>`) — IDs of assigned developers (avoids recursive entity serialization)
  - `createdAt` (`LocalDateTime`) — server-managed creation timestamp

## 14. Example Request & Response JSON

### Create Developer (`POST /api/developers`)
Request:
```json
{
  "name": "Ariyan Sonawane",
  "email": "ariyan@example.com",
  "bio": "Second-year CS student building Spring Boot APIs",
  "githubUrl": "https://github.com/ariyan452007",
  "skills": ["Java", "Spring Boot", "MySQL"]
}
```
Response (`201 Created`):
```json
{
  "id": 1,
  "name": "Ariyan Sonawane",
  "email": "ariyan@example.com",
  "bio": "Second-year CS student building Spring Boot APIs",
  "githubUrl": "https://github.com/ariyan452007",
  "skills": ["Java", "Spring Boot", "MySQL"],
  "projectIds": [],
  "createdAt": "2026-12-18T18:30:00.123456"
}
```

### Create Project (`POST /api/projects`)
Request:
```json
{
  "title": "DevConnect API",
  "description": "Backend service matching developers with projects",
  "status": "IN_PROGRESS",
  "repoUrl": "https://github.com/ariyan452007/DevConnect",
  "requiredSkills": ["Java", "Spring Boot", "JPA"],
  "developerIds": [1]
}
```
Response (`201 Created`):
```json
{
  "id": 1,
  "title": "DevConnect API",
  "description": "Backend service matching developers with projects",
  "status": "IN_PROGRESS",
  "repoUrl": "https://github.com/ariyan452007/DevConnect",
  "requiredSkills": ["Java", "Spring Boot", "JPA"],
  "developerIds": [1],
  "createdAt": "2026-12-18T18:31:00.123456"
}
```

### Error Response Example (`404 Not Found` / `409 Conflict` / `400 Bad Request`)
```json
{
  "timestamp": "2026-12-18T18:32:00.123456",
  "status": 404,
  "error": "Not Found",
  "message": "Developer not found with id: 999"
}
```

## 15. PUT and PATCH Behavior
- **PUT (Full Replacement):** Replaces all permitted fields of the target resource. Required fields (`name`/`email` for Developer, `title` for Project) must be non-blank. Optional fields (`bio`, `githubUrl`, `description`, `repoUrl`) are overwritten with the supplied value (including `null`), and collection fields (`skills`, `requiredSkills`, `developerIds`) are replaced (`null` or `[]` clears them). `id` and `createdAt` are always preserved.
- **PATCH (Partial Update — Non-Null-Only Policy):** Updates only fields that are non-null in the JSON payload. Both **omitted fields** and **explicit `null` values** are treated as **unchanged**, so existing field values and relationships are never accidentally overwritten. Passing `""` for optional text fields or `[]` for collection fields clears them when explicitly intended.

## 16. Skill-Search Behavior
- Skills are stored as normalized `@ElementCollection` sets (`developer_skills` and `project_skills`).
- `GET /api/developers/search?skill=...` and `GET /api/projects/search?skill=...` execute case-insensitive JPQL queries (`LOWER(s) = LOWER(:skill)`) with `DISTINCT` so no duplicate entities are returned.
- Searching with a nonexistent skill returns `200 OK` with `[]`. Searching with a blank `skill` query parameter returns `400 Bad Request`.

## 17. Developer-Project Relationship Behavior
- `Project` and `Developer` have a bidirectional `@ManyToMany` relationship backed by the `project_developers` join table (`Project` owns the relationship).
- When creating or updating a project with `developerIds`:
  - Every ID is resolved via `DeveloperRepository.findById(...)`; any unknown ID returns `404 Not Found`.
  - Duplicate developer IDs in `developerIds` return `409 Conflict`.
- `GET /api/projects/developer/{developerId}` checks `developerRepository.existsById(developerId)` (`404 Not Found` if missing) and runs `SELECT DISTINCT p FROM Project p JOIN p.developers d WHERE d.id = :developerId`.
- Response DTOs return `projectIds` / `developerIds` instead of nested entities, preventing infinite JSON recursion.

## 18. Testing Checklist
- [x] Create developer (`201 Created`), ignore client `id`/`createdAt`
- [x] Get developer by ID (`200 OK`) and list all developers (`200 OK`)
- [x] Full PUT update & partial PATCH update preserving untouched and explicit-`null` fields
- [x] Search developers by existing skill (case-insensitive) and nonexistent skill (`[]`)
- [x] Unknown developer ID (`404 Not Found`), duplicate email (`409 Conflict`), blank input (`400 Bad Request`)
- [x] Create project (`201 Created`) with resolved `developerIds`
- [x] Get project by ID (`200 OK`), list all projects (`200 OK`), PUT & PATCH updates
- [x] Search projects by existing/nonexistent skill (`DISTINCT`)
- [x] Get projects by developer ID (`GET /api/projects/developer/{developerId}`)
- [x] Unknown project ID (`404`), unknown developer ID in relationship (`404`), duplicate project title (`409`), duplicate `developerIds` (`409`)
- [x] Verify persistence across application restarts

## 19. Known Limitations or Incomplete Work
- Automated integration tests run against an in-memory H2 database configured in MySQL compatibility mode (`MODE=MySQL`) so tests are self-contained and require no external database password.
- Deletion (`DELETE`) endpoints are intentionally omitted because they are outside the Lab 01 requirements.
- Authentication/authorization and Bean Validation annotations (`@Valid`) are outside the Lecture 6 scope; validation is performed explicitly in the service layer.
