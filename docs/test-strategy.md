# Test Strategy

## Layers and where they run

| Layer        | What it checks                                          | When                  |
|--------------|---------------------------------------------------------|-----------------------|
| Unit / slice | Controller and service logic in isolation               | every PR / push       |
| API E2E      | HTTP contract on the live SUT (REST Assured)            | every PR / push       |
| Performance  | SLOs under expected load (Gatling)                      | push to main + cron   |
| Mobile       | A handful of real client journeys (Appium)              | on demand             |

Slice and unit tests run on every push so feedback stays fast. Performance smoke runs
on every push to `main`. Load, stress, and soak run on a nightly schedule or
`workflow_dispatch`. Mobile runs on demand (the suite needs a real device or emulator).

## SLOs

| Metric                         | Threshold              | Enforced by                     |
|--------------------------------|------------------------|---------------------------------|
| p95 response time              | < 500 ms (load)        | `LoadSimulation` assertion      |
| Error rate                     | < 1% (load)            | `LoadSimulation` assertion      |
| Max response time              | < 2000 ms (smoke)      | `SmokeSimulation` assertion     |
| Error rate under stress        | < 5%                   | `StressSimulation` assertion    |
| Soak duration                  | >= 5 min               | `SoakSimulation`                |

Thresholds are configurable via `-Dperf.p95MaxMs=...` and `-Dperf.maxErrorPercent=...`.

## What's covered today, what isn't

Covered:

- CRUD and validation on the API.
- The borrow/return lifecycle (including the 409 path when copies are exhausted).
- Read-heavy load with realistic search + get-by-id mix.
- A couple of Android navigation tests on ApiDemos.

Not covered (yet):

- Contract tests against a real client (Pact). Would replace the mobile suite as the
  first line of defence on a contract change.
- A real persistence layer. H2 is fine for slice tests; production would be PostgreSQL
  via Testcontainers.
- Chaos / fault injection (latency, drops). Toxiproxy in front of the SUT during load
  is the natural next step.
- iOS coverage. The mobile module supports it via `XCUITestOptions` but I haven't
  written iOS-side tests.
