# Materia Medica

A Spring Boot 3.x herb catalogue for recording plants, reported uses, organ systems, personal remedy records, and private notes. The application deliberately distinguishes source context from medical advice.

## Run locally

Prerequisites: Java 17 or newer (Java 21 is supported) and no separate database setup for development.

```bash
./mvnw test
./mvnw spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080). The H2 development console is available at `/h2-console`.

The default `dev` profile uses an H2 **in-memory** database, as requested in the brief, so its data resets when the application stops. For a persistent deployment, activate the PostgreSQL profile and supply `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD`:

```bash
SPRING_PROFILES_ACTIVE=prod ./mvnw spring-boot:run
```

Development accounts:

- `admin` / `change-me` — `ADMIN` and `USER`
- `explorer` / `change-me` — `USER`

These credentials exist only to demonstrate authentication and authorization. Replace them and use environment-managed secrets before deployment.

## Assignment checklist

| Requirement | Implementation |
| --- | --- |
| Spring Boot / Java / Maven | Spring Boot 3.5.0, Java 17 target, Maven Wrapper |
| REST API | JSON CRUD endpoints for herbs, use cases, remedies, notes, and administrator-managed accounts |
| Security | BCrypt passwords, form login/logout, `ADMIN`/`USER` roles, owner checks, and administrator-only account API |
| Three related entities | `Herb` ↔ `UseCase`, `RemedyRecipe` ↔ `Herb`, recipes/notes → `AppUser` |
| JPA + Hibernate | Spring Data repositories, entity mappings, custom catalogue search JPQL query |
| Database | H2 in-memory development profile and PostgreSQL production profile; both update the schema automatically |
| Testing | Unit/service, repository/JPA, controller/API, application-context, and security-authorization tests |
| Web interface | Thymeleaf dashboard, navigation, sign-up/login, account-management table, personal-record forms, validation messages, and search/filter |
| Exceptions and validation | REST exception advice for not-found, forbidden, validation, conflict, and unexpected errors; friendly HTML errors and Bean Validation DTOs/forms |

## Main routes

- `GET /` — editorial herb-garden landing page
- `GET` / `POST /signup` — create a personal `USER` account
- `GET /herbs?search=skin&plantType=HERB` — searchable, filterable catalogue UI
- `GET /remedies` — public remedy-record UI
- `GET /my-records` — signed-in user's remedy records and notes; includes create, edit, and delete forms
- `GET /admin/users` — administrator account-management dashboard with a user table and role editor
- `GET /sources` — source policy, recommended catalogue sources, and image-credit practice
- `GET /api/herbs`, `/api/use-cases`, `/api/recipes` — public read API
- `GET`, `POST`, `PUT`, `DELETE /api/users/**` — administrator-only account CRUD API
- `POST`, `PUT`, `DELETE /api/herbs/**` and `/api/use-cases/**` — admin only
- `POST`, `PUT`, `DELETE /api/recipes/**` and `/api/notes/**` — authenticated; users can edit only their own records

## Data model and sourcing policy

Each use case records an effect, affected organs, an evidence level, and a source URL. Each herb and remedy record also supports a source link and safety notes. Herb profiles additionally store an image URL, credit line, and direct original-image URL. This makes it possible to import the planned 500-plant catalogue while retaining provenance.

The source field must be completed for every imported item. Use names, descriptions, and claims only in a way allowed by the source licence/terms. In particular, the Useful Tropical Plants database is CC BY-NC-SA, so any copied material must be attributed and should not be used in a commercial project. Keep any condition-related entry as a reported or traditional use with evidence context; do not represent it as a diagnosis, treatment, or personalised dosage recommendation.

## Architecture

```text
controller (web + REST)
        ↓
service (business rules and ownership checks)
        ↓
repository (Spring Data JPA + custom JPQL search)
        ↓
H2 database
```

Code is grouped by `config`, `controller`, `dto`, `entity`, `exception`, `mapper`, `repository`, and `service` packages, matching the requested layered architecture.

## Next data-import step

Once you provide the 500-plant list, import it in batches with: common name, scientific name, plant type, a concise original description, source URL, safety summary, related use cases, organs, evidence level, image URL, image credit, and image credit page URL. Recipes should retain preparation details and safety/source information separately from the plant profile.
