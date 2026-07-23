package com.booking.uitests.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page object for the "Book Appointment" modal (BookingModal.tsx). */
public class BookingModalComponent {

    private static final By MODAL = By.cssSelector(".modal");
    private static final By SUBTITLE = By.cssSelector(".modal-subtitle");
    private static final By NAME_INPUT = By.xpath("//div[contains(@class,'modal')]//label[.//span[contains(text(),'Name')]]//input");
    private static final By MESSAGE_TEXTAREA = By.xpath("//div[contains(@class,'modal')]//label[.//span[contains(text(),'Message')]]//textarea");
    private static final By BOOK_BUTTON = By.xpath("//div[contains(@class,'modal')]//button[@type='submit']");
    private static final By CANCEL_BUTTON = By.xpath("//div[contains(@class,'modal')]//button[contains(., 'Cancel')]");
    private static final By ERROR_TEXT = By.cssSelector(".modal .form-error");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public BookingModalComponent(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void waitUntilOpen() {
        wait.until(ExpectedConditions.presenceOfElementLocated(MODAL));
        wait.until(ExpectedConditions.presenceOfElementLocated(NAME_INPUT));
    }

    public void waitUntilClosed() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(MODAL));
    }

    public boolean isOpen() {
        return !driver.findElements(MODAL).isEmpty();
    }

    public String getSubtitleText() {
        return driver.findElement(SUBTITLE).getText();
    }

    public void typeName(String name) {
        WebElement input = driver.findElement(NAME_INPUT);
        input.clear();
        input.sendKeys(name);
    }

    public void typeMessage(String message) {
        WebElement textarea = driver.findElement(MESSAGE_TEXTAREA);
        textarea.clear();
        textarea.sendKeys(message);
    }

    public String getNameValue() {
        return driver.findElement(NAME_INPUT).getAttribute("value");
    }

    public String getMessageValue() {
        return driver.findElement(MESSAGE_TEXTAREA).getAttribute("value");
    }

    public boolean isBookButtonEnabled() {
        return driver.findElement(BOOK_BUTTON).isEnabled();
    }

    public void clickBook() {
        driver.findElement(BOOK_BUTTON).click();
    }

    public void clickCancel() {
        driver.findElement(CANCEL_BUTTON).click();
    }

    public boolean hasError() {
        return !driver.findElements(ERROR_TEXT).isEmpty();
    }
}
