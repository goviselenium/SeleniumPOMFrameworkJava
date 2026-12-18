package com.framework.base;

import com.framework.driver.DriverFactory;
import com.framework.pages.LoginPage;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Base class for all test classes.
 *
 * <p>Owns the per-test driver lifecycle: a fresh browser session is created
 * before every test method and quit after it, regardless of outcome. Tests
 * extend this class and never touch {@link DriverFactory} directly — they
 * open page objects instead.
 */
public abstract class BaseTest {

    /**
     * Creates a new browser session for the current test.
     */
    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.initDriver();
    }

    /**
     * Quits the browser session for the current test, even on failure.
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    /**
     * Opens the login page of the application under test.
     *
     * @return an initialised {@link LoginPage}
     */
    protected LoginPage openLoginPage() {
        return new LoginPage().open();
    }
}
