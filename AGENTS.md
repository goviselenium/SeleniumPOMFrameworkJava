# AGENTS.md — Rulebook for AI Sessions

Read this before generating or extending anything in this repository.

## Stack (non-negotiable)

Java 17, Maven, Selenium 4, TestNG, ExtentReports 5. Do not introduce additional automation libraries, JUnit, or alternative reporting tools without an ADR.

## Layout rules

- Framework core lives in `src/main/java/com/framework` (`config`, `driver`, `pages`, `reports`, `utils`); tests and listeners in `src/test/java/com/framework` (`base`, `listeners`, `tests`); resources in `src/test/resources`.
- **No TestNG imports in `src/main`.** Core classes never depend on the test runner.
- New pages go in `com.framework.pages` and extend `BasePage`. New tests go in `com.framework.tests` and extend `BaseTest`.

## Mandatory base classes and helpers — never reimplement

| Need | Use | Never |
| --- | --- | --- |
| WebDriver | `DriverFactory.initDriver()` / `getDriver()` | `new ChromeDriver()` in tests |
| Element interaction | `BasePage.click/type/getText/waitForVisible` | raw `findElement` in tests |
| Configuration | `ConfigReader.get(...)` | hardcoded values |
| Reporting | `ExtentManager` via `TestListener` | new report frameworks |
| Screenshots | `ScreenshotUtil` | ad-hoc `TakesScreenshot` calls |
| Test lifecycle | extend `BaseTest` | own `@BeforeMethod` driver setup |

## Conventions

- Locators: `private static final By` fields at the top of page classes.
- Tests assert; pages report state. No `Thread.sleep`, no assertions in pages, no assertions in main.
- Every public core member gets Javadoc. Every test gets `@Test(description = ...)`.
- Config keys: document new keys in `config.properties` (with a default) and in `docs/CONFIG_AND_DATA.md`.

## Verification commands

Run before declaring any change complete:

```bash
mvn clean test          # full suite + Extent report
mvn clean test -Dtest=LoginTest -Dsurefire.failIfNoSpecifiedTests=false   # fast single class
```

## Workflow for a new feature

1. Add locators and methods to a page object extending `BasePage`.
2. Add test methods to a class extending `BaseTest`, using `ConfigReader` values.
3. Add any new config key to `config.properties`.
4. Update `docs/FRAMEWORK_REFERENCE.md` (new class/method rows) and, if the change is architectural, add an ADR under `docs/adr/`.
5. Run `mvn clean test` and confirm the report is produced.
