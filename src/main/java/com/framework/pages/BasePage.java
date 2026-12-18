package com.framework.pages;

import com.framework.config.ConfigReader;
import com.framework.driver.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Base class for all page objects.
 *
 * <p>Provides the explicit-wait helpers every page shares. Pages extend this
 * class, declare their locators as private {@link By} fields at the top, and
 * expose intent-revealing methods — never raw WebElements, and never assertions.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    /**
     * Initialises the page against the current thread's driver.
     */
    protected BasePage() {
        this.driver = DriverFactory.getDriver();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWait")));
    }

    /**
     * Opens a URL relative to {@code baseUrl} from the configuration.
     *
     * @param path path beginning with {@code /}, e.g. {@code /login}
     */
    protected void open(String path) {
        driver.get(ConfigReader.get("baseUrl") + path);
    }

    /**
     * Waits until the element is clickable and clicks it.
     *
     * @param locator element locator
     */
    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /**
     * Waits until the element is visible, clears it, and types the text.
     *
     * @param locator element locator
     * @param text    text to type
     */
    protected void type(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    /**
     * Waits until the element is visible and returns its text.
     *
     * @param locator element locator
     * @return the visible text of the element
     */
    protected String getText(By locator) {
        return waitForVisible(locator).getText();
    }

    /**
     * Checks whether the element is currently visible, without waiting.
     *
     * @param locator element locator
     * @return {@code true} when the element is displayed
     */
    protected boolean isDisplayed(By locator) {
        WebElement element = driver.findElement(locator);
        return element.isDisplayed();
    }

    private WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
}
