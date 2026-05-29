# sdet-portfolio

A small Java project I keep around as my SDET portfolio.

It contains:

- a Spring Boot REST API used as the system under test,
- a Gatling performance suite written against it,
- an Appium mobile suite,
- GitHub Actions wiring with an Allure report published to GitHub Pages.

[![CI](https://github.com/a-piatrou/sdet-portfolio/actions/workflows/ci.yml/badge.svg)](https://github.com/a-piatrou/sdet-portfolio/actions/workflows/ci.yml)
[![Performance](https://github.com/a-piatrou/sdet-portfolio/actions/workflows/performance.yml/badge.svg)](https://github.com/a-piatrou/sdet-portfolio/actions/workflows/performance.yml)
[![Allure](https://img.shields.io/badge/Allure-report-blueviolet)](https://a-piatrou.github.io/sdet-portfolio/)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)

## Layout

```
sut-library-api/       Spring Boot 3 service (the SUT)
performance-tests/     Gatling 3.13 (Java DSL): smoke / load / stress / soak
mobile-tests/          Appium 2 + JUnit 5 + Allure
docs/                  architecture, test strategy
.github/workflows/     ci, performance, allure-report
```

## Stack

Java 21, Maven, Spring Boot 3.4, JUnit 5, REST Assured, Gatling 3.13 (Java DSL),
Appium 2, Allure, GitHub Actions.

## Running locally

### The API

```
mvn -pl sut-library-api spring-boot:run
```

Swagger UI: `http://localhost:8080/swagger-ui.html`.
H2 console: `http://localhost:8080/h2-console`.

Or via Docker:

```
docker compose up --build library-api
```

### Performance

```
mvn -pl performance-tests -Pperf gatling:test \
  -Dgatling.simulationClass=io.github.andreipiatrou.perf.simulations.SmokeSimulation
```

Four simulations live under that package: `SmokeSimulation`, `LoadSimulation`,
`StressSimulation`, `SoakSimulation`. They share their scenarios via `Scenarios` and
read all knobs (`perf.users`, `perf.duration`, `perf.baseUrl`, `perf.p95MaxMs`, …) from
`Configuration`.

Reports end up in `performance-tests/target/gatling/<simulation>-<timestamp>/index.html`.

### Mobile

You need a running Appium 2 server and an Android emulator. The sample target is the
ApiDemos APK from the [Appium sample apps](https://github.com/appium/appium/tree/master/sample-code/apps).

```
appium &
mvn -pl mobile-tests -Pmobile test \
  -Dmobile.platform=android \
  -Dmobile.appPath=/abs/path/to/ApiDemos-debug.apk
```

Allure report (after the run):

```
mvn -pl mobile-tests allure:report
open mobile-tests/target/site/allure-maven-plugin/index.html
```

## CI

Three workflows under `.github/workflows`:

- `ci.yml`: `mvn verify` on every push and PR; uploads Allure results as an artifact.
- `performance.yml`: builds the API, starts it, runs a Gatling simulation against it,
  uploads the HTML report. Defaults to smoke; `workflow_dispatch` lets you pick another
  simulation and override the knobs. A nightly cron re-runs smoke.
- `allure-report.yml`: fires after CI succeeds, merges results into `gh-pages` with
  Allure history (last 20 runs kept).

For Pages to work the first time, set **Settings → Pages → Source: `gh-pages` branch**
after the first deploy completes.

## Docs

- [`docs/architecture.md`](docs/architecture.md): module layout and what the SUT exposes.
- [`docs/test-strategy.md`](docs/test-strategy.md): what's covered at which layer.

## License

[Apache 2.0](LICENSE).
