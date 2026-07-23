package com.booking.uitests.base;

import com.booking.uitests.config.UiTestConfig;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

/**
 * Every test gets its own fresh browser session and a fresh page load, so
 * tests never depend on leftover state (an open modal, a stale banner) from
 * a previous test.
 */
public abstract class BaseUiTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected static final String FRONTEND_URL = UiTestConfig.frontendUrl();
    protected static final String API_URL = UiTestConfig.apiUrl();

    @BeforeMethod(alwaysRun = true)
    public void setUpDriver() {
        ChromeOptions options = new ChromeOptions();
        if (UiTestConfig.headless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1400,1000");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(FRONTEND_URL);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownDriver() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Used by ScreenshotOnFailureListener to grab the live driver off a failed test's instance. */
    public WebDriver getDriver() {
        return driver;
    }
}
