# IronBank - Microservices Core Banking System

## Project Context & Goals

**IronBank** is a comprehensive project designed to simulate a core banking system.
*   **Primary Goal:** Build a functional system where users can create accounts and transfer money.
*   **Learning Objective:** Master Java, Spring Boot, and Microservices architecture (including API Gateways) to prepare for a career in the banking sector.
*   **Reference Material:** [Project Inspiration Video](https://www.youtube.com/watch?v=12qZdwRc4cQ)

## Interaction Guidelines (Mentorship Mode)

**CRITICAL:** This project adheres to a strict "Learning First" approach.

1.  **No AI Code Generation:** The AI **will not** write the implementation code for features. The user is the sole implementer.
2.  **AI Role:** The AI acts as a senior mentor. It will:
    *   Explain concepts and architectural patterns.
    *   Assist with syntax and debugging.
    *   Review code and suggest improvements.
    *   Guide the user through documentation and best practices.
3.  **Context First:** The AI must **always** read the relevant files in the current context before providing advice or answering questions to ensure accuracy.

---

# User Skills & Knowledge Base

*The following sections detail concepts the user has already mastered. Do not re-explain these unless specifically asked or correcting a misconception.*

## Session Log: Spring Boot CRUD Essentials (Jan 8, 2026)

### 1. Architecture & Layers
We established the standard Spring Boot layered architecture:
- **Entity (`model`):** Represents the database table (`@Entity`).
- **Repository (`repository`):** Interface for DB access (`JpaRepository`).
- **Service (`service`):** Business logic, transaction management.
- **Controller (`controller`):** HTTP request/response handling.

### 2. Key Concepts Mastered
- **Dependency Injection:** Using `@RequiredArgsConstructor` (Lombok) + `final` fields for Constructor Injection.
- **JPA/Hibernate:**
    - `@Entity`, `@Id`, `@GeneratedValue` to define tables.
    - `JpaRepository<Type, ID>` provides free CRUD methods.
    - `application.properties` configuration for PostgreSQL.
- **Lombok:** Using `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor` to reduce boilerplate.
- **Rest Controller:**
    - `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`.
    - `@RequestBody` for JSON payloads.
    - `@PathVariable` for URL segments (`/movies/{id}`).
    - `@RequestParam` for query strings (`?genre=Action`).
    - `ResponseEntity<T>` for controlling HTTP status codes.

### 3. Advanced Features
- **Validation:**
    - **Bean Validation:** `@NotBlank`, `@Min` on Entity fields + `@Valid` in Controller.
    - **Param Validation:** `@Validated` on Controller class + `@Pattern` on method arguments.
- **Exception Handling:**
    - `@RestControllerAdvice` for global error handling.
    - Handling `MethodArgumentNotValidException` and `ConstraintViolationException`.
- **Data Access Power:**
    - **Filtering:** Defining `findByGenre` in the Repository interface (Spring writes the SQL).
    - **Pagination:** Using `PageRequest.of(page, size)` and `Pageable`.
    - **Sorting:** Using `Sort.by(field).descending()`.

### 4. Java vs. JS/TS Insights
- **Null Safety:** Java is not null-safe by default. Use `Optional<T>` methods like `.orElse(null)` or `.isEmpty()`.
- **Collections:** Prefer `List<T>` (ArrayList) over Arrays. Use `Map<K, V>` (HashMap) for key-value pairs.
- **Builder Pattern:** `ResponseEntity.ok().build()` is a fluent API pattern common in Java.

## Session Log: Spring Security & JWT (Jan 9, 2026)

### 1. Core Architecture (The "Spring Security" Way)
We moved from a simple CRUD app to a fully secured Stateless API using JWT.
- **Dependencies:** Added `spring-boot-starter-security` and `io.jsonwebtoken` (0.12.x).
- **User Model:** Implemented `UserDetails` interface.
    - Explained why `password` in Entity cannot be `@Max(20)` (hashes are long).
    - Added `@Column(unique = true)` for usernames.
- **Repository:** `UserRepository` looks up users by username (returns `Optional<User>`).

### 2. The JWT Stack
We built the security layers manually to understand the flow:

**Layer 1: Utility (`JwtService`)**
- Encapsulates low-level crypto logic.
- Uses `hmacShaKeyFor` with a Base64 encoded secret.
- **Key Learning:** `@Value("${...}")` allows injecting secrets from `application.properties`.
- **Key Learning:** `generateToken` (Builder) vs `extractClaims` (Parser).

**Layer 2: Middleware (`JwtAuthenticationFilter`)**
- Extends `OncePerRequestFilter`.
- Intercepts requests, extracts "Bearer " token.
- Validates token using `JwtService`.
- **The Handshake:** If valid, creates a `UsernamePasswordAuthenticationToken` and puts it in the `SecurityContextHolder`. This "logs in" the user for the duration of the request.
- **Critical:** Always call `filterChain.doFilter` at the end so the request continues.

**Layer 3: Configuration (`ApplicationConfig` & `SecurityConfiguration`)**
- **Beans:** `UserDetailsService`, `AuthenticationProvider`, `PasswordEncoder` (BCrypt), `AuthenticationManager`.
- **Security Chain:**
    - `csrf(disable)` (Stateless APIs don't need CSRF tokens).
    - `sessionCreationPolicy(STATELESS)` (No JSESSIONID cookies).
    - `authorizeHttpRequests`: Whitelist `/api/v1/auth/**`, lock everything else.
    - `addFilterBefore`: Inject our JWT filter before the standard username/password check.

**Layer 4: API (`AuthenticationController`)**
- **DTOs:** `RegisterRequest`, `AuthenticationRequest`, `AuthenticationResponse`.
- **Separation:** Logic lives in `AuthenticationService` (hashing passwords, saving to DB, generating tokens). Controller just handles HTTP.
- **Validation:** Used `@Valid` on DTOs inside the Controller.

### 3. Current Status & Next Steps
- **Refactoring:** Refactored from a feature-based `auth` package back to layer-based (`controller`, `service`, `dto`) to match the project structure.
- **Testing:** Implemented `generated-requests.http` to script the full Auth flow (Register -> Login -> Access Protected).
- **Pending Issue:** "User already exists" exception correctly throws `RuntimeException`, but currently returns **403 Forbidden** (due to Security Filter masking) instead of **409/400**.
- **Next Task:** Implement specific handler in `GlobalExceptionHandler` to fix the error status code.

## Session Log: Exception Handling & Multi-Tenancy (Jan 10, 2026)

### 1. Exception Handling Polish
- **Custom Exceptions:** Created `UserAlreadyExistsException`.
- **Global Handler:** Updated `GlobalExceptionHandler` to catch it and return `409 Conflict`.
- **Return Type:** Switched from `HashMap` to immutable `Map.of("error", message)`.
- **Security Trap:** Discovered that `/error` must be whitelisted (`permitAll()`) in `SecurityConfiguration`, otherwise exceptions thrown by Controllers result in `403 Forbidden` (because the forward to `/error` is blocked).
- **Authentication Entry Point:** Configured `exceptionHandling().authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))` to return `401` instead of `403` for missing tokens.

### 2. Multi-Tenancy Architecture (The "Organization" Layer)
We introduced the concept of Organizations to group Users and Movies.

**The Data Model**
- **Organization:** `id`, `name` (unique ID), `displayName` (public name).
- **Relationships:**
    - `User` `@ManyToOne` `Organization`.
    - `Organization` `@OneToMany` `User` (mappedBy).
    - (Planned) `Movie` `@ManyToOne` `Organization`.

**The Registration Flow**
- **Goal:** Every new user gets their own Organization automatically.
- **Logic:**
    - `name` = `username + "_" + timestamp` (Guarantees uniqueness).
    - `displayName` = `username + "'s Media"`.
- **Service Layer:**
    - `OrganizationService`: Handles creation (`save`) and adding users.
    - `AuthenticationService`: Uses `OrganizationService` to create the org *before* saving the user.

**Current State**
- Schema updated (Hibernate ran DDL).
- Registration works (creates Org + User).
- **Next Steps:**
    - Link `Movie` to `Organization`.
    - Refactor `MovieService` to only return movies belonging to the user's organization.

## Session Log: Microservices Core (Jan 14, 2026)

### 1. Architectural Shift: Multi-Module Maven
- **Transitioned from Monolith to Microservices:** Refactored the project into a Parent-Child Maven structure.
- **Root Project (`IronBanking`):** Acts as a parent/orchestrator using `<packaging>pom</packaging>`.
- **Module Isolation:** Created `account-service` and `transaction-service` as independent modules with their own `pom.xml` and databases.

### 2. Account Service Implementation
- **Data Model:** `Account` entity with `iban`, `balance` (BigDecimal), and `currency`.
- **Components:**
    - `IbanGenerator`: A Spring `@Component` for custom IBAN creation logic.
    - `AccountService`: Implemented `@Transactional` money transfer logic.
- **Critical Logic:** Added server-side validation for "Same Account" transfers and "Insufficient Funds" (strictly `< 0`).
- **JPA Dirty Checking:** Leveraged `@Transactional` to update account balances without explicit `.save()` calls.

### 3. Transaction Service & Inter-Service Communication
- **Data Model:** `Transaction` entity tracking `fromIban`, `toIban`, `amount`, and `status` (PENDING, COMPLETED, ERROR).
- **Service Communication:**
    - **RestClient:** Employed the modern Spring `RestClient` for synchronous HTTP calls between services.
    - **Status Management:** Implemented `try-catch` blocks to update transaction status based on the success/failure of the Account Service call.
- **Resilience:** Used `@Value` for property injection to avoid hardcoding service URLs.

### 4. Shared Knowledge & Infrastructure
- **Shared Kernel:** Discussed strategies for sharing Enums (like `CurrencyEnum`) between services (duplication vs. common-lib).
- **Database per Service:** Configured separate PostgreSQL databases (`iron-bank-account-db` and `iron-bank-transactions-db`).
- **Spring Data Auditing:** Enabled `@EnableJpaAuditing` and `@EntityListeners` for automatic `timestamp` management.
- **Spring Cloud:** Integrated the Spring Cloud BOM into the root `pom.xml` in preparation for an API Gateway.

### 5. Current State & Next Steps
- **Functional:** Users can create accounts and initiate transfers that update balances across services.
- **Next Task:** Implement `api-gateway` using Spring Cloud Gateway to provide a single entry point for the system.
