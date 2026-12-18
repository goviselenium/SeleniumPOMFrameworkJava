# Selenium POM Framework

Production-ready Selenium Page Object Model test automation framework built with **Java 17, Maven, Selenium 4, TestNG, and ExtentReports 5**. The sample suite exercises the login flow of the public demo site `the-internet.herokuapp.com`.

## Prerequisites

- JDK 17
- Maven 3.8+
- A locally installed browser: Chrome (default), Firefox, or Edge
- Internet access (the demo site and Selenium Manager driver downloads)

No WebDriver binaries need to be installed manually — Selenium 4's built-in Selenium Manager resolves them.

## Quick start

```bash
mvn clean test
```

This compiles the framework, runs every test in `testng.xml`, and writes:

- `test-output/ExtentReport.html` — interactive Spark HTML report
- `test-output/screenshots/` — PNG screenshots of failed tests

## Configuration

All values come from `src/test/resources/config.properties` and can be overridden per run with system properties:

```bash
mvn clean test -Dbrowser=firefox -Dheadless=true
mvn clean test -Denv=qa          # loads config-qa.properties overlay if present
```

| Key | Default | Meaning |
| --- | --- | --- |
| `baseUrl` | `https://the-internet.herokuapp.com` | Application under test root |
| `browser` | `chrome` | `chrome`, `firefox`, or `edge` |
| `headless` | `false` | Run without a visible window (CI uses `true`) |
| `explicitWait` | `10` | Explicit-wait timeout in seconds |
| `validUsername` / `validPassword` | demo values | Login credentials (override in CI) |

Credentials are never hardcoded in test code — they are read via `ConfigReader`, which checks system properties first, so CI can inject them:

```bash
mvn clean test -DvalidUsername=... -DvalidPassword=...
```

See [docs/CONFIG_AND_DATA.md](docs/CONFIG_AND_DATA.md) for the full environment and secrets strategy.

## Running, debugging, building

```bash
# Run the whole suite
mvn clean test

# Run one test class
mvn clean test -Dtest=LoginTest -Dsurefire.failIfNoSpecifiedTests=false

# Compile without running tests
mvn clean test-compile

# Debug a failing run: keep browser visible, slow down via a larger explicitWait
mvn clean test -Dheadless=false -DexplicitWait=20
```

Reports from a failed CI run are published as the `extent-report` artifact (see `.github/workflows/ci-tests.yml`).

## Documentation map

| Document | Contents |
| --- | --- |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Design rationale, folder map, end-to-end lifecycle |
| [CODING_STANDARDS.md](CODING_STANDARDS.md) | Naming, Javadoc, error handling, anti-patterns |
| [AGENTS.md](AGENTS.md) | Rulebook for AI sessions extending this framework |
| [docs/FRAMEWORK_REFERENCE.md](docs/FRAMEWORK_REFERENCE.md) | Function-by-function catalog |
| [docs/DEPENDENCIES_AND_HOOKS.md](docs/DEPENDENCIES_AND_HOOKS.md) | Dependencies, listeners, execution order |
| [docs/CONFIG_AND_DATA.md](docs/CONFIG_AND_DATA.md) | Environments, data, secrets |
| [docs/TEMPLATES.md](docs/TEMPLATES.md) | Golden examples for new pages and tests |
| [docs/adr/](docs/adr/) | Architecture decision records |
