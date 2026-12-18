# Dependencies and Hooks

## Maven dependencies

| Artifact | Version | Scope | Provides |
| --- | --- | --- | --- |
| `org.seleniumhq.selenium:selenium-java` | 4.27.0 | compile | `WebDriver`, browsers options, Selenium Manager driver resolution |
| `org.testng:testng` | 7.10.2 | compile | Test runner, assertions, listeners |
| `com.aventstack:extentreports` | 5.1.2 | compile | `ExtentReports` / Spark HTML reporter |
| `org.slf4j:slf4j-simple` | 2.0.13 | compile | Logging backend for framework and ExtentReports |

Build plugin: `maven-surefire-plugin` 3.2.5, wired to `testng.xml`; `<env>` is forwarded as a system property.

Driver binaries: resolved by Selenium Manager (bundled with Selenium 4.6+). No WebDriverManager.

## Shared wiring

| Name | Location | Scope / Lifetime | What It Provides | Execution Order | Consumed By |
| --- | --- | --- | --- | --- | --- |
| `ConfigReader` | `config/ConfigReader.java` | Static, JVM | Config values with system-property overrides | First (static init at first touch) | `DriverFactory`, `BasePage`, tests |
| `DriverFactory` | `driver/DriverFactory.java` | ThreadLocal, per test method | `WebDriver` session | setUp → test → tearDown | `BaseTest`, `BasePage`, `TestListener` |
| `TestListener` | `listeners/TestListener.java` | Per suite, registered in `testng.xml` | Report nodes, failure screenshots | Around every test method | TestNG → `ExtentManager` |
| `ExtentManager` | `reports/ExtentManager.java` | Singleton, per run | `ExtentReports` reporter | Created at first test start; flushed at suite end | `TestListener` |
| `ScreenshotUtil` | `utils/ScreenshotUtil.java` | Static utility | PNG file / base64 screenshot | On test failure | `TestListener` (extendable to `BasePage`) |

## TestNG hooks and execution order

For each test method:

1. `BaseTest.setUp()` (`@BeforeMethod`) → `DriverFactory.initDriver()`
2. `TestListener.onTestStart` → creates the Extent node
3. Test method body
4. `TestListener.onTestSuccess` / `onTestFailure` (screenshot) / `onTestSkipped`
5. `BaseTest.tearDown()` (`@AfterMethod`) → `DriverFactory.quitDriver()`

At suite level: `TestListener.onFinish` → `ExtentManager.flush()` → report written to `test-output/ExtentReport.html`.

Parallelism: `testng.xml` declares `parallel="tests"` with `thread-count="2"`; each thread gets its own driver via ThreadLocal. Raising `thread-count` requires no code changes.
