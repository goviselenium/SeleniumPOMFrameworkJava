package com.framework.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.nio.file.Path;

/**
 * Singleton owner of the ExtentReports 5 reporter.
 *
 * <p>Creates one Spark HTML report per run at {@code test-output/ExtentReport.html}.
 * The {@code TestListener} writes test nodes into it; {@link #flush()} must run
 * before the JVM exits or nothing is written to disk.
 */
public final class ExtentManager {

    private static final String REPORT_PATH =
            Path.of(System.getProperty("user.dir"), "test-output", "ExtentReport.html").toString();

    private static volatile ExtentReports extent;

    private ExtentManager() {
    }

    /**
     * Returns the run-wide reporter, creating it on first call.
     *
     * @return the shared {@link ExtentReports} instance
     */
    public static synchronized ExtentReports getReporter() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
            spark.config().setDocumentTitle("Selenium POM Framework Report");
            spark.config().setReportName("Test Automation Results");
            spark.config().setTheme(Theme.STANDARD);

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Environment", System.getProperty("env", "dev"));
            extent.setSystemInfo("Browser", System.getProperty("browser", "chrome"));
        }
        return extent;
    }

    /**
     * Writes the buffered report to disk. Safe to call more than once.
     */
    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
