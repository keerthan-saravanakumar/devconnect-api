# DevConnect API (Spring Boot Lab 01)

**Group:** A  **Starter:** `github.com/ayushsharmasst/DevConnect-2`
**Modules completed:** Developer and Project (create, list, get by id, PUT, PATCH, skill search, projects by developer)

Stack: Java 17, Spring Boot, Spring Data JPA (Hibernate), PostgreSQL, Maven wrapper.

## Setup

1. Create the database and user (names match the defaults in `application.properties`):

   ```sql
   CREATE USER devconnect_a WITH PASSWORD '<choose a password>';
   CREATE DATABASE devconnecta OWNER devconnect_a;
   ```

2. Provide the password through the environment. No credentials are committed.

   | Variable | Required | Default |
   |---|---|---|
   | `DB_PASSWORD` | yes | none |
   | `DB_USERNAME` | no | `devconnect_a` |
   | `DB_URL` | no | `jdbc:postgresql://localhost:5432/devconnecta` |

   ```bash
   export DB_PASSWORD=...        # PowerShell: $env:DB_PASSWORD="..."
   ./mvnw spring-boot:run
   ```
   In IntelliJ, add `DB_PASSWORD` under Run Configuration > Environment variables.

3. Hibernate creates the tables (`ddl-auto=update`, so data survives restarts). On startup
   `src/main/resources/data.sql` inserts 8 reference skills (ids 1-8: Java, Python, SQL,
   Spring Boot, React, Docker, Git, Machine Learning) if they are missing. The API has no
   skill endpoints, so requests reference skills by these ids.

Base URL: `http://localhost:8080`

## Endpoints

| Method | Path | Success | Errors |
|---|---|---|---|
| POST | `/api/v1/developers` | 201 + `Location` | 400 invalid body, 404 unknown skill id, 409 duplicate email/phone |
| GET | `/api/v1/developers` | 200 (empty list if none) | |
| GET | `/api/v1/developers/{id}` | 200 | 404 |
| GET | `/api/v1/developers/search?skill=` | 200 (empty list if no match) | 400 missing param |
| PUT | `/api/v1/developers/{id}` | 200 | 400, 404 developer or skill, 409 |
| PATCH | `/api/v1/developers/{id}` | 200 | 400, 404 developer or skill, 409 |
| POST | `/api/v1/projects` | 201 + `Location` | 400, 404 unknown owner/skill, 409 duplicate title for that owner |
| GET | `/api/v1/projects` | 200 (empty list if none) | |
| GET | `/api/v1/projects/{id}` | 200 | 404 |
| GET | `/api/v1/projects/search?skill=` | 200 (empty list if no match) | 400 missing param |
| GET | `/api/v1/projects/developers/{id}` | 200 (empty list if the developer has none) | 404 unknown developer |
| PUT | `/api/v1/projects/{id}` | 200 | 400, 404 project or skill, 409 |
| PATCH | `/api/v1/projects/{id}` | 200 | 400, 404 project or skill, 409 |

Skill search is case-insensitive on the skill name and each developer/project appears once.

## Request and response fields

**Developer request (POST / PUT)**: `name`, `email`, `phoneNumber` (E.164, e.g. `+919876543210`),
`bio` (max 255), `yearsOfExperience` (0-60) are required; `githubUrl`, `linkedInUrl`, `skillIds` are optional.

**Developer response**: `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`,
`skills` (`[{id, name}]`), `activeProjectCount` (projects owned), `createdAt`, `updatedAt`.
The phone number is accepted but not returned.

**Project request (POST)**: `title`, `description` (max 255 each), `ownerId` are required;
`githubUrl`, `skillIds` (the tech stack) are optional. **PUT** takes the same fields without `ownerId`:
the owner is fixed at creation.

**Project response**: `id`, `title`, `description`, `githubUrl`, `owner` (`{id, name}`),
`techStack` (`[{id, name}]`), `createdAt`.

`id`, `createdAt` and `updatedAt` are server-controlled and ignored if sent.

### PUT vs PATCH

- **PUT** sends the complete new state. Required fields must be present; optional fields that are
  left out (`githubUrl`, `linkedInUrl`, `skillIds`) are cleared.
- **PATCH** applies only the fields present in the body. **An omitted field and an explicit `null`
  are treated the same: unchanged.** Other rules: `skillIds` as a list replaces the skills (`[]` removes all);
  `githubUrl`/`linkedInUrl` set to `""` clear the stored value; required fields cannot be cleared.

### Rules applied

- Developer `email` (case-insensitive) and `phoneNumber` must be unique; an update does not conflict with itself.
- A project title must be unique per owner (case-insensitive).
- "Projects by developer" returns projects the developer owns **or** is a member of (via `ProjectMember`),
  each once.
- Related records are resolved through repositories before assignment; an unknown id fails the whole
  request with 404 and nothing is saved.
- Error responses use Spring's default error body (`message` is included). A global exception handler was
  out of scope for this lab; `ResourceNotFoundException` (404) and `DuplicateResourceException` (409)
  carry their status via `@ResponseStatus`.

## Structure

`controller` (HTTP only) -> `service` / `service.Impl` (logic, `@Transactional`) -> `repository` (entities only);
`mapper` converts DTOs to and from entities and is used by the services; `dto.developer`, `dto.project`, `dto.skill`.

## Changes made to the starter

Needed to make the application start and behave correctly:
- `ProjectMember`: `developer` and `project` were mapped with `@ManyToMany` on single-valued fields; changed to `@ManyToOne`.
- `Project.setTechStack` appended instead of replacing; `Developer` gained a matching replacing `setSkills`.
- `Developer.getActiveProjectCount` threw a NullPointerException for a newly created developer.
- Skill-search JPQL compared `LOWER(s)` (the entity) instead of `LOWER(s.name)`; the native `findByEmailAndPhoneNumber` query (a `COUNT` returned as an entity) was removed.
- `yearsOfExperience` was in the create DTO but never saved.
- The database password was hardcoded in `application.properties`; it now comes from `DB_PASSWORD`.
- Bio and project description limits are 255 to match the default column length (the starter DTO allowed 2000, which the column cannot store).

## Verification

Postman collection: `postman/DevConnect.postman_collection.json` (import, run the Developers folder, then Projects;
each request has assertions). Fill in this section from your own run before submitting.

- [x] Application starts against a fresh database and `data.sql` seeds the skills
- [x] Create + retrieve developer and project; list both
- [x] PUT: all fields replaced, id/createdAt unchanged
- [x] PATCH: untouched fields remain unchanged (also checked explicit `null`, `skillIds: []`, `githubUrl: ""`)
- [x] Skill search with matching and non-matching skills (developers and projects)
- [x] Projects by developer id; unknown developer returns 404
- [x] Unknown id returns 404; duplicate email/phone and duplicate project title return 409
- [x] Rows persisted in PostgreSQL and still present after restarting the application
- [x] Responses contain only DTO fields (no recursive entity data)

## Incomplete work / out of scope

Bean-validation error formatting, global exception handling, authentication and pagination were not
part of this lab. Adding project members is not exposed by any endpoint (the member relationship is only read).
