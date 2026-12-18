package com.framework.driver;

import com.framework.config.ConfigReader;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * Creates and owns the {@link WebDriver} for the current thread.
 *
 * <p>Drivers are stored in a {@link ThreadLocal} so TestNG suites can run test
 * methods in parallel safely: every thread gets its own browser session.
 * Driver binaries are resolved by Selenium Manager (built into Selenium 4.6+),
 * so no WebDriverManager dependency is needed.
 *
 * <p>Usage: call {@link #initDriver()} once per test (from {@code BaseTest}),
 * read with {@link #getDriver()}, release with {@link #quitDriver()}.
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    /**
     * Creates a new browser session for the current thread, or returns the
     * existing one when already initialised.
     *
     * @return the thread-local {@link WebDriver}
     * @throws IllegalArgumentException when the configured browser is unsupported
     */
    public static synchronized WebDriver initDriver() {
        if (DRIVER.get() != null) {
            return DRIVER.get();
        }
        String browser = System.getProperty("browser", ConfigReader.get("browser")).toLowerCase();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", ConfigReader.get("headless")));

        WebDriver driver = switch (browser) {
            case "chrome" -> buildChrome(headless);
            case "firefox" -> buildFirefox(headless);
            case "edge" -> buildEdge(headless);
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        };

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        driver.manage().window().setSize(new Dimension(1920, 1080));
        DRIVER.set(driver);
        return driver;
    }

    /**
     * Returns the driver for the current thread without creating one.
     *
     * @return the thread-local {@link WebDriver}, or {@code null} when not initialised
     */
    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    /**
     * Quits the current thread's browser session and clears the ThreadLocal.
     * Safe to call when no session exists.
     */
    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
        }
    }

    private static WebDriver buildChrome(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
        if (headless) {
            options.addArguments("--headless=new");
        }
        return new ChromeDriver(options);
    }

    private static WebDriver buildFirefox(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }
        return new FirefoxDriver(options);
    }

    private static WebDriver buildEdge(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        return new EdgeDriver(options);
    }
}
