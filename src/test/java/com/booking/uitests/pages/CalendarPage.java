package com.booking.uitests.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Page object for the main weekly calendar screen (App.tsx + WeekCalendar.tsx). */
public class CalendarPage {

    private static final By HEADER_TITLE = By.cssSelector(".app-header h1");
    private static final By WEEK_LABEL = By.cssSelector(".week-label");
    private static final By PREV_WEEK_BUTTON = By.xpath("//button[contains(., 'Prev week')]");
    private static final By NEXT_WEEK_BUTTON = By.xpath("//button[contains(., 'Next week')]");
    private static final By CALENDAR_TABLE = By.cssSelector("table.calendar");
    private static final By EMPTY_STATE = By.cssSelector(".empty-state");
    private static final By AVAILABLE_SLOTS = By.cssSelector("button.slot.available");
    private static final By FULL_SLOTS = By.cssSelector("button.slot.full");
    private static final By STATUS_BANNER = By.cssSelector(".status-banner");
    private static final By DISMISS_BUTTON = By.xpath("//div[contains(@class,'status-banner')]//button[contains(., 'Dismiss')]");

    private static final Pattern BOOKED_COUNT_PATTERN = Pattern.compile("(\\d+)/(\\d+) booked");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CalendarPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void waitUntilGridLoaded() {
        wait.until(d -> !d.findElements(CALENDAR_TABLE).isEmpty() || !d.findElements(EMPTY_STATE).isEmpty());
    }

    public String getHeaderTitle() {
        return driver.findElement(HEADER_TITLE).getText();
    }

    public String getWeekLabel() {
        return driver.findElement(WEEK_LABEL).getText();
    }

    public void clickNextWeek() {
        driver.findElement(NEXT_WEEK_BUTTON).click();
    }

    public void clickPrevWeek() {
        driver.findElement(PREV_WEEK_BUTTON).click();
    }

    /**
     * Advances from the default (current) week to next week and waits for it to load.
     * The current week can contain already-passed slots (e.g. Monday 9am when today is
     * Wednesday), which booking-api's @Future validation on timeslotStart would reject
     * with a 400 instead of creating a booking. Next week's Monday is always >= 7 days
     * out, so every slot there is guaranteed to still be in the future.
     */
    public void openOnAFutureWeek() {
        waitUntilGridLoaded();
        clickNextWeek();
        waitUntilGridLoaded();
    }

    public WebElement waitForFirstAvailableSlot() {
        wait.until(ExpectedConditions.presenceOfElementLocated(AVAILABLE_SLOTS));
        return driver.findElements(AVAILABLE_SLOTS).get(0);
    }

    public List<WebElement> findAvailableSlots() {
        return driver.findElements(AVAILABLE_SLOTS);
    }

    public List<WebElement> findFullSlots() {
        return driver.findElements(FULL_SLOTS);
    }

    public int parseBookedCount(WebElement slotButton) {
        Matcher m = BOOKED_COUNT_PATTERN.matcher(slotButton.getText());
        if (!m.find()) {
            throw new IllegalStateException("Slot button text didn't match expected pattern: " + slotButton.getText());
        }
        return Integer.parseInt(m.group(1));
    }

    public boolean anyAvailableSlotHasBookedCount(int expectedCount) {
        return findAvailableSlots().stream().anyMatch(s -> {
            Matcher m = BOOKED_COUNT_PATTERN.matcher(s.getText());
            return m.find() && Integer.parseInt(m.group(1)) == expectedCount;
        });
    }

    public void waitUntilStatusBannerVisible() {
        wait.until(ExpectedConditions.presenceOfElementLocated(STATUS_BANNER));
    }

    public String getStatusBannerText() {
        return driver.findElement(STATUS_BANNER).getText();
    }

    public boolean isStatusBannerPresent() {
        return !driver.findElements(STATUS_BANNER).isEmpty();
    }

    public void dismissBanner() {
        driver.findElement(DISMISS_BUTTON).click();
    }
}
