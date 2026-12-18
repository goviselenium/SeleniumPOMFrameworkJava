# Templates

Golden examples for each core building block. Copy these when extending the framework; adapt names and locators only.

## 1. Page object

```java
package com.framework.pages;

import org.openqa.selenium.By;

/**
 * Page object for the dynamic loading screen at /dynamic_loading/1.
 */
public class DynamicLoadingPage extends BasePage {

    private static final By START_BUTTON = By.cssSelector("#start button");
    private static final By FINISH_TEXT = By.id("finish");

    public DynamicLoadingPage open() {
        open("/dynamic_loading/1");
        return this;
    }

    public DynamicLoadingPage startLoading() {
        click(START_BUTTON);
        return this;
    }

    public String getLoadedText() {
        return getText(FINISH_TEXT);
    }
}
```

Rules visible here: locators as `private static final By` at the top; methods named as user intent; chainable `open()`; no assertions; no driver access beyond `BasePage` helpers.

## 2. Test class

```java
package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.pages.DynamicLoadingPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DynamicLoadingTest extends BaseTest {

    @Test(description = "Hidden element becomes visible after loading completes")
    public void hiddenElementAppearsAfterLoading() {
        DynamicLoadingPage page = new DynamicLoadingPage().open().startLoading();

        Assert.assertEquals(page.getLoadedText(), "Hello World!",
                "Expected the loaded element to display its text");
    }
}
```

Rules visible here: extends `BaseTest` (driver lifecycle inherited); one behaviour per test; `@Test(description = ...)`; asserts in the test, never the page.

## 3. Report / listener integration

No code is needed to attach reporting — `TestListener` is registered once in `testng.xml` and covers every test:

```xml
<listeners>
    <listener class-name="com.framework.listeners.TestListener"/>
</listeners>
```

To add suite-wide reporting behaviour (e.g. log duration), extend `TestListener` rather than creating a second listener, and keep all Extent access behind `ExtentManager`:

```java
@Override
public void onTestSuccess(ITestResult result) {
    TEST.get().log(Status.PASS, "Passed in " + (result.getEndMillis() - result.getStartMillis()) + " ms");
}
```

## 4. New config key

```properties
# in src/test/resources/config.properties
slowMo=0
```

```java
// consumed via ConfigReader, system-property override comes free
int slowMo = ConfigReader.getInt("slowMo");
```

Document the key in `docs/CONFIG_AND_DATA.md`.
