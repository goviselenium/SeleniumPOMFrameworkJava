package com.framework.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.framework.driver.DriverFactory;
import com.framework.reports.ExtentManager;
import com.framework.utils.ScreenshotUtil;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;

/**
 * TestNG listener that wires every test outcome into ExtentReports.
 *
 * <p>Registered in {@code testng.xml}. One report node is created per test
 * method; on failure a screenshot of the still-open browser is embedded in
 * the report and saved to disk. The report is flushed at suite finish.
 */
public class TestListener implements ITestListener {

    private static final ExtentReports REPORTER = ExtentManager.getReporter();
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    @Override
    public void onTestStart(ITestResult result) {
        String description = result.getMethod().getDescription();
        ExtentTest test = REPORTER.createTest(
                description == null || description.isBlank()
                        ? result.getMethod().getMethodName()
                        : description);
        test.assignCategory(result.getTestClass().getName());
        TEST.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        TEST.get().log(Status.PASS, "Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = TEST.get();
        test.log(Status.FAIL, "Test failed: " + result.getThrowable());
        attachScreenshot(test, result.getMethod().getMethodName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        TEST.get().log(Status.SKIP, "Test skipped");
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.flush();
    }

    private void attachScreenshot(ExtentTest test, String name) {
        WebDriver driver = DriverFactory.getDriver();
        if (driver == null) {
            return;
        }
        String base64 = ScreenshotUtil.takeScreenshotAsBase64(driver);
        if (base64 != null) {
            test.fail("Screenshot on failure",
                    MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
        }
        try {
            String path = ScreenshotUtil.takeScreenshot(driver, name);
            test.info("Screenshot saved to " + path);
        } catch (IOException e) {
            test.warning("Could not save screenshot file: " + e.getMessage());
        }
    }
}
