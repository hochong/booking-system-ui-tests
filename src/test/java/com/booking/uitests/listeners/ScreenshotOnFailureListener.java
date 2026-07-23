package com.booking.uitests.listeners;

import com.booking.uitests.base.BaseUiTest;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Saves a screenshot into target/screenshots/ whenever a test fails, named
 * after the failing test so it's easy to match up with the Surefire report.
 * Registered suite-wide via testng.xml's &lt;listeners&gt; block.
 */
public class ScreenshotOnFailureListener implements ITestListener {

    private static final Path SCREENSHOT_DIR = Paths.get("target", "screenshots");
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    @Override
    public void onTestFailure(ITestResult result) {
        Object instance = result.getInstance();
        if (!(instance instanceof BaseUiTest)) {
            return;
        }

        WebDriver driver = ((BaseUiTest) instance).getDriver();
        if (!(driver instanceof TakesScreenshot)) {
            System.err.println("[screenshot] No active WebDriver for " + result.getName() + " - skipping capture");
            return;
        }

        try {
            Files.createDirectories(SCREENSHOT_DIR);
            String fileName = result.getTestClass().getName() + "." + result.getMethod().getMethodName()
                    + "_" + LocalDateTime.now().format(TIMESTAMP) + ".png";
            Path target = SCREENSHOT_DIR.resolve(fileName);

            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(screenshot.toPath(), target, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("[screenshot] " + result.getName() + " failed - saved to " + target.toAbsolutePath());
        } catch (IOException | RuntimeException e) {
            System.err.println("[screenshot] Failed to capture screenshot for " + result.getName() + ": " + e.getMessage());
        }
    }
}
