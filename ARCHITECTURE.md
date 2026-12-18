# Architecture

## Pattern & paradigm choice

The framework uses the **Page Object Model (POM)** with a **layered package structure**, on a **synchronous, monolithic** execution model.

- **Why POM over alternatives:** Plain scripted tests duplicate locators and break on every UI change. Keyword-driven frameworks add an interpreter layer that Java already provides through methods and types. POM keeps one authoritative definition of each screen's elements and actions next to thin, readable tests — the standard trade-off for maintainable UI suites.
- **Why layered `main` vs `test`:** Framework infrastructure (config, driver, reporting, shared interactions) lives in `src/main/java/com/framework` and must not import TestNG; consumers (tests, listeners) live in `src/test/java`. This keeps the core reusable across runners and makes the dependency direction one-way: tests depend on pages, pages depend on the core.
- **Why synchronous:** WebDriver is inherently synchronous; the explicit-wait helpers in `BasePage` give deterministic behaviour without an async abstraction.
- **Parallelism:** TestNG runs `<test>` blocks in parallel with a per-thread `WebDriver` (ThreadLocal in `DriverFactory`), so concurrency is managed at the driver level rather than by extra tooling.

## Directory map

```text
SeleniumFrameworkJava/
├── pom.xml                              # Build + dependency wiring, surefire -> testng.xml
├── testng.xml                           # Suite definition, parallelism, listener registration
├── .github/workflows/ci-tests.yml       # CI: JDK 17, mvn clean test -Dheadless=true, report artifact
├── src/main/java/com/framework/
│   ├── config/ConfigReader.java         # Config resolution: system props > env overlay > base file
│   ├── driver/DriverFactory.java        # ThreadLocal WebDriver creation/teardown per browser
│   ├── pages/BasePage.java              # Shared explicit-wait element interactions
│   ├── pages/LoginPage.java             # Sample page: locators + intent-revealing methods
│   ├── reports/ExtentManager.java       # ExtentReports 5 singleton, Spark HTML output
│   └── utils/ScreenshotUtil.java        # Screenshot to file or base64 for report embedding
└── src/test/java/com/framework/
    ├── base/BaseTest.java               # @BeforeMethod/@AfterMethod driver lifecycle
    ├── listeners/TestListener.java      # TestNG -> ExtentReports wiring, failure screenshots
    └── tests/LoginTest.java             # Sample tests for the login flow
```

Entry points: `testng.xml` (suite), `BaseTest` (per-test lifecycle), `pom.xml` (build).

## Lifecycle & state flow

One test method, end to end:

1. **Suite start** — `testng.xml` is read by surefire; `TestListener` is registered; `ExtentManager.getReporter()` lazily creates the run report.
2. **`BaseTest.setUp()`** — `DriverFactory.initDriver()` reads `browser`/`headless` (system property first, then config), builds the browser, disables implicit waits, and stores the driver in a ThreadLocal.
3. **Test body** — page objects read `ConfigReader` values, use `BasePage` explicit waits for every interaction. No assertions happen inside pages.
4. **`TestListener`** — `onTestStart` creates the report node; `onTestSuccess`/`onTestFailure`/`onTestSkipped` log the outcome. On failure the still-open driver is captured as a base64 screenshot embedded in the report and saved to `test-output/screenshots/`.
5. **`BaseTest.tearDown()`** — `DriverFactory.quitDriver()` quits the browser and clears the ThreadLocal, even on failure.
6. **Suite finish** — `TestListener.onFinish` calls `ExtentManager.flush()`, writing `test-output/ExtentReport.html`.

State ownership summary:

| State | Owner | Lifetime |
| --- | --- | --- |
| Browser session | `DriverFactory` (ThreadLocal) | One test method |
| Configuration | `ConfigReader` (static, cached) | JVM |
| Report | `ExtentManager` (singleton) | One run |
| Report node | `TestListener` (ThreadLocal) | One test method |

## Error-handling model

- `ConfigReader` fails fast on missing required keys; missing overlay files are silently skipped by design.
- Page interactions rely on `WebDriverWait` timeouts: a timeout throws and the test fails with the locator in the stack trace — no catch-and-continue in the core.
- Screenshot persistence in the listener is best-effort: an `IOException` is logged into the report, never rethrown, so reporting cannot mask the original failure.
