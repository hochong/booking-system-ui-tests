package com.booking.uitests.tests;

import com.booking.uitests.base.BaseUiTest;
import com.booking.uitests.pages.BookingModalComponent;
import com.booking.uitests.pages.CalendarPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

/** Client-side validation and cancel behavior on the booking modal. */
public class BookingModalValidationTests extends BaseUiTest {

    private BookingModalComponent openModalOnFirstAvailableSlot() {
        CalendarPage calendar = new CalendarPage(driver, wait);
        calendar.waitUntilGridLoaded();
        calendar.waitForFirstAvailableSlot().click();

        BookingModalComponent modal = new BookingModalComponent(driver, wait);
        modal.waitUntilOpen();
        return modal;
    }

    @Test(groups = "negative", description = "Book button is disabled while the name field is empty")
    public void bookButton_disabledWhenNameEmpty() {
        BookingModalComponent modal = openModalOnFirstAvailableSlot();

        assertFalse(modal.isBookButtonEnabled(), "Book button should be disabled with no name entered");
    }

    @Test(groups = "negative", description = "Book button stays disabled for a whitespace-only name")
    public void bookButton_staysDisabledForWhitespaceOnlyName() {
        BookingModalComponent modal = openModalOnFirstAvailableSlot();

        modal.typeName("     ");

        assertFalse(modal.isBookButtonEnabled(), "Book button should stay disabled for a whitespace-only name");
    }

    @Test(groups = "negative", description = "Cancel closes the modal without creating a booking")
    public void cancelButton_closesModalWithoutCreatingBooking() {
        CalendarPage calendar = new CalendarPage(driver, wait);
        BookingModalComponent modal = openModalOnFirstAvailableSlot();

        modal.typeName("Should Not Be Booked");
        modal.clickCancel();

        modal.waitUntilClosed();
        assertFalse(modal.isOpen(), "Modal should be closed after Cancel");
        assertFalse(calendar.isStatusBannerPresent(), "No booking should have been created, so no status banner should appear");
    }

    @Test(groups = "edge-case", description = "Name input enforces its 100-char maxlength at the DOM level")
    public void nameInput_enforcesMaxLength100() {
        BookingModalComponent modal = openModalOnFirstAvailableSlot();

        modal.typeName("n".repeat(110));

        assertEquals(modal.getNameValue().length(), 100, "Name input should be capped at 100 characters");
    }

    @Test(groups = "edge-case", description = "Message textarea enforces its 500-char maxlength at the DOM level")
    public void messageTextarea_enforcesMaxLength500() {
        BookingModalComponent modal = openModalOnFirstAvailableSlot();

        modal.typeMessage("m".repeat(520));

        assertEquals(modal.getMessageValue().length(), 500, "Message textarea should be capped at 500 characters");
    }
}
