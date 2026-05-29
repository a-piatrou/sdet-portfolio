# Architecture

Three Maven modules under a single parent:

```
sdet-portfolio-parent (pom)
 ├── sut-library-api      Spring Boot 3 service (SUT)
 ├── performance-tests    Gatling 3.13 (Java DSL)
 └── mobile-tests         Appium 2 + JUnit 5 + Allure
```

The SUT, perf suite, and mobile suite live in the same repo because they all move with
the API contract. CI builds them together and decides which suites to run.

## SUT: Library API

Java 21, Spring Boot 3.4, Spring Web, Spring Data JPA, Bean Validation, H2 in-memory,
springdoc-openapi for the Swagger UI.

Domain:

- `Book`: has `totalCopies` and `availableCopies`, plus a JPA `@Version` so concurrent
  borrows surface optimistic-lock retries instead of double-spending copies.
- `Member`: name + unique email.
- `Loan`: `bookId`, `memberId`, `borrowedAt`, `dueDate`, `returnedAt`. Defaults to a
  14-day loan period.

Endpoints:

- `GET /api/v1/books`, `GET /api/v1/books/{id}`, `POST`, `PUT`, `DELETE`
- `GET /api/v1/members`, `GET /api/v1/members/{id}`, `POST`
- `POST /api/v1/loans`, `POST /api/v1/loans/{id}/return`, `GET /api/v1/loans?activeOnly=`

Error contract:

```json
{
  "timestamp": "...",
  "status": 409,
  "error": "Conflict",
  "message": "...",
  "violations": [{ "field": "isbn", "message": "..." }]
}
```

`GlobalExceptionHandler` maps `NotFoundException` to 404, `ConflictException` to 409,
and Bean Validation failures to 400 with `violations`.

## Performance: Gatling

Java DSL, four simulations:

- `SmokeSimulation`: one user, sanity check.
- `LoadSimulation`: ramp to N users, hold steady for D seconds.
- `StressSimulation`: increment arrival rate in steps to find the knee.
- `SoakSimulation`: sustained moderate rate for at least 5 min to surface leaks.

The business journey (`Scenarios.readHeavyBrowse`) is the same across all four shapes,
so runs are comparable.

All knobs go through `config.Configuration` (system properties: `perf.users`,
`perf.duration`, `perf.ramp`, `perf.p95MaxMs`, `perf.maxErrorPercent`). The CI workflow
surfaces them as `workflow_dispatch` inputs.

SLO assertions in `LoadSimulation`:

- p95 response time below `perf.p95MaxMs` (default 500 ms).
- Error rate below `perf.maxErrorPercent` (default 1%).

## Mobile: Appium

Appium 2, Java Client 9, JUnit 5, AssertJ, Allure JUnit 5 integration.

- Typed Options API (`UiAutomator2Options` / `XCUITestOptions`), no string-typed
  `DesiredCapabilities`.
- Page Object Model. `BasePage` enforces explicit waits, so tests never call
  `findElement(...).click()` directly.
- `BaseTest` owns the driver lifecycle (one driver per test) and attaches a screenshot
  to Allure on failure via a JUnit 5 `TestWatcher`.

The sample target is Google's ApiDemos APK, which exercises navigation, lists, and
gestures.

## CI / CD

- `ci.yml`: `mvn verify` on push and PR. Uploads `allure-results` from the SUT.
- `performance.yml`: builds the API JAR, starts it, waits for `/actuator/health`,
  runs a Gatling simulation, uploads the report.
- `allure-report.yml`: `workflow_run` after CI. Downloads `allure-results`, merges
  history from `gh-pages`, redeploys.
