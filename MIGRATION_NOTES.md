# Migration & Refactoring Notes

This document records the complete end-to-end migration, refactoring, security hardening, bug fixes, and verification performed while migrating the Hospital Management System codebase from the upstream repository (`Utakarsh-Jain/HospitalManagementSystem`) into **Deepanwitha's** target repository (`Deepanwitha06/Hospital_Management_System`).

---

## 1. Attribution & Inheritance Boundary

- **Upstream Reference**: `https://github.com/Utakarsh-Jain/HospitalManagementSystem` (original Spring Boot, JPA, and JWT implementation structure).
- **Target Maintainer & Refactoring Author**: **Deepanwitha** (`https://github.com/Deepanwitha06/Hospital_Management_System`).
- **Inherited Architecture**: The overall 6-layer Spring Boot package structure (`config`, `controller`, `dto`, `entity`, `repository`, `service`), JPA table/column definitions (`users`, `patients`), Spring Security stateless JWT design, and REST endpoint contracts (`/api/auth/**`, `/api/patients/**`) were preserved intact.
- **Authored Modifications**: All source files, configuration files, test suites, build definitions, and documentation were reviewed, refactored, hardened, bug-fixed, and re-verified under Deepanwitha's coding conventions and Git branching workflow.

---

## 2. Branching & Migration Workflow

The repository follows a structured Git workflow matching the feature progression:

- `main` — Contains **only** `README.md` with full project documentation.
- `develop` — Holds the complete application codebase, integration branch, and `MIGRATION_NOTES.md`.
- Feature branches branched from `develop` and merged via `--no-ff`:
  1. `feature/UC1-entity-class` — Domain entities (`Role`, `User`, `Patient`) and entity unit tests.
  2. `feature/UC2-repository-layer` — Spring Data JPA repositories (`PatientRepository`, `UserRepository`) and JPA persistence tests.
  3. `feature/UC3-dto` — Request/response DTOs (`AuthRequest`, `AuthResponse`, `PatientDto`) and bean validation tests.
  4. `feature/UC4-service` — `PatientService` business logic, helper extractions, and unit tests.
  5. `feature/UC5-jwt` — `JwtService`, `JwtAuthenticationFilter`, `SecurityConfig`, `AuthService`, and security/auth unit tests.
  6. `feature/UC6-controller` — `AuthController`, `PatientController`, and controller unit tests.
  7. `feature/e2e-verification-fixes` — DTO constructor parameter-name alignment for Jackson 3 deserialization discovered during live HTTP verification.
  8. `feature/documentation` — `MIGRATION_NOTES.md` and completely rewritten `README.md`.

---

## 3. Folder Structure Preservation

Every source, resource, wrapper, and test directory matches the upstream layout identically:

- Root files: `.gitattributes`, `.gitignore`, `mvnw`, `mvnw.cmd`, `pom.xml`, plus `.env.example`, `README.md`, and `MIGRATION_NOTES.md`.
- Wrapper directory: `.mvn/wrapper/maven-wrapper.properties`.
- Application packages under `src/main/java/com/example/hms/`: `config/`, `controller/`, `dto/`, `entity/`, `repository/`, `service/`.
- Configuration directory: `src/main/resources/application.properties`.
- Mirror test packages under `src/test/java/com/example/hms/`: `config/`, `controller/`, `dto/`, `entity/`, `repository/`, `service/`.

---

## 4. Method & Variable Renaming Summary

All internal method names and local variables were refactored for clarity and domain intent while preserving Spring framework overrides (`doFilterInternal`), Spring Data JPA derived query method names (`findByEmail`, `existsByEmail`), and public JSON/REST API contracts.

### Service Layer

| Class | Original Name | Refactored Name | Rationale |
|---|---|---|---|
| `AuthService` | `registerUser` | `registerAccount` | Distinguishes user account persistence clearly |
| `AuthService` | `loginUser` | `authenticateUser` | Reflects credential validation and token issuance |
| `AuthService` | `request` / `user` / `token` | `registrationRequest`, `loginRequest`, `newUser`, `registeredUser`, `accessToken` | Eliminates generic local variable names |
| `PatientService` | `addPatient` | `createPatientRecord` | Consistent CRUD verb alignment |
| `PatientService` | `getAllPatients` | `fetchAllPatientRecords` | Clear read-collection semantics |
| `PatientService` | `getPatientById` | `fetchPatientRecordById` | Clear single-record lookup semantics |
| `PatientService` | `updatePatient` | `updatePatientRecord` | Explicit domain target |
| `PatientService` | `deletePatient` | `removePatientRecord` | Explicit deletion semantics |
| `PatientService` | `convertToEntity` / `convertToDto` | `mapDtoToEntity` / `mapEntityToDto` | Standard mapper naming |
| `PatientService` | *(inline duplicated lookups)* | `findPatientOrThrow`, `applyPatientFields` | Eliminates duplicated `findById` and field-copy blocks |

### Security & JWT Layer

| Class | Original Name | Refactored Name | Rationale |
|---|---|---|---|
| `JwtService` | `secret` / `expiration` | `encodedSecretKey` / `tokenValidityMillis` | Clarifies Base64 encoding and millisecond unit |
| `JwtService` | `getSigningKey` | `buildSigningKey` | Reflects key construction from decoded bytes |
| `JwtService` | `generateToken` | `issueAccessToken` | Explicit access-token lifecycle verb |
| `JwtService` | `extractUsername` | `extractSubjectEmail` | Reflects actual claim stored (`email`, not username) |
| `JwtService` | `extractAllClaims` | `parseSignedClaims` | Emphasizes cryptographic signature verification |
| `JwtService` | `isTokenValid` | `validateAccessToken` | Descriptive validation method name |
| `JwtAuthenticationFilter` | `authHeader`, `token`, `email` | `authorizationHeader`, `bearerToken`, `jwtToken`, `userEmail` | Removes abbreviations and clarifies token stage |
| `JwtAuthenticationFilter` | *(monolithic `doFilterInternal`)* | `extractBearerToken`, `authenticateFromToken` | Reduces nesting via early returns |
| `SecurityConfig` | `http`, `csrf`, `auth`, `session` | `httpSecurity`, `csrfConfigurer`, `authorizationRules`, `sessionConfigurer` | Removes short lambda parameter abbreviations |

### Controller Layer

| Class | Original Name | Refactored Name | Rationale |
|---|---|---|---|
| `AuthController` | `registerUser` / `loginUser` | `handleUserRegistration` / `handleUserLogin` | Clarifies HTTP handler role |
| `PatientController` | `addPatient`, `getAllPatients`, `getPatientById`, `updatePatient`, `deletePatient` | `createPatient`, `listAllPatients`, `retrievePatientById`, `modifyPatient`, `deletePatientRecord` | Expressive endpoint handler names with explicit `@PathVariable("id")` |

---

## 5. Code Refactoring & Quality Improvements

1. **Eliminated Duplicate Logic in `PatientService`**:
   - Consolidated three repeated `patientRepository.findById(...).orElseThrow(...)` lookups into `findPatientOrThrow(Long patientId)`.
   - Consolidated duplicated field assignment between `createPatientRecord` and `updatePatientRecord` into `applyPatientFields(Patient, PatientDto)`.
2. **Single-Pass JWT Validation in `JwtService`**:
   - Previously `isTokenValid` parsed and verified the JWT signature twice (once inside `extractUsername` and once inside `extractAllClaims`). `validateAccessToken` now parses claims once via `parseSignedClaims`, checking both subject equality and expiration timestamp.
3. **Flattened Filter Control Flow in `JwtAuthenticationFilter`**:
   - Extracted `extractBearerToken` and `authenticateFromToken`, replaced magic `substring(7)` with `BEARER_PREFIX.length()`, and replaced deep nested `if` blocks with guard clauses.
4. **Comment & Javadoc Overhaul**:
   - Replaced trivial comments (`// Store the patient's name`) with concise Javadocs on classes and public methods plus inline comments explaining *why* decisions exist (e.g., `EnumType.STRING` schema stability, disabling CSRF for Bearer-token statelessness, assigning `Role.USER` on registration to prevent privilege escalation).

---

## 6. Bugs Fixed During Migration

1. **Duplicate Maven Dependency (`pom.xml`)**:
   - The upstream `pom.xml` declared `org.springframework.boot:spring-boot-starter-data-jpa-test` twice, causing Maven 3.10.0 to fail immediately with `ProjectBuildingException`. Removed the duplicate entry.
2. **Hardcoded Database Password (`application.properties`)**:
   - Upstream `application.properties` contained `spring.datasource.password=root`. Replaced with environment-variable placeholders (`${DB_URL:...}`, `${DB_USERNAME:...}`, `${DB_PASSWORD:}`) and added `.env.example` + `.env` ignore rules in `.gitignore`.
3. **Jackson 3 Creator Parameter Binding on DTOs**:
   - During live HTTP testing under Spring Boot 4.1.2 (which compiles with `-parameters` and uses Jackson 3), having multi-argument DTO constructor parameter names differ from JSON property keys caused `POST /api/patients` to fail with `HttpMessageNotReadableException: Cannot map null into type int`. Aligned constructor/setter parameter names on `AuthRequest`, `AuthResponse`, and `PatientDto` with their JSON property keys.
4. **Explicit `@Repository` & `@PathVariable("id")` Annotations**:
   - Added `@Repository` to `UserRepository` for consistency with `PatientRepository`, and added explicit `"id"` names to `@PathVariable("id")` in `PatientController`.
5. **Self-Contained Test Database Configuration**:
   - Added `com.h2database:h2` (`<scope>test</scope>`) and Surefire `<systemPropertyVariables>` (`jdbc:h2:mem:hospital_test_db;MODE=MySQL`) in `pom.xml` so `@SpringBootTest` integration tests run reliably in isolated environments without requiring local MySQL credentials.

---

## 7. Personalization & Privacy Review

- Replaced upstream author tags (`Utakarsh` / `Utakarsh Jain`) with **Deepanwitha** across class Javadocs and `pom.xml` developer metadata.
- Removed upstream personal names/emails (`"Utakarsh Jain"`, `"utakarsh@example.com"`, `"utakarsh@gmail.com"`) from `AuthRequestTest` and `UserTest` fixtures.
- Verified zero personal credentials, API keys, or local file paths remain in committed files.

---

## 8. Verification Summary

- **Maven Clean Package & Full Test Suite** (`./mvnw.cmd clean package -o`):
  - **87 / 87 tests passed** across all 17 test classes (0 failures, 0 errors, 0 skipped).
  - Repackaged executable JAR built at `target/hospital-management-system-0.0.1-SNAPSHOT.jar`.
- **Live End-to-End HTTP Verification** (`./mvnw.cmd spring-boot:test-run` on port `18080`):
  - Unauthenticated `GET /api/patients` -> `403 Forbidden`.
  - `POST /api/auth/register` -> `201 Created` (`User registered successfully`).
  - `POST /api/auth/login` -> `200 OK` (returned signed JWT).
  - Authenticated `POST /api/patients` -> `201 Created`.
  - Authenticated `GET /api/patients` -> `200 OK`.
  - Authenticated `GET /api/patients/1` -> `200 OK`.
  - Authenticated `PUT /api/patients/1` -> `200 OK`.
  - Authenticated `DELETE /api/patients/1` -> `200 OK` (`Patient deleted successfully`).
