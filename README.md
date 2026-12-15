# DevConnect Lab 01

Author: Hitesh Sinha

A Spring Boot 4.1.2 and PostgreSQL API for developer profiles and projects. Requires Java 17 or newer and PostgreSQL. Start with `./mvnw spring-boot:run` after creating the database configured in `src/main/resources/application.properties` (`devconnectB`, user `devconnect_b`). Set `DB_PASSWORD` in your environment. To use another database, override `spring.datasource.url`, `spring.datasource.username`, and `spring.datasource.password` with Spring command-line arguments or environment variables. Hibernate creates and updates the tables on startup.

Skills are existing related records. Seed them before using `skillIds`, for example:

```sql
INSERT INTO skills (name, category) VALUES ('Java', 'Backend'), ('Python', 'Backend');
SELECT id, name FROM skills;
```

All paths below begin with `/api/v1`. All request and response bodies are JSON. A successful POST returns 201. Other successful requests return 200, including an empty array for a list with no matches. An unknown developer, project, skill ID, or member ID returns 404. Duplicate developer email, phone, GitHub URL, or LinkedIn URL returns 409. A project owner appearing in `memberIds` returns 409. Invalid required fields and malformed PATCH field values return 400.

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/developers` | Create a developer |
| GET | `/developers` | List developers |
| GET | `/developers/{id}` | Get a developer |
| PUT | `/developers/{id}` | Replace editable developer fields |
| PATCH | `/developers/{id}` | Change selected developer fields |
| GET | `/developers/search?skill=Java` | Find developers by skill name, case insensitive |
| POST | `/projects` | Create a project |
| GET | `/projects` | List projects |
| GET | `/projects/{id}` | Get a project |
| PUT | `/projects/{id}` | Replace editable project fields |
| PATCH | `/projects/{id}` | Change selected project fields |
| GET | `/projects/search?skill=Java` | Find projects by skill name, case insensitive |
| GET | `/projects/developer/{developerId}` | Find projects owned by or including a developer |

Developer POST and PUT bodies accept `name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `gitHubUrl`, `linkedInUrl`, and `skillIds`. The first four fields and `yearsOfExperience` are required. `skillIds` is an array of existing skill IDs. Omitted optional fields on PUT are cleared, and omitted `skillIds` becomes an empty list. Developer responses contain `id`, those editable scalar fields, a sorted `skills` array of names, `createdAt`, and `updatedAt`.

Project POST and PUT bodies accept `title`, `description`, `status`, `ownerId`, `skillIds`, and `memberIds`. The first four fields are required. `status` is `OPEN`, `IN_PROGRESS`, `COMPLETED`, or `CANCELLED`. `ownerId`, `skillIds`, and `memberIds` refer to existing records. `memberIds` represents contributor memberships and must exclude the owner. Omitted arrays on PUT become empty. Project responses contain `id`, `title`, `description`, `status`, `ownerId`, `memberIds`, a sorted `skills` array of names, `createdAt`, and `updatedAt`.

PATCH accepts the same editable field names. Omitted fields stay unchanged. Explicit JSON `null` clears optional developer text fields (`city`, `gitHubUrl`, `linkedInUrl`). Explicit `null` on any other field returns 400. Set an array to `[]` to clear skills or project members. IDs and timestamps are server controlled.

## Request checklist

Use an API client with `Content-Type: application/json` and base URL `http://localhost:8080/api/v1`. Replace the example IDs with IDs returned by your database.

1. Seed `Java` and `Python` in `skills`, and note their IDs.
2. POST `/developers` with `{"name":"Alice","email":"alice@example.test","phoneNumber":"10001","bio":"Backend","yearsOfExperience":3,"skillIds":[1,2]}`. Expect 201 and a response with a generated ID and skill names.
3. Repeat the POST. Expect 409. Create another developer with a unique email and phone.
4. GET `/developers`, `/developers/{id}`, and `/developers/search?skill=Java`. Confirm records and the matching developer. Search for `Rust` and expect `[]`.
5. PUT `/developers/{id}` with the complete body and a changed `bio`. PATCH with `{"city":"Mumbai"}`. GET by ID and confirm `bio` and `city`, while `email` remains unchanged.
6. POST `/projects` with `{"title":"Connect","description":"Build API","status":"OPEN","ownerId":1,"skillIds":[1],"memberIds":[2]}`. Expect 201 and ID based relationships in the response.
7. GET `/projects`, `/projects/{id}`, `/projects/search?skill=Java`, and `/projects/developer/1` and `/projects/developer/2`. Search for `Rust` and expect `[]`.
8. PUT `/projects/{id}` with the complete body and a changed `description`. PATCH with `{"status":"IN_PROGRESS"}`. GET by ID and confirm the description, title, and status.
9. GET unknown developer and project IDs. Expect 404. POST a project with `ownerId` also in `memberIds`. Expect 409.
10. Restart the application, GET both records again, and confirm the updated fields and relationships persist in PostgreSQL.

## Checks performed

`./mvnw -q -DskipTests compile` and `./mvnw -q test` passed using a temporary PostgreSQL 18 database. The request checklist was exercised with an equivalent HTTP client. Matching and nonmatching searches, both owner and member lookups, duplicate contacts, unknown IDs, full updates, partial updates, and null handling returned the expected statuses. Developer and project responses contained only DTO fields. Updated records survived an application restart.

Incomplete work: none within the requested lab scope.
