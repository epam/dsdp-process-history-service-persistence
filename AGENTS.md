# AGENTS.md

Guidance for agentic coding agents operating in this repository.

## Project Overview

**`process-history-service-persistence`** is a Java 21 / Spring Boot 4.1.x microservice that consumes
Kafka events from Camunda BPM and persists process/task history to PostgreSQL. It is part of the
EPAM Digital Data Platform (DIIA) ecosystem.

**Stack:** Java 21, Spring Boot 4.1.x, Spring Data JPA, Spring Kafka, MapStruct, Lombok, Micrometer
Tracing (OpenTelemetry), Feign, Kubernetes/Helm deployment, Jenkins CI.

---

## Build & Run Commands

All commands require Maven 3.9+ and Java 21 on `PATH`.

```bash
# Compile
mvn compile

# Run all tests (unit + integration)
mvn test

# Run only unit tests (src/test/java — *Test.java)
mvn test -Dtest="*Test"

# Run only integration tests (src/it/java — *IT.java)
mvn test -Dtest="*IT"

# Run a single test class
mvn test -Dtest="ProcessServiceTest"

# Run a single test method
mvn test -Dtest="ProcessServiceTest#shouldCreateProcess"

# Package (skip tests)
mvn package -DskipTests

# Full build with SBOM generation
mvn package

# Local dev (Docker Compose): Postgres + Kafka + Keycloak + app
docker-compose up
```

Integration tests use embedded Kafka (`@EmbeddedKafka`) and embedded PostgreSQL (Zonky provider).
They require no external services and run in the same Maven test phase as unit tests.

---

## Architecture

```
Kafka Topic
  → @KafkaListener (listener/)
  → Service (service/)
  → MapStruct Mapper (mapper/)
  → JPA Repository (repository/) → PostgreSQL
  + External Context via Feign (service/ProcessStepStateService)
  + Audit events via AOP (audit/)
```

### Key packages

| Package | Purpose |
|---|---|
| `listener/` | Kafka consumers; perform upsert (check-then-create/update) |
| `service/` | Business logic; annotated `@AuditableService` for AOP audit |
| `mapper/` | MapStruct mappers; `toEntity()` + `updateEntity(@MappingTarget)` |
| `repository/` | Spring Data JPA repositories + JPA entities |
| `audit/` | AOP aspect, Kafka audit processor, custom `@AuditableService` annotation |
| `config/` | Spring `@Configuration` classes; conditional bean registration |
| `exception/` | Custom exceptions (`NotFoundException`) |

---

## Code Style Guidelines

### Language & Formatting

- **Java 21** features in active use: `var` for local variables, records are not used yet.
- Use `var` for local variable declarations when the type is obvious from the right-hand side.
- Every source file must start with the Apache 2.0 license header (copy from any existing file).
- Line length: follow standard Java conventions (~120 chars). No enforced formatter config;
  match the style of surrounding code.

### Imports

- No wildcard imports (e.g., no `import java.util.*`).
- Static imports are allowed only for test assertions and Mockito:
  ```java
  import static org.assertj.core.api.Assertions.assertThat;
  import static org.mockito.Mockito.verify;
  import static org.mockito.Mockito.when;
  ```

### Naming Conventions

| Element | Convention | Example |
|---|---|---|
| Classes / Interfaces | PascalCase | `HistoryProcessListener`, `HistoryProcessMapper` |
| Methods / Fields | camelCase | `updateStepsState`, `processService` |
| Constants | UPPER_SNAKE_CASE | `TABLE_NAME`, `MDC_TRACE_ID_HEADER` |
| Packages | lowercase dotted | `com.epam.digital.data.platform.bphistory.persistence` |
| DB tables / columns | snake_case | `bpm_history_process`, `process_instance_id` |
| Unit test classes | `<Subject>Test` | `ProcessServiceTest` |
| Integration test classes | `<Subject>IT` | `HistoryTaskListenerIT` |

### Dependency Injection

- **Constructor injection only** — never `@Autowired` on fields.
- Use Lombok `@RequiredArgsConstructor` on `@Service`/`@Component` classes with `final` fields.
- Use `@Autowired(required = false)` in the constructor parameter for truly optional beans.
- Use `@ConditionalOnProperty` to guard beans that require external config (e.g., Keycloak URL).

```java
@Service
@RequiredArgsConstructor
public class ProcessService {
  private final HistoryProcessRepository repository;
  private final HistoryProcessMapper mapper;
}
```

### Logging

- Use SLF4J `Logger` as an **instance** field (not static):
  ```java
  private final Logger log = LoggerFactory.getLogger(HistoryProcessListener.class);
  ```
- Use parameterized messages: `log.info("Save process with id: {}", id)`
- Log the full exception on errors: `log.error("Failed: {}", e.getMessage(), e)`

### Error Handling

- Throw `NotFoundException` (extends `RuntimeException`) when an expected entity is missing:
  ```java
  var entity = repository.findById(id)
      .orElseThrow(() -> new NotFoundException("No process found with id: " + id));
  ```
- In Kafka listeners, wrap calls to optional/external services in try-catch and log the error —
  external service failures must not abort the core persistence flow:
  ```java
  try {
    processStepStateService.updateStepsState(...);
  } catch (Exception e) {
    log.error("Failed to update step states: {}", e.getMessage(), e);
  }
  ```

### JPA Entities

- Annotate with `@Data` (Lombok), `@Entity`, `@Table(name = TABLE_NAME)`.
- Declare `TABLE_NAME` as a `public static final String` constant.
- Use `String` as the `@Id` type (IDs originate from Camunda, no auto-generation).
- Use `@NotNull` (Jakarta Validation) for required fields.
- Omit `@Column` — rely on JPA's implicit camelCase → snake_case naming strategy.

```java
@Data
@Entity
@Table(name = BpmHistoryProcess.TABLE_NAME)
public class BpmHistoryProcess {
  public static final String TABLE_NAME = "bpm_history_process";
  @Id @NotNull private String processInstanceId;
  private LocalDateTime startTime;
}
```

### MapStruct Mappers

- Interface annotated `@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)`.
- Provide two mapping methods:
  - `Entity toEntity(Source source)` — create from scratch
  - `Entity updateEntity(Source source, @MappingTarget Entity target)` — partial update
- For partial updates, add `@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)`.

### Upsert Pattern

Listeners always perform an explicit check before deciding to create or update:

```java
if (service.isExist(event.getId())) {
  service.update(event);
} else {
  service.create(event);
}
```

### Auditing

- Annotate service methods that must be audited with `@AuditableService(Operation.X)`.
- The `AuditAspect` intercepts these and publishes BEFORE/AFTER Kafka audit events automatically.
- Do not add audit logic manually inside service methods.

---

## Testing Conventions

### Unit Tests (`src/test/java/`, `*Test.java`)

- Use `@ExtendWith(MockitoExtension.class)` for pure unit tests.
- Use `@SpringBootTest(classes = SubjectClass.class)` + `@Import(TestBeansConfig.class)` when
  Spring AOP (e.g., audit aspect) must be active.
- Mock dependencies with `@Mock` (Mockito extension) or `@MockitoBean` (Spring context).
- Use `@Captor ArgumentCaptor<T>` to verify arguments passed to mocks.
- Instantiate the subject manually in `@BeforeEach` when using `MockitoExtension`:
  ```java
  @BeforeEach
  void setup() {
    listener = new HistoryTaskListener(service);
  }
  ```

### Integration Tests (`src/it/java/`, `*IT.java`)

- Extend `BaseKafkaIT` which configures embedded Kafka and embedded PostgreSQL (Zonky).
- Use `@ActiveProfiles("test")` — the `application-test.yml` disables Kubernetes config and sets
  `ddl-auto: update`.
- Use Awaitility for async Kafka assertions:
  ```java
  await().atMost(Durations.TEN_SECONDS).untilAsserted(() -> {
    assertThat(repository.findById(id)).isPresent();
  });
  ```
- Send test Kafka messages with `KafkaTemplate<String, Object>`.

### Test Configuration (`TestBeansConfig`)

- `@TestConfiguration` class that exposes MapStruct mapper instances via `Mappers.getMapper()` and
  provides an `JsonMapper` bean. Import it with `@Import(TestBeansConfig.class)` as needed.

### Assertions

- Prefer AssertJ (`assertThat(...).isEqualTo(...)`) over JUnit's `assertEquals`.
- Use `ArgumentCaptor` rather than `verify(..., times(1)).method(expected)` when the argument
  content matters.

---

## CI/CD

- **CI system:** Jenkins via EDP shared libraries (`edp-library-stages`, `edp-library-pipelines`).
  - `build.groovy` → `Build()`
  - `code-review.groovy` → `CodeReview()`
  - `create-release.groovy` → `CreateRelease()`
- **Container:** Multi-stage Dockerfile on Amazon Corretto 21, runs as non-root UID 1001.
- **Kubernetes:** Helm chart in `deploy-templates/`. Three init containers check DB, Kafka, and
  Kafka schema registry availability before the app starts.
- **SBOM:** CycloneDX BOM generated automatically at `compile` phase by `cyclonedx-maven-plugin`.

---

## Sonar Coverage Exclusions

The following packages are excluded from coverage reporting and do not require tests:

- `**/repository/entity/**` (JPA entities)
- `**/deserializer/**`
- `**/ProcessHistoryPersistenceApplication*` (main class)
