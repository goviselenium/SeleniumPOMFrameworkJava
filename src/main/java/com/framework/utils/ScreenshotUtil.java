package com.framework.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures and stores screenshots of the current browser session.
 *
 * <p>Used by the {@code TestListener} on failures; each screenshot is saved
 * under {@code test-output/screenshots/} and the returned path can be
 * referenced from reports or CI artifacts.
 */
public final class ScreenshotUtil {

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtil() {
    }

    /**
     * Captures a PNG screenshot of the current window.
     *
     * @param driver the active {@link WebDriver}
     * @param name   logical name for the screenshot (invalid filename characters are replaced)
     * @return the absolute path of the saved file
     * @throws IOException when the screenshot cannot be written
     */
    public static String takeScreenshot(WebDriver driver, String name) throws IOException {
        Path source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
        Path dir = Path.of(System.getProperty("user.dir"), "test-output", "screenshots");
        Files.createDirectories(dir);
        String safeName = name.replaceAll("[^a-zA-Z0-9._-]", "_");
        Path destination = dir.resolve(TIMESTAMP.format(LocalDateTime.now()) + "_" + safeName + ".png");
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
        return destination.toAbsolutePath().toString();
    }

    /**
     * Captures a screenshot as a base64 string for embedding into reports.
     *
     * @param driver the active {@link WebDriver}
     * @return base64-encoded PNG, or {@code null} when the driver does not support screenshots
     */
    public static String takeScreenshotAsBase64(WebDriver driver) {
        if (driver instanceof TakesScreenshot takesScreenshot) {
            return takesScreenshot.getScreenshotAs(OutputType.BASE64);
        }
        return null;
    }
}
