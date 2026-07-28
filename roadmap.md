# Materia Medica Minuscula — complete file guide

This is the guide to every meaningful file currently in this workspace. It separates editable project files from generated files, because generated files do not have independent code to maintain.

## First: where to edit things

| You want to change… | Edit here |
| --- | --- |
| A page's HTML and dynamic text | `src/main/resources/templates/` |
| Colours, spacing, fonts, responsive layout | `src/main/resources/static/css/application.css` |
| Images owned by this site | `src/main/resources/static/images/` |
| Page routes and form handling | `src/main/java/gympie/springboot/mmm/controller/WebPageController.java` |
| JSON API routes | `src/main/java/gympie/springboot/mmm/controller/api/` |
| Business rules and CRUD behaviour | `src/main/java/gympie/springboot/mmm/service/` |
| Database structure and relationships | `src/main/java/gympie/springboot/mmm/entity/` |
| Database queries | `src/main/java/gympie/springboot/mmm/repository/` |
| First-run sample herbs and users | `src/main/java/gympie/springboot/mmm/config/` |
| Database and server settings | `src/main/resources/application.properties` |
| Automated checks | `src/test/java/` |

The normal path through the app is:

```text
Browser → controller → service → repository → H2 database
                    ↘ mapper → DTO / Thymeleaf model → HTML page or JSON
```

- **Entity**: a Java class annotated with JPA annotations such as `@Entity`; Hibernate maps it to a database table.
- **Repository**: a Spring Data JPA interface. Extending `JpaRepository` supplies basic CRUD: create/save, read/find, update/save, and delete.
- **Service**: the middle layer that checks rules, resolves relationships, enforces ownership, and calls repositories.
- **DTO**: Data Transfer Object. It is a small request/response shape used at the web/API boundary instead of exposing database entities directly.
- **Thymeleaf template**: HTML with `th:*` attributes. The controller supplies data, then Thymeleaf turns it into normal HTML in the browser.

## Project-root files

| File | What it does |
| --- | --- |
| `.gitattributes` | Tells Git to keep the Unix Maven wrapper with LF line endings and the Windows wrapper with CRLF endings. |
| `.gitignore` | Tells Git not to track generated Maven output (`target/`), the local H2 database (`data/`, `*.mv.db`), and local IDE files. |
| `HELP.md` | Spring Initializr's default reference-links document. It is not used by the running application. |
| `README.md` | The project hand-off: requirements, routes, local run commands, development accounts, architecture, and source/safety policy. |
| `PROJECT_FILE_GUIDE.md` | This complete map of the workspace. |
| `pom.xml` | Maven's build definition. It selects Spring Boot 3.5.0/Java 17 and brings in Web, Thymeleaf, Security, JPA, Validation, H2, and test dependencies. Maven uses this to compile, test, and run the app. |
| `mvnw` | Maven Wrapper script for macOS/Linux. Run `./mvnw test` or `./mvnw spring-boot:run`; it downloads/uses the configured Maven version without a global Maven install. |
| `mvnw.cmd` | The same Maven Wrapper for Windows Command Prompt/PowerShell. |

### Maven wrapper directory

| File | What it does |
| --- | --- |
| `.mvn/wrapper/maven-wrapper.properties` | Pins the Maven Wrapper version and Maven 3.9.16 distribution URL used by `mvnw` and `mvnw.cmd`. |

## Java application files

### Application bootstrap

| File | What it does |
| --- | --- |
| `src/main/java/gympie/springboot/mmm/MmmApplication.java` | The main entry point. `@SpringBootApplication` enables component scanning, auto-configuration, and `SpringApplication.run(...)`; running this starts the server. |

### Configuration and initial data

| File | What it does |
| --- | --- |
| `config/SecurityConfig.java` | Spring Security configuration. It decides which routes are public, authenticated, or admin-only; uses the custom login page; enables logout; configures the access-denied page; and provides BCrypt password hashing. |
| `config/DevelopmentDataInitializer.java` | A first-run `CommandLineRunner`. When there are no users, it creates demonstration users, use cases, the first 15 herbs, and one sample remedy. It uses repositories/JPA to save them. |
| `config/CatalogueExpansionInitializer.java` | A second startup runner. It adds the extra catalogue plants, assigns categories, repairs earlier image records, and now supplies source-linked Wikimedia image URLs/credit pages for the 40 added herbs. It uses a transaction so the catalogue update is all-or-nothing. |

### HTML-page controller

| File | What it does |
| --- | --- |
| `controller/WebPageController.java` | Spring MVC `@Controller` for normal pages: home, login, sign-up, profile, herb list/detail, remedies, sources, and the add/edit herb forms. It puts DTOs/counts/filter choices into the Thymeleaf `Model`, validates forms, and chooses a template name. |

### JSON REST controllers

| File | What it does |
| --- | --- |
| `controller/api/HerbApiController.java` | `/api/herbs` JSON CRUD controller. GET searches/reads herbs; POST/PUT/DELETE call `HerbService`. Security rules in `SecurityConfig` limit changing herbs to admins. |
| `controller/api/UseCaseApiController.java` | `/api/use-cases` JSON CRUD controller for recorded effects, organs, evidence levels, and source URLs. Writes are admin-only. |
| `controller/api/RecipeApiController.java` | `/api/recipes` JSON CRUD controller for remedy records. It passes the signed-in user to the service so ownership is enforced. |
| `controller/api/NoteApiController.java` | `/api/notes` JSON CRUD controller for private notes. It fetches the signed-in user's notes and allows only the owner or an admin to change them. |

### DTOs and HTML form objects

| File | What it does |
| --- | --- |
| `dto/ApiError.java` | JSON error response shape: timestamp, HTTP status, error name, message, and field-level validation errors. |
| `dto/HerbRequest.java` | Validated input DTO for herb API create/update calls. Includes names, plant type/category, safety/source text, image/credit fields, and related use-case IDs. |
| `dto/HerbResponse.java` | Output DTO returned by herb services/APIs and used by page templates. It deliberately includes a nested list of use-case response data rather than a JPA entity. |
| `dto/HerbForm.java` | Mutable HTML-form version of a herb request. Thymeleaf needs getters/setters to bind `<input>` and `<select>` controls; it converts itself into `HerbRequest`. |
| `dto/NoteRequest.java` | Validated input DTO for creating/updating a personal note: herb ID and note text. |
| `dto/NoteResponse.java` | JSON/output DTO for a saved note, including the author-facing herb name and creation time. |
| `dto/RecipeRequest.java` | Validated input DTO for remedy-record CRUD, including content, safety notes, source URL, and the selected herb IDs. |
| `dto/RecipeResponse.java` | Output DTO for remedies. Its nested `HerbSummary` record avoids sending the entire herb object for every recipe. |
| `dto/RegistrationForm.java` | Validated, mutable sign-up form. It carries display name, username, email, password, and password confirmation from `signup.html` to `RegistrationService`. |
| `dto/UseCaseRequest.java` | Validated input DTO for use-case CRUD: name, effect, description, organs, evidence level, and source URL. |
| `dto/UseCaseResponse.java` | Output DTO for a use case and its organs/evidence/source context. |

### JPA entities and enums

| File | What it does |
| --- | --- |
| `entity/AppUser.java` | JPA `@Entity` mapped to `app_users`. Stores a username, email, BCrypt password hash, display name, and a JPA `@ElementCollection` of `Role` values. |
| `entity/Herb.java` | JPA `@Entity` mapped to `herbs`. Stores the plant profile, category, safety/source fields, image attribution, and the many-to-many relationship to `UseCase`. It also exposes the inverse recipe/note relationships. |
| `entity/UseCase.java` | JPA `@Entity` mapped to `use_cases`. Stores a reported effect, evidence level, source URL, a collection of organ names, and the inverse many-to-many relation to herbs. |
| `entity/RemedyRecipe.java` | JPA `@Entity` mapped to `remedy_recipes`. Stores one user's preparation record and a many-to-many herb list. Its `author` is a many-to-one `AppUser` relationship. |
| `entity/PersonalNote.java` | JPA `@Entity` mapped to `personal_notes`. Stores one private note, its author, its herb, and a timestamp populated at insert time by `@PrePersist`. |
| `entity/PlantType.java` | Enum used in JPA and forms for HERB, SHRUB, TREE, VINE, FERN, GRASS, SUCCULENT, and OTHER. |
| `entity/HerbCategory.java` | Enum for common, rare/uncommon, remedial context, and poisonous/high-caution browsing categories. It also provides the reader-friendly label shown in the UI. |
| `entity/EvidenceLevel.java` | Enum for the strength/context of a recorded use, such as traditional use, ethnobotanical record, emerging research, or established evidence. |
| `entity/Role.java` | Security enum containing `ADMIN` and `USER`. Spring Security converts these into authorities such as `ROLE_ADMIN`. |

### Repositories: JPA database access

| File | What it does |
| --- | --- |
| `repository/AppUserRepository.java` | `JpaRepository<AppUser, Long>` plus case-insensitive lookups by username/email. Used for registration, login, and owner lookup. |
| `repository/HerbRepository.java` | `JpaRepository<Herb, Long>` plus the custom JPQL search that checks common/scientific names, use names/effects, and organs. It also has plant-type/category filter queries. |
| `repository/UseCaseRepository.java` | `JpaRepository<UseCase, Long>` plus a case-insensitive name lookup used when seeding and validating relationships. |
| `repository/RemedyRecipeRepository.java` | `JpaRepository<RemedyRecipe, Long>` plus author-ordered recipe lookup. |
| `repository/PersonalNoteRepository.java` | `JpaRepository<PersonalNote, Long>` plus the query used to list a user's notes newest-first. |

### Services: rules, ownership, and mapping

| File | What it does |
| --- | --- |
| `service/HerbService.java` | Herb CRUD service. Chooses the correct repository search/filter, resolves use-case IDs into managed JPA entities, prevents unsafe deletion when notes exist, and maps entities to `HerbResponse`. |
| `service/UseCaseService.java` | Use-case CRUD service. Validates relationship-safe deletion, sorts results, and maps entities to DTOs. |
| `service/RecipeService.java` | Remedy CRUD service. Resolves selected herbs, finds the current author, and checks that only the owner or an admin can update/delete. |
| `service/NoteService.java` | Private-note CRUD service. Gets the current user, resolves the herb, and enforces note ownership/admin access. |
| `service/RegistrationService.java` | Sign-up logic. Checks duplicate username/email and password confirmation, BCrypt-hashes the password, then saves a new `USER` account. |
| `service/UserAccountDetailsService.java` | Spring Security `UserDetailsService`. Reads `AppUser` from JPA and turns its roles/password hash into the object Spring Security uses during login. |

### Mapper and exceptions

| File | What it does |
| --- | --- |
| `mapper/CatalogMapper.java` | Stateless converter from JPA entities to response DTOs. It prevents lazy JPA objects and password/entity internals leaking into JSON/templates. |
| `exception/ResourceNotFoundException.java` | Runtime exception for an ID/resource that does not exist. |
| `exception/ForbiddenOperationException.java` | Runtime exception for an authenticated user trying to change someone else's note/recipe. |
| `exception/RegistrationException.java` | Runtime exception for invalid sign-up business rules such as duplicate accounts or mismatched passwords. |
| `exception/RestExceptionHandler.java` | `@RestControllerAdvice` for API routes. Converts validation, missing-resource, forbidden, and generic errors into `ApiError` JSON with correct HTTP status codes. |

## Resources: configuration, HTML, CSS, and images

### Runtime configuration

| File | What it does |
| --- | --- |
| `src/main/resources/application.properties` | Spring Boot settings. It points JPA at the local file-backed H2 database, lets Hibernate update the schema, enables the H2 console, turns off Thymeleaf caching while developing, and suppresses sensitive error messages. |

### CSS

| File | What it does |
| --- | --- |
| `src/main/resources/static/css/application.css` | The site's single stylesheet. It defines the palette, book-paper backgrounds, navigation, responsive card grids, forms, buttons, page layouts, the hidden accessible `.sr-only` labels, and the image-fallback styling. Spring serves it at `/css/application.css`. |

### Image assets

| File | What it does |
| --- | --- |
| `src/main/resources/static/images/mmm-logo.png` | The MMM logo shown in the navigation and authentication pages. Served at `/images/mmm-logo.png`. |
| `src/main/resources/static/images/lavender-botanical-background.png` | Lavender artwork used as the home-page botanical background. |
| `src/main/resources/static/images/parchment-paper.png` | The aged-book-paper texture used behind catalogue, sources, remedies, and profile pages. |
| `src/main/resources/static/images/header-hanging-vines.png` | The transparent botanical vine ornament used in the desktop top bar. |

### Thymeleaf HTML templates

| File | What it does |
| --- | --- |
| `templates/home.html` | Landing page: motto/hero, navigation, live herb/remedy counts, featured herbs, and the safety notice. |
| `templates/login.html` | Spring Security login page. Submits its username/password form to `/login` and links to sign-up. |
| `templates/signup.html` | Account-registration page. Binds its fields to `RegistrationForm`, shows validation errors, and submits to `/signup`. |
| `templates/profile.html` | Signed-in user's simple profile page, contribution shortcut, and logout form. |
| `templates/sources.html` | Sources and credits page: sourcing principles, Kew/USDA/NCCIH/Elemental Planet/Wikimedia/Useful Tropical Plants links, and image-credit policy. |
| `templates/remedies/list.html` | Public remedy-record list. Loops over `recipes` supplied by the controller and displays ingredients, safety, and source links. |
| `templates/herbs/list.html` | Explore Herbs page. Contains the search/filter controls and loops over `herbs` to create cards. It lazy-loads image URLs and swaps to a fallback if a remote image errors. |
| `templates/herbs/detail.html` | One herb's profile page: image and credit link, taxonomy/category, reported uses/organs/evidence, safety text, and primary source. |
| `templates/herbs/form.html` | Authenticated community add-herb and admin edit-herb form. It uses `HerbForm`, requires source/image/credit fields, and displays Bean Validation errors. |
| `templates/error.html` | Generic friendly HTML error page for unexpected MVC errors. |
| `templates/error/access-denied.html` | Friendly page shown when Spring Security denies access. |

## Tests

Tests live under `src/test/java/` and run with `./mvnw test`. They use a separate test context/database, so they do not edit your normal herb database.

| File | What it checks and what it uses |
| --- | --- |
| `MmmApplicationTests.java` | Full `@SpringBootTest`: starts the real Spring application, runs the seed runners, checks the catalogue size/category/image attribution, and proves the context loads. |
| `repository/HerbRepositoryTests.java` | `@DataJpaTest`: starts JPA/Hibernate with an in-memory test H2 database, saves a herb/use case, then verifies the custom JPQL organ search. |
| `service/HerbServiceTests.java` | Pure Mockito unit test: replaces repositories with mocks, checks search-text trimming and DTO mapping, and verifies the repository call. It does not start a server/database. |
| `controller/HerbApiControllerTests.java` | `@WebMvcTest` + MockMvc: mocks `HerbService`, makes a fake HTTP GET to `/api/herbs`, and asserts the JSON output. |
| `controller/WebPageControllerTests.java` | `@WebMvcTest` + MockMvc: mocks page services, requests page/form routes, and asserts template names, important rendered text, profile rendering, and sign-up redirect behaviour. |

## IDE and the nested repository

| File | What it does |
| --- | --- |
| `.idea/.gitignore` | IntelliJ's own ignore rules for local shelves, workspace state, HTTP requests, and data-source files. |
| `.idea/compiler.xml` | IntelliJ compiler/annotation-processing settings for this Maven module. |
| `.idea/encodings.xml` | Sets the Java source directory to UTF-8. |
| `.idea/jarRepositories.xml` | IntelliJ's configured Maven repository locations. |
| `.idea/misc.xml` | IntelliJ project metadata: Maven project file and Java 17 SDK settings. |
| `.idea/vcs.xml` | IntelliJ Git-root mappings for this project and the nested repository. |
| `.idea/workspace.xml` | Your personal IntelliJ session state: open files, change list, local GitHub UI settings, and other machine-specific preferences. It is not application code and normally should not be committed. |
| `materia-medica_minuscula/README.md` | A one-line README belonging to a separate nested Git repository. The Spring Boot project does not read or use it. |

## Generated/runtime files and directories

These are real files, but they are produced from the files above and should not be manually edited.

| Path | What it is |
| --- | --- |
| `.git/` | Git's internal database: commits, refs, index, logs, and hooks. Git maintains it; edit source files with Git commands, not files inside this directory. |
| `data/materiamedica.mv.db` | The binary, local file-backed H2 database containing your saved users, herbs, remedies, and notes. It is created/updated while the app runs. |
| `data/materiamedica.lock.db` | H2's temporary lock/coordination file. It prevents incompatible simultaneous database access. |
| `target/classes/` | Maven's compiled application output: `.class` files plus copied resources such as `application.properties`, generated from `src/main`. |
| `target/test-classes/` | Compiled test `.class` files, generated from `src/test`. |
| `target/surefire-reports/TEST-*.xml` | Machine-readable JUnit reports, one for each of the five test classes. |
| `target/surefire-reports/*.txt` | Human-readable versions of those five test reports. |
| Other `target/` files | Maven compiler metadata and temporary build files. Delete/rebuild with Maven if needed; they are not project source. |

## Safe editing routine

1. Change HTML in `templates/` and CSS in `static/css/` for appearance.
2. Change a controller/service/entity only when behaviour or data needs to change.
3. Run `./mvnw test` after Java/template changes.
4. Run `./mvnw spring-boot:run`, then visit `http://localhost:8080` and hard-refresh the browser after CSS/image changes.
5. Do not edit `target/`, `data/`, or `.git/` by hand.
