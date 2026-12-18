# Coding Standards

Applies to every file in this repository, human- or AI-written.

## Naming & structure

- Packages: lowercase, one word per layer — `com.framework.config`, `com.framework.driver`, `com.framework.pages`, `com.framework.reports`, `com.framework.utils`; test side: `com.framework.base`, `com.framework.listeners`, `com.framework.tests`.
- Classes: PascalCase. Page classes end in `Page` (`LoginPage`), tests end in `Test` (`LoginTest`), listeners end in `Listener`, utilities end in `Util`.
- Test methods: `<behaviour><ExpectedResult>` in camelCase — `validLoginShowsSecureArea`.
- Page methods: named as user intent, not as UI mechanics — `loginAs`, `getFlashMessage`, never `clickButton1`.
- Locators: `private static final By` fields at the top of the page class, UPPER_SNAKE names (`USERNAME_FIELD`).
- One page class per screen/meaningful component; one test class per feature area.

## Code quality rules

- Java 17 features are welcome (records, switch expressions, pattern matching) where they reduce noise.
- **Javadoc on every public or protected framework-core member**: what it does, parameters, return, and failure mode. Test methods use `@Test(description = ...)`.
- No magic values: base URLs, timeouts, browsers, and credentials come from `ConfigReader` (system property override first). Strings compared against UI output live in the test, next to the assertion.
- Framework logs via SLF4J; do not print stack traces to stdout.
- Exceptions: fail fast in the core (`ConfigReader`, `DriverFactory`); convert to report warnings only in the listener, where the original failure must survive.
- Waits: explicit waits only (`WebDriverWait` in `BasePage`), timeout from `explicitWait` config. Implicit wait is forced to 0.

## Anti-patterns (do not do)

- **No hardcoded credentials, URLs, or browser names in code or tests** — config or system properties only.
- **No `Thread.sleep()`** anywhere, including tests.
- **No assertions inside page objects** — pages report state, tests assert.
- **No static/shared `WebDriver`** — all access goes through `DriverFactory`'s ThreadLocal.
- **No `driver.findElement` in tests** — element access belongs in page objects.
- **No swallowing exceptions** — no empty catch blocks; a caught exception must be rethrown, reported, or explicitly documented as best-effort.
- **No TestNG imports in `src/main`** — the core stays runner-agnostic.
- **No page-to-page calls** — tests orchestrate pages, never the reverse.
- **No duplicating shared logic** — waits, screenshots, reporting already live in `BasePage`, `ScreenshotUtil`, `ExtentManager`; extend those instead.
- **No `catch (Exception e) {}` around element interactions** to "make tests pass".

## Tooling configs

- Formatting: 4-space indent, UTF-8, standard Java conventions; keep diffs minimal and files focused.
- Build gates: `mvn clean test` must pass before merge; CI (`.github/workflows/ci-tests.yml`) runs it headless on every push and PR.
- Recommended local checks: `mvn -q test-compile` for fast feedback; add Checkstyle/SpotBugs via `maven-enforcer-plugin` when the team standardises on a ruleset.
