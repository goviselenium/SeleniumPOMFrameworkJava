# Selenium POM Framework — Master Specification & AI Prompt

> Merged from `Framework.md` (framework scaffold prompt) and `Frameworktmp.md` (AI-Generated Framework Documentation Standard).
> Use this single document whenever generating, extending, or regenerating this framework with AI. It defines both the **working code** to scaffold and the **supporting documentation** that must accompany it so the reasoning, standards, and function-level behavior remain clear and reproducible.

---

## 1. Objective (Role & Scope)

You are a Principal SDET / Test Automation Architect. Scaffold a complete, production-ready Selenium Page Object Model (POM) test automation framework in this repository using **Java 17, Maven, Selenium 4, TestNG, and ExtentReports 5**.

In addition to the working code, generate the supporting documentation defined in Section 4 so the framework is self-explanatory and reproducible.

---

## 2. Code Architecture & Directory Structure

Create the following exact package and file layout:

```text
SeleniumFrameworkJava/
├── pom.xml
├── testng.xml
├── .gitignore
├── .github/workflows/ci-tests.yml        # CI: checkout, JDK 17, mvn clean test, publish Extent report
├── src/main/java/com/framework/
│   ├── config/ConfigReader.java          # Loads config.properties + env overrides
│   ├── driver/DriverFactory.java         # ThreadLocal WebDriver, browser selection, implicit/explicit wait policy
│   ├── pages/
│   │   ├── BasePage.java                 # Shared page interactions (waits, clicks, typing, JS helpers)
│   │   └── LoginPage.java                # Sample page object for the demo login flow
│   ├── reports/ExtentManager.java        # ExtentReports 5 singleton: spark report setup/flush
│   └── utils/
│       └── ScreenshotUtil.java           # Screenshot capture, returns path for embedding in reports
└── src/test/
    ├── java/com/framework/
    │   ├── base/BaseTest.java            # TestNG lifecycle: setUp/tearDown, driver init via DriverFactory
    │   ├── listeners/TestListener.java   # TestNG listener wired to ExtentReports: pass/fail/skip, screenshots on failure
    │   └── tests/LoginTest.java          # Sample TestNG test using LoginPage
    └── resources/
        └── config.properties             # baseUrl, browser, timeout, headless, env defaults
```

### Technical requirements

| Area | Requirement |
| --- | --- |
| Language / build | Java 17, Maven (`maven-surefire-plugin` wired to `testng.xml`) |
| Automation | Selenium 4 (WebDriverManager or Selenium Manager for drivers) |
| Test runner | TestNG with `testng.xml` suite definition |
| Reporting | ExtentReports 5 via `ExtentManager` + `TestListener`; screenshot on failure |
| Parallelism | ThreadLocal `WebDriver` in `DriverFactory` so suites are thread-safe |
| Config | Single `config.properties`; environment override via `-Denv=qa` and system properties |
| CI | GitHub Actions workflow running `mvn clean test` on push/PR, archiving the Extent report |

---

## 3. Documentation Folder Layout (required alongside code)

```text
SeleniumFrameworkJava/
├── README.md                      # Setup, run commands, quick start
├── ARCHITECTURE.md                # High-level design, folder map, trade-offs
├── CODING_STANDARDS.md            # Naming, typing, javadoc, anti-patterns
├── AGENTS.md                      # Concise rulebook for AI generation/extension
└── docs/
    ├── FRAMEWORK_REFERENCE.md     # Function-by-function catalog
    ├── DEPENDENCIES_AND_HOOKS.md  # Maven deps, listeners, lifecycle map
    ├── CONFIG_AND_DATA.md         # Environments, data sources, secrets strategy
    ├── TEMPLATES.md               # Golden boilerplate examples
    └── adr/
        └── 001-<key-decision>.md  # Dated architectural trade-offs (2–3 records)
```

---

## 4. Required Supporting Documents

### A. The "Why" — Design & Reasoning

**`ARCHITECTURE.md`**
- **Pattern & paradigm choice:** Why Page Object Model over alternatives (plain scripts, keyword-driven, hybrid), and why layered `main` (framework core) vs `test` (consumer) separation was chosen over a flat structure.
- **Directory map:** A tree showing the responsibility of each folder and core entry-point file (`testng.xml`, `BaseTest`, `pom.xml`).
- **Lifecycle & state flow:** End-to-end flow — `testng.xml` → `BaseTest.setUp()` → `ConfigReader` loads config → `DriverFactory` creates ThreadLocal driver → test executes page objects → `TestListener` records results in ExtentReports → `tearDown()` quits driver → `ExtentManager.flush()` writes report.

**`docs/adr/001-<key-decision>.md`** — Short numbered records for the top 2–3 trade-offs, each using: **Context → Decision → Alternatives Rejected → Consequences**. Expected candidates for this framework:
1. Page Object Model (vs linear scripts / keyword-driven).
2. ThreadLocal WebDriver singleton (vs passing driver as parameter, vs manual parallel management).
3. ExtentReports (vs Allure, vs TestNG default HTML).

### B. The "Rules" — Standards & AI Guardrails

**`CODING_STANDARDS.md`**
- **Naming & structure:** Packages lowercase (`com.framework.<layer>`); classes PascalCase; page classes end in `Page`; test classes end in `Test`; locators declared as private `By` fields at the top of each page; methods named as user actions (`loginAs`, `getErrorText`).
- **Code quality rules:** Javadoc on every public framework-core class and method; no magic strings — pull from `config.properties`; explicit exception handling for element interactions; SLF4J/java.util.logging conventions for framework logs.
- **Anti-patterns (do not do):** Hardcoded credentials or URLs in code; `Thread.sleep()` instead of explicit waits; assertions inside page objects; sharing a static WebDriver across tests; swallowing exceptions; duplicating wait/screenshot logic outside `BasePage`/`ScreenshotUtil`; page objects calling each other.
- **Tooling configs:** Checkstyle/SpotBugs or maven-enforcer rules, plus editor formatting (4-space indent), enforced in CI.

**`AGENTS.md`**
- A concise, copy-pasteable rulebook fed into future AI sessions when extending or replicating the framework: mandatory base classes (`BaseTest`, `BasePage`), reusable helpers (`ScreenshotUtil`, `ExtentManager`, `ConfigReader`), import rules (tests import pages, never drivers directly; framework core has no TestNG imports), and verification commands (`mvn clean test`).

### C. The "What" — Functionality Catalog

**`docs/FRAMEWORK_REFERENCE.md`** — Structured inventory of every core class using this table:

| Module / File | Function / Class | Purpose | Inputs / Params | Output / Return | Side Effects | Usage Example |
| --- | --- | --- | --- | --- | --- | --- |
| `config/ConfigReader.java` | `ConfigReader` | Load and expose typed config values | Property key | `String`/`int` value | Reads file once, caches | `ConfigReader.get("baseUrl")` |
| `driver/DriverFactory.java` | `initDriver()` | Create ThreadLocal `WebDriver` for configured browser | Browser name from config | `WebDriver` | Starts browser session | `WebDriver d = DriverFactory.initDriver();` |
| `pages/BasePage.java` | `click`, `type`, `waitForVisible` ... | Safe element interactions with waits | `By locator`, input | Element state / void | Waits, possible exceptions | `type(emailField, user)` |
| `reports/ExtentManager.java` | `getReporter()` / `flush()` | ExtentReports lifecycle | None | `ExtentReports` | Writes `test-output/` report | Called by `TestListener` |
| `utils/ScreenshotUtil.java` | `takeScreenshot(name)` | Capture and save screenshot on failure | Test name | Screenshot file path | Writes file to disk | `ScreenshotUtil.takeScreenshot("LoginFail")` |
| `base/BaseTest.java` | `setUp` / `tearDown` | Per-test driver lifecycle | TestNG config | None | Starts/quits driver | Extended by all tests |
| `listeners/TestListener.java` | `onTestStart/Success/Failure` | Report wiring | TestNG result | None | Logs to Extent, screenshots | Registered in `testng.xml` |

**`docs/DEPENDENCIES_AND_HOOKS.md`** — Mapping of shared wiring:

| Name | Location | Scope / Lifetime | What It Provides | Execution Order | Consumed By |
| --- | --- | --- | --- | --- | --- |
| `ConfigReader` | `config/ConfigReader.java` | Static, JVM-wide | Config values | First (any read) | DriverFactory, BaseTest, pages |
| `DriverFactory` (ThreadLocal) | `driver/DriverFactory.java` | Per-test thread | `WebDriver` instance | setUp → test → tearDown | BaseTest, pages |
| `TestListener` | `listeners/TestListener.java` | Per-suite (testng.xml) | Extent test nodes, failure screenshots | Around every test method | TestNG → ExtentReports |
| `ExtentManager` | `reports/ExtentManager.java` | Per-run singleton | `ExtentReports` reporter | Suite start → flush at end | TestListener |
| `ScreenshotUtil` | `utils/ScreenshotUtil.java` | Static utility | Screenshot files | On test failure | TestListener, BasePage (optional) |

### D. The "How-To" — Replication & Usage

**`README.md`**
- Prerequisites: JDK 17, Maven 3.8+, browser installed.
- Setup steps, `config.properties` fields, and exact commands: `mvn clean test`, `mvn clean test -Denv=qa -Dbrowser=firefox`, single-class run via `-Dtest=LoginTest`, where the Extent report is emitted and how to debug a failing run.

**`docs/CONFIG_AND_DATA.md`**
- How environments (`dev`, `qa`, `prod`) are switched (`-Denv=` override with per-env defaults in `config.properties`), where test data lives, and how secrets/credentials are injected safely (environment variables in CI, never committed values).

**`docs/TEMPLATES.md`**
- One minimal, idiomatic "golden example" of each core building block to anchor future AI code generation: a new page object, a new test class, and a new listener/report integration snippet.

---

## 5. Reusable Prompt Block (merged, append to any AI request for this framework)

> You are a Principal SDET / Test Automation Architect. Scaffold a complete, production-ready Selenium Page Object Model test automation framework using **Java 17, Maven, Selenium 4, TestNG, and ExtentReports 5**, with the exact layout in Section 2.
>
> In addition to the working code, generate the following supporting documentation so the framework is self-explanatory and reproducible:
> 1. `README.md` — Prerequisites, setup steps, config fields, and run/test/debug commands (`mvn clean test`, env overrides).
> 2. `ARCHITECTURE.md` — POM rationale vs alternatives, folder responsibility map, and the end-to-end lifecycle flow (testng.xml → BaseTest → ConfigReader → DriverFactory → pages → TestListener → ExtentManager.flush).
> 3. `CODING_STANDARDS.md` — Java naming, Javadoc format, wait/assertion rules, logging, Checkstyle config, and explicit anti-patterns (no Thread.sleep, no hardcoded credentials, no static WebDriver, no assertions in page objects).
> 4. `AGENTS.md` — A concise rulebook summarizing mandatory base classes, reusable helpers, import rules, and verification commands so future AI sessions follow this exact pattern.
> 5. `docs/FRAMEWORK_REFERENCE.md` — A catalog of every reusable class and function (Purpose, Inputs, Outputs, Side Effects, Usage Example), covering ConfigReader, DriverFactory, BasePage, LoginPage, ExtentManager, ScreenshotUtil, BaseTest, TestListener.
> 6. `docs/DEPENDENCIES_AND_HOOKS.md` — Maven dependencies, TestNG listeners, ThreadLocal driver scope, and execution order.
> 7. `docs/CONFIG_AND_DATA.md` — Environment switching via `-Denv=`, config.properties layout, test data location, and secret injection strategy.
> 8. `docs/TEMPLATES.md` — One golden example each of: a page object, a test class, and a report/listener integration.
> 9. `docs/adr/001-<decision>.md` — Brief Architecture Decision Records (Context → Decision → Alternatives Rejected → Consequences) for the top 2–3 trade-offs: POM pattern, ThreadLocal WebDriver, ExtentReports choice.

---

## 6. Acceptance Criteria

The output is complete only when all of the following hold:

1. `mvn clean test` succeeds from a clean clone, creating a driver, running `LoginTest`, and producing an ExtentReports HTML file.
2. Every class in Section 2 exists with the stated responsibility; no file in the layout is missing.
3. All documents in Section 3 exist and are populated with framework-specific content (no placeholders like `<summary>`).
4. CI workflow (`.github/workflows/ci-tests.yml`) runs the suite on push/PR and archives the report.
5. No anti-pattern from `CODING_STANDARDS.md` appears in the code.
