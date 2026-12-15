# DevConnect — Spring Boot Lab 01 (Group A)

Developer and Project modules of the DevConnect API, completed end to end: request/response
DTOs at the API boundary, service logic with mapping, and JPA repository queries against
PostgreSQL.

| | |
|---|---|
| Group | A |
| Instructor starter | https://github.com/ayushsharmasst/DevConnect-2 |
| This repository | https://github.com/thewildofficial/DevConnect |
| Student | Aban Hasan (thewildofficial) |

The starter's packages (`com.devconnect.DevConnect`), entity model and layered structure
(controller → service → repository) are kept. Everything below is what was added or completed.

---

## 1. Stack

- Java 17, Spring Boot 4.1.2 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`,
  `spring-boot-starter-validation`), Hibernate ORM
- PostgreSQL (driver is in the starter's `pom.xml`)
- Maven wrapper (`./mvnw`), so no local Maven install is needed

## 2. Setup and run

### 2.1 Database

Create the database and the application user once (psql, as a superuser):

```sql
CREATE DATABASE devconnecta;
CREATE USER devconnect_a WITH PASSWORD 'choose-a-local-password';
GRANT ALL ON DATABASE devconnecta TO devconnect_a;
-- PostgreSQL 15+ only: the app user needs to own the schema it creates tables in
ALTER SCHEMA public OWNER TO devconnect_a;
```

`spring.jpa.hibernate.ddl-auto=update` creates the tables on first start
(`developers`, `skills`, `projects`, `project_members`, `developer_skills`, `project_tech_stack`).

### 2.2 Configuration

No credentials are committed. `src/main/resources/application.properties` reads them from the
environment:

| Variable | Required | Default | Meaning |
|---|---|---|---|
| `DB_PASSWORD` | yes | — (no default) | password of the database user |
| `DB_USERNAME` | no | `devconnect_a` | database user |
| `DB_URL` | no | `jdbc:postgresql://localhost:5432/devconnecta` | JDBC URL |
| `SERVER_PORT` | no | `8080` | HTTP port |

`DB_PASSWORD` deliberately has no default, so a missing password fails at startup instead of
silently using a committed one.

### 2.3 Start

```bash
export DB_PASSWORD='choose-a-local-password'
./mvnw spring-boot:run
# or: ./mvnw clean package && java -jar target/DevConnect-0.0.1-SNAPSHOT.jar
```

Health check: `GET http://localhost:8080/health` → `DevConnect Application is LIVE and HEALTHY!!!`

## 3. Endpoints

Base path `/api/v1`. Status codes are part of the contract: `200` read/update, `201` create,
`400` invalid body, `404` unknown id, `409` duplicate.

### Developer module

| Method | Path | Body / query | Success | Errors |
|---|---|---|---|---|
| POST | `/developers` | `CreateDeveloperRequestDTO` | 201 + `Location` | 400, 404 (unknown skill id), 409 (email or phone already used) |
| GET | `/developers` | — | 200, list of `DeveloperSummaryDTO` (`[]` when empty) | — |
| GET | `/developers/{id}` | path `id` | 200, `DeveloperResponseDTO` | 404 |
| PUT | `/developers/{id}` | `UpdateDeveloperRequestDTO` | 200, `DeveloperResponseDTO` | 400, 404, 409 |
| PATCH | `/developers/{id}` | `PatchDeveloperRequestDTO` | 200, `DeveloperResponseDTO` | 400, 404, 409 |
| GET | `/developers/search?skill=Java` | query `skill` | 200, list of `DeveloperSummaryDTO` | 400 (blank skill) |

### Project module

| Method | Path | Body / query | Success | Errors |
|---|---|---|---|---|
| POST | `/projects` | `CreateProjectRequestDTO` | 201 + `Location` | 400, 404 (unknown owner or skill), 409 (same member twice) |
| GET | `/projects` | — | 200, list of `ProjectSummaryDTO` | — |
| GET | `/projects/{id}` | path `id` | 200, `ProjectResponseDTO` | 404 |
| PUT | `/projects/{id}` | `UpdateProjectRequestDTO` | 200, `ProjectResponseDTO` | 400, 404, 409 |
| PATCH | `/projects/{id}` | `PatchProjectRequestDTO` | 200, `ProjectResponseDTO` | 400, 404, 409 |
| GET | `/projects/search?skill=Spring%20Boot` | query `skill` | 200, list of `ProjectSummaryDTO` | 400 |
| GET | `/projects/developers/{id}` | path `id` | 200, list of `ProjectSummaryDTO` | 404 (unknown developer) |

`/projects/developers/{id}` uses the relationship the model defines: a developer is linked to a
project as its **owner** (`projects.owner_id`) or as a **member**
(`project_members.developer_id`). Both are returned, without duplicates.

### Skills (supporting endpoint, not part of the two graded modules)

Skills are the join targets for `developers.skills` and `projects.tech_stack`, and the starter had
no way to create them, so `POST/GET /api/v1/skills` were added to make the two modules usable and
testable. `POST` is 201, `GET /skills` and `GET /skills/{id}` are 200/404, a duplicate name is 409.

## 4. Request and response fields

### Developer

`CreateDeveloperRequestDTO` (POST)

| Field | Type | Rules |
|---|---|---|
| `name` | string | required, 2–100 chars |
| `email` | string | required, valid email, ≤255 chars, unique |
| `phoneNumber` | string | required, E.164 (`+919876543210`), 8–16 chars, unique |
| `bio` | string | required, ≤2000 chars |
| `githubUrl`, `linkedInUrl` | string | optional, valid URL |
| `yearsOfExperience` | number | required, 0–60 |
| `skillIds` | number[] | optional, ids of existing skills |

`UpdateDeveloperRequestDTO` (PUT) — the same fields, all required except the two URLs and
`skillIds`; the body is the whole resource.

`PatchDeveloperRequestDTO` (PATCH) — any subset of `name`, `email`, `phoneNumber`, `bio`,
`githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skillIds`.

`DeveloperResponseDTO` — `id`, `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`,
`githubUrl`, `linkedinUrl`, `skills` (sorted skill **names**), `activeProjectCount`
(projects owned), `createdAt`, `updatedAt`. Ids and timestamps are server-controlled.

`DeveloperSummaryDTO` (list and search rows) — `id`, `name`, `email`, `yearsOfExperience`, `skills`.

### Project

`CreateProjectRequestDTO` (POST)

| Field | Type | Rules |
|---|---|---|
| `projectTitle` | string | required, 2–150 chars |
| `description` | string | required, ≤2000 chars |
| `ownerId` | number | required, id of an existing developer |
| `techStackSkillIds` | number[] | optional, ids of existing skills |
| `githubUrl` | string | optional, valid URL |
| `members` | object[] | optional, `{ "developerId": number, "role": "OWNER" \| "ADMIN" \| "MENTOR" \| "CONTRIBUTOR" }` |

`UpdateProjectRequestDTO` (PUT) — the same fields, `projectTitle`, `description` and `ownerId`
required.

`PatchProjectRequestDTO` (PATCH) — any subset of `projectTitle`, `description`, `ownerId`,
`techStackSkillIds`, `githubUrl`, `members`.

`ProjectResponseDTO` — `projectId`, `projectTitle`, `description`, `githubUrl`, `ownerId`,
`ownerName`, `techStack` (`{id, name, category}`), `members`
(`{memberId, developerId, developerName, role, joinedAt}`), `createdAt`.

`ProjectSummaryDTO` (list, search, projects-by-developer rows) — `projectId`, `projectTitle`,
`githubUrl`, `ownerId`, `ownerName`, `techStack` (skill names), `memberCount`, `createdAt`.

Relationships are always flattened: a project never embeds a developer entity and a developer
never embeds projects, so no response can recurse.

## 5. PUT and PATCH behaviour

**PUT is a full replacement.** Every required field must be present. Optional fields that are
omitted are treated as cleared, and collections (`skillIds`, `techStackSkillIds`, `members`) are
replaced, not merged.

**PATCH is a partial update.** Only the fields in the body change:

| What the body contains | Result |
|---|---|
| field omitted | stored value unchanged |
| `"field": value` | stored value replaced |
| `"field": null` on a nullable field (`githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skillIds`, `techStackSkillIds`, `members`) | value cleared (the column becomes NULL / the collection empties) |
| `"field": null` on a required field (`name`, `email`, `phoneNumber`, `bio`, `projectTitle`, `description`, `ownerId`) | `400 Bad Request`, because the entity's `nullable = false` contract cannot hold |

The patch DTOs carry a `*Provided` flag set by Jackson's setters, which is how "absent from the
JSON" is told apart from "present and explicitly null". A PATCH body is not Bean-Validated as a
whole (it may contain one field), so the service validates the merged state instead: text lengths,
E.164 phone format, email shape, 0–60 experience, http(s) URLs, and uniqueness excluding the
record being updated.

Member rows are reconciled rather than deleted and re-inserted: a developer who stays on the
project keeps their row id and `joinedAt`, a new developer is inserted, and a dropped developer's
row is deleted (`Project.members` is `orphanRemoval = true`).

## 6. Design notes

- **DTO boundary.** Controllers accept and return DTOs only. No endpoint takes or returns
  `Developer`, `Project`, `Skill` or `ProjectMember`. GET endpoints use path and query inputs and
  have no request-body DTOs.
- **Mapping.** `mapper/DeveloperMapper`, `mapper/ProjectMapper` and `mapper/SkillMapper` are used by
  the service layer; controllers contain no persistence logic and repositories operate on entities.
- **Transactions.** Services are `@Transactional(readOnly = true)` with `@Transactional` on writes,
  so entity → DTO mapping happens inside the session (`spring.jpa.open-in-view=false`).
- **Relationship resolution.** `ownerId`, `skillIds`, `techStackSkillIds` and member `developerId`
  values are resolved through repositories before assignment; an unknown id is a `404`, never a
  silently dropped relationship.
- **Repository queries.**
  - Derived methods for field lookups and existence checks (`findByEmail`, `existsByEmailOrPhoneNumber`,
    `existsByEmailAndDeveloperIdNot`, `findByOwner_DeveloperId`, `countByOwner_DeveloperId`,
    `findByNameIgnoreCase`, ...).
  - JPQL with bound parameters where derivation is not enough:
    `DeveloperRepository.findBySkillName` (joins `d.skills`), `ProjectRepository.findBySkillName`
    (joins `p.techStack`), `ProjectRepository.findByDeveloperId` (owner or member).
  - Every query uses `DISTINCT` where a collection join could return the same row twice.
- **Entity model fixes** (the model is retained; two mappings were corrected because the starter
  could not persist them):
  - `ProjectMember.developer` and `ProjectMember.project` were `@ManyToMany` over a single join
    column, which contradicts the table's unique `(developer_id, project_id)` pair and cannot be
    mapped that way. Both are now `@ManyToOne`, which is what a member row is.
  - `Project.members` is `orphanRemoval = true` so removing a member deletes the row.
  - `Developer.replaceSkills` / `Project.replaceTechStack` replace a managed collection in place, so
    join-table rows are updated instead of appended.
  - `Developer.getActiveProjectCount()` is null-safe for a developer that was just constructed.
  - Removed two dead methods that could not work: the native `findByEmailAndPhoneNumber` (declared
    `Optional<Developer>` but selects `COUNT(*)`) and the invalid JPQL `LOWER(s)` in the skill search
    (now `LOWER(s.name)`).

## 7. Checks performed

Run against PostgreSQL 16 with the app started from the packaged jar, plus a restart.

| Check | Result |
|---|---|
| Create and retrieve a developer | 201, then 200 with the same values |
| List developers | 200, summary rows |
| Full update (PUT) | 200; skills replaced (`["PostgreSQL"]`), not merged |
| Partial update (PATCH) | 200; only the sent field changed, name/email/phone/skills/experience unchanged |
| PATCH clearing a nullable field | 200; `githubUrl` became `null` |
| PATCH a required field to null | 400 |
| Skill search, matching | 200 with the developer/project; case-insensitive (`Java` and `java` both match) |
| Skill search, non-matching | 200 with `[]` (not 404) |
| Duplicate developer (email or phone) | 409 |
| Duplicate skill name | 409 |
| Unknown developer / project / skill id | 404 |
| Projects for a developer | 200 for the owner and for a member-only developer |
| Projects for an unknown developer | 404 |
| Create project with an unknown owner or skill | 404 |
| Create project with the same member twice | 409 |
| PUT project | 200; title, owner, tech stack and members all replaced |
| PATCH project | 200; githubUrl changed, title/stack/members unchanged |
| PATCH project members | 200; role change kept the row, a dropped member was deleted, a new one inserted |
| Persistence across restart | After stopping and restarting the jar: developers, skills, project, tech stack, members and roles all still present |

The Postman collection (`postman/DevConnect-LAB01.postman_collection.json`) reproduces every row
above; it asserts status codes and, where it matters, the DTO shape.

## 8. Postman collection

`postman/DevConnect-LAB01.postman_collection.json` — 41 requests in three folders, meant to be run
in order:

1. **00 Skills** — creates the four skills the later requests use.
2. **01 Developer** — create, duplicate conflict, validation failure, unknown skill, list, get,
   get unknown, skill search (match / case-insensitive / no match), PUT, PUT conflict, PATCH,
   PATCH clear, PATCH required-null, PATCH unknown.
3. **02 Project** — create, duplicate member, unknown owner, unknown skill, missing title, list,
   get, get unknown, skill search, projects by developer (owner and member), unknown developer,
   PUT, PATCH, PATCH members, PATCH required-null, PATCH unknown.

Ids are passed through collection variables (`skillJava`, `skillSpring`, `skillPostgres`,
`skillReact`, `developerId`, `developerId2`, `projectId`), so the run works on a clean database
without editing requests. Set `baseUrl` (default `http://localhost:8080`) and run:

```bash
newman run postman/DevConnect-LAB01.postman_collection.json
```

## 9. Not done / known limits

- Bean Validation annotations beyond the request DTOs, a global `@RestControllerAdvice`, authentication
  and pagination are out of scope for this lab (handout §6). Errors therefore use Spring's default
  error body, with the correct status code.
- `GET /developers` and `GET /projects` return every row: no pagination.
- `DeveloperPrimaryKey` is kept from the starter but unused (its `@IdClass`/`@EmbeddedId` usage is
  commented out in `Developer`).
- The supporting `/api/v1/skills` endpoints are outside the two graded modules; they exist so skills
  can be created before a developer or project references them.
- There is no delete endpoint for either module: the handout lists create, list, retrieve, PUT, PATCH,
  skill search and projects-by-developer only.
