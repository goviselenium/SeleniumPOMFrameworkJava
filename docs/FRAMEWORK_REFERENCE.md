# Framework Reference

Catalog of every reusable class and function in the framework core and test scaffolding.

| Module / File | Function / Class | Purpose | Inputs / Params | Output / Return | Side Effects | Usage Example |
| --- | --- | --- | --- | --- | --- | --- |
| `config/ConfigReader.java` | `get(key)` | Resolve a required config value | `String key` | `String` value | Reads/caches property files once (static init) | `ConfigReader.get("baseUrl")` |
| `config/ConfigReader.java` | `get(key, defaultValue)` | Resolve with fallback | `String key, String default` | `String` value | None | `ConfigReader.get("env", "dev")` |
| `config/ConfigReader.java` | `getInt(key)` / `getBoolean(key)` | Typed resolution | `String key` | `int` / `boolean` | Parses value, throws on bad type | `ConfigReader.getInt("explicitWait")` |
| `driver/DriverFactory.java` | `initDriver()` | Create thread-local browser session (or return existing) | None (reads `browser`, `headless`) | `WebDriver` | Starts browser, sets 1920x1080, implicit wait 0 | `DriverFactory.initDriver();` |
| `driver/DriverFactory.java` | `getDriver()` | Current thread's driver | None | `WebDriver` or `null` | None | `WebDriver d = DriverFactory.getDriver();` |
| `driver/DriverFactory.java` | `quitDriver()` | Quit current thread's session | None | `void` | Closes browser, clears ThreadLocal | `DriverFactory.quitDriver();` |
| `pages/BasePage.java` | `open(path)` | Navigate to a path under `baseUrl` | `String path` | `void` (protected) | Browser navigation | `open("/login");` |
| `pages/BasePage.java` | `click(locator)` | Wait for clickability, click | `By locator` | `void` (protected) | Waits, clicks | `click(LOGIN_BUTTON);` |
| `pages/BasePage.java` | `type(locator, text)` | Wait, clear, type | `By locator, String text` | `void` (protected) | Waits, keyboard input | `type(USERNAME_FIELD, user);` |
| `pages/BasePage.java` | `getText(locator)` | Wait for visibility, read text | `By locator` | `String` (protected) | Waits | `getText(FLASH_MESSAGE);` |
| `pages/BasePage.java` | `isDisplayed(locator)` | Immediate visibility check | `By locator` | `boolean` (protected) | None (no wait) | `isDisplayed(ERROR_BANNER);` |
| `pages/LoginPage.java` | `open()` | Navigate to `/login` | None | `LoginPage` (chainable) | Navigation | `new LoginPage().open();` |
| `pages/LoginPage.java` | `loginAs(username, password)` | Fill credentials and submit | `String, String` | `LoginPage` (chainable) | Form input + submit | `login.loginAs(user, pass);` |
| `pages/LoginPage.java` | `getFlashMessage()` | Read the flash banner | None | `String` | Waits for banner | `login.getFlashMessage()` |
| `pages/LoginPage.java` | `isLoggedIn()` | Success check: URL contains `/secure` | None | `boolean` | None | `Assert.assertTrue(login.isLoggedIn());` |
| `reports/ExtentManager.java` | `getReporter()` | Lazily create the run reporter | None | `ExtentReports` | Writes `test-output/ExtentReport.html` on flush | `ExtentManager.getReporter()` |
| `reports/ExtentManager.java` | `flush()` | Persist the report | None | `void` | Writes HTML to disk | `ExtentManager.flush();` |
| `utils/ScreenshotUtil.java` | `takeScreenshot(driver, name)` | Save PNG to `test-output/screenshots/` | `WebDriver, String name` | `String` path | Creates file (throws `IOException`) | `ScreenshotUtil.takeScreenshot(d, "LoginFail")` |
| `utils/ScreenshotUtil.java` | `takeScreenshotAsBase64(driver)` | Capture base64 PNG for report embedding | `WebDriver` | `String` or `null` | None | `ScreenshotUtil.takeScreenshotAsBase64(d)` |
| `base/BaseTest.java` | `setUp()` | Per-test driver creation | None (TestNG) | `void` | Starts browser | Inherited by all tests |
| `base/BaseTest.java` | `tearDown()` | Per-test driver quit | None (TestNG) | `void` | Quits browser | Inherited by all tests |
| `base/BaseTest.java` | `openLoginPage()` | Open the login page | None | `LoginPage` | Navigation | `LoginPage p = openLoginPage();` |
| `listeners/TestListener.java` | `onTestStart/Success/Failure/Skip` | Record outcomes in ExtentReports | `ITestResult` | `void` | Adds report nodes; screenshots on failure | Registered in `testng.xml` |
| `listeners/TestListener.java` | `onFinish` | Flush the report at suite end | `ITestContext` | `void` | Writes report file | Automatic |
