# Rules for Spring Boot & Java Development

## 1. 🏛️ Project Foundation & Structure

* **Java Version:** Standardize on a current **Java LTS (Long-Term Support) version** (e.g., 17, 21+).
* **Build Tool:** Use **Maven** or **Gradle**. All dependencies **must** be managed through `pom.xml` or `build.gradle.kts`.
* **Spring Boot Version:** Use the latest stable version of Spring Boot. Manage this via the `spring-boot-starter-parent` POM or the Spring Boot Gradle plugin.
* **Main Class:** The main application class (annotated with `@SpringBootApplication`) **must** be in a root package (e.g., `com.example.myapp`).
* **Package Structure:** **Package by Feature**, not by layer. This is critical for modularity.

    * **⛔ Bad (By Layer):**
        ```
        com.example.myapp
        ├── controller
        │   ├── UserController.java
        │   └── OrderController.java
        ├── service
        │   ├── UserService.java
        │   └── OrderService.java
        └── repository
            ├── UserRepository.java
            └── OrderRepository.java
        ```

    * **✅ Good (By Feature):**
        ```
        com.example.myapp
        ├── user
        │   ├── UserController.java
        │   ├── UserService.java
        │   ├── UserRepository.java
        │   └── User.java
        └── order
            ├── OrderController.java
            ├── OrderService.java
            ├── OrderRepository.java
            └── Order.java
        ```

## 2. 💉 Dependency Injection (DI)

* **Constructor Injection:** **Always** use constructor-based injection for mandatory dependencies.
* **Immutability:** Mark injected fields as `final`. This ensures they are initialized at construction and cannot be changed.
* **No Field Injection:** **Do not** use `@Autowired` on fields. It makes testing difficult and hides dependencies.
* **Lombok:** Use `@RequiredArgsConstructor` (from Lombok) on the class as a clean alternative to writing the constructor manually.

    * **⛔ Bad (Field Injection):**
        ```java
        @Service
        public class MyService {
            @Autowired
            private UserRepository userRepository; // Hard to test, mutable
        }
        ```

    * **✅ Good (Constructor Injection):**
        ```java
        @Service
        public class MyService {
            private final UserRepository userRepository;

            // Constructor (or use @RequiredArgsConstructor)
            public MyService(UserRepository userRepository) {
                this.userRepository = userRepository;
            }
        }
        ```

## 3. ⚙️ Configuration & Properties

* **No Hardcoding:** **Never** hardcode values (API keys, DB URLs, ports).
* **Externalize Configuration:** Use `application.yml` (preferred for hierarchy) or `application.properties`.
* **Type-Safe Properties:** Use `@ConfigurationProperties` classes (often with Java `record`) to bind properties to type-safe objects.
* **Profiles:** Use Spring Profiles (`application-{profile}.yml`) to manage environment-specific configurations (e.g., `dev`, `staging`, `prod`).

    * **✅ Good (Type-Safe):**
        ```java
        // In application.yml
        app:
          api:
            url: "[https://api.example.com](https://api.example.com)"
            key: "secret-key-from-env"

        // In Java
        @ConfigurationProperties(prefix = "app.api")
        public record ApiConfig(String url, String key) {
        }
        ```

## 4. 層 Application Layers

#### Controller Layer (`@RestController`)
* **Purpose:** Handle HTTP requests, validate input, and delegate to the service layer.
* **Stateless:** Controllers **must** be stateless.
* **DTOs:** **Never** accept or return a JPA `@Entity` object. Always use Data Transfer Objects (DTOs) for request and response bodies. Java `record` is perfect for DTOs.
    * **Why?** This prevents security risks (exposing fields like `password`) and serialization errors (like lazy-loading exceptions).
* **Validation:** Use Java Bean Validation (`@Valid` annotation) on request DTOs.
* **Responses:** Return `ResponseEntity<>` to control the HTTP status code and body.

#### Service Layer (`@Service`)
* **Purpose:** Contain all business logic. This is the core of your application.
* **Transactional:** Apply `@Transactional` (from `org.springframework.transaction.annotation`) to methods that perform database write operations.
* **Entity Mapping:** This layer is responsible for mapping between DTOs (from the controller) and Entities (for the repository).

#### Repository Layer (`@Repository`)
* **Purpose:** Data access only.
* **Spring Data JPA:** Extend `JpaRepository` (e.g., `public interface UserRepository extends JpaRepository<User, Long>`).
* **No Business Logic:** Repositories **must not** contain business logic.
* **`Optional<T>`:** Use `Optional<T>` for methods that may not find a result (e.g., `findById`).

## 5. 🚨 Exception Handling

* **Global Handling:** **Do not** use `try-catch` blocks in controllers.
* **`@RestControllerAdvice`:** Create a central exception handler class annotated with `@RestControllerAdvice`.
* **`@ExceptionHandler`:** Use `@ExceptionHandler(ExceptionType.class)` methods within the advice class to handle specific exceptions (e.g., `ResourceNotFoundException`).
* **Error Response:** Return a standardized JSON error response (e.g., `{ "timestamp": "...", "status": 404, "message": "User not found" }`).

## 6. 🧪 Testing

* **Test Pyramid:** Follow the test pyramid (many unit, some integration, few E2E).
* **Unit Tests:**
    * **Scope:** Test a single class (e.g., a `Service`) in isolation.
    * **Tools:** Use **JUnit 5** and **Mockito**.
    * **Action:** Mock all dependencies (e.g., the `UserRepository`).
* **Integration "Slice" Tests:**
    * **Scope:** Test a single "slice" of the application with a partial Spring context.
    * **`@WebMvcTest`:** For testing the `Controller` layer. Mocks the `Service` layer.
    * **`@DataJpaTest`:** For testing the `Repository` layer. Uses an in-memory database (like H2).
* **Full Integration Tests:**
    * **Scope:** Tests the entire application flow (`@SpringBootTest`).
    * **Use Sparingly:** These are slow. Use them for critical "happy path" workflows.

## 7. 📜 Logging

* **Framework:** Use **SLF4J** (provided by default in `spring-boot-starter-logging`).
* **Get Logger:** `private static final Logger logger = LoggerFactory.getLogger(MyClass.class);`
* **Parameterized Logging:** **Always** use parameterized logging for performance.

    * **⛔ Bad (Concatenation):**
      `logger.debug("Processing user " + user.getId());` *(String is built even if DEBUG is off)*

    * **✅ Good (Parameter):**
      `logger.debug("Processing user {}", user.getId());` *(String is built only if DEBUG is on)*

* **Log Levels:** Use appropriate levels (ERROR, WARN, INFO, DEBUG). Do not use `System.out.println()`.