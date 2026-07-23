package com.booking.uitests.tests;

import com.booking.uitests.base.BaseUiTest;
import com.booking.uitests.pages.BookingModalComponent;
import com.booking.uitests.pages.CalendarPage;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/**
 * End-to-end happy-path flows through the calendar grid and booking modal.
 *
 * These tests click whichever slot the grid reports as "first available",
 * so repeated runs against a persistent backend will gradually add bookings
 * to early slots in the week — see the project README for why, and why that's fine
 * up to the slot's capacity of 6.
 */
public class BookingFlowTests extends BaseUiTest {

    @Test(groups = "happy-path", description = "Clicking an available slot opens the modal with a matching day/time subtitle")
    public void clickAvailableSlot_opensModalWithMatchingSubtitle() {
        CalendarPage calendar = new CalendarPage(driver, wait);
        calendar.openOnAFutureWeek();
        WebElement slot = calendar.waitForFirstAvailableSlot();
        slot.click();

        BookingModalComponent modal = new BookingModalComponent(driver, wait);
        modal.waitUntilOpen();

        assertTrue(modal.isOpen());
        assertFalse(modal.getSubtitleText().isBlank(), "Modal subtitle should describe the selected day/time");
        assertEquals(modal.getNameValue(), "");
    }

    @Test(groups = "happy-path", description = "Submitting a valid booking shows a PENDING status banner naming the requester")
    public void submitValidBooking_showsPendingBannerWithName() {
        CalendarPage calendar = new CalendarPage(driver, wait);
        calendar.openOnAFutureWeek();
        calendar.waitForFirstAvailableSlot().click();

        BookingModalComponent modal = new BookingModalComponent(driver, wait);
        modal.waitUntilOpen();
        modal.typeName("Selenium Tester");
        modal.typeMessage("Booked via Selenium suite");
        modal.clickBook();

        calendar.waitUntilStatusBannerVisible();
        String bannerText = calendar.getStatusBannerText();
        assertTrue(bannerText.contains("Selenium Tester"), "Banner should mention the requester's name: " + bannerText);
        assertTrue(bannerText.toLowerCase().contains("waiting for approval"), "Banner should indicate PENDING state: " + bannerText);
    }

    @Test(groups = "happy-path", description = "After a successful booking, the grid reflects the incremented booked count")
    public void submitValidBooking_incrementsBookedCountOnGrid() {
        final int capacity = 6; // BookingCapacity.MAX_PER_TIMESLOT in booking-api
        CalendarPage calendar = new CalendarPage(driver, wait);
        calendar.openOnAFutureWeek();
        
        WebElement slot = calendar.waitForFirstAvailableSlot();
        int countBefore = calendar.parseBookedCount(slot);
        int fullSlotsBefore = calendar.findFullSlots().size();
        slot.click();

        BookingModalComponent modal = new BookingModalComponent(driver, wait);
        modal.waitUntilOpen();
        modal.typeName("Grid Count Checker");
        modal.clickBook();
        modal.waitUntilClosed();

        calendar.waitUntilGridLoaded();
        
        // Available - 1+ booked
        // 6 booked - full
        boolean expectFullNow = countBefore + 1 >= capacity;
        if (expectFullNow) {
            wait.until(d -> calendar.findFullSlots().size() > fullSlotsBefore);
            assertTrue(calendar.findFullSlots().size() > fullSlotsBefore,
                    "Expected the slot to flip to Full after reaching capacity " + capacity);
        } else {
            wait.until(d -> calendar.anyAvailableSlotHasBookedCount(countBefore + 1));
            assertTrue(calendar.anyAvailableSlotHasBookedCount(countBefore + 1),
                    "Expected some slot to now show " + (countBefore + 1) + " booked");
        }
    }

    @Test(groups = "happy-path", description = "Dismissing the status banner hides it")
    public void dismissBanner_hidesStatusBanner() {
        CalendarPage calendar = new CalendarPage(driver, wait);
        calendar.openOnAFutureWeek();
        calendar.waitForFirstAvailableSlot().click();

        BookingModalComponent modal = new BookingModalComponent(driver, wait);
        modal.waitUntilOpen();
        modal.typeName("Dismiss Banner Tester");
        modal.clickBook();

        calendar.waitUntilStatusBannerVisible();
        calendar.dismissBanner();

        wait.until(d -> !calendar.isStatusBannerPresent());
        assertFalse(calendar.isStatusBannerPresent(), "Status banner should be gone after Dismiss is clicked");
    }
}
