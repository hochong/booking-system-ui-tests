package com.booking.uitests.tests;

import com.booking.uitests.base.BaseUiTest;
import com.booking.uitests.pages.CalendarPage;
import com.booking.uitests.util.ApiSeeder;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import java.time.LocalDateTime;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * capacity is full 6/6 booked
 */
public class FullSlotTests extends BaseUiTest {

    private static final int CAPACITY = 6;

    @Test(groups = "edge-case", description = "A slot booked to capacity renders as disabled 'Full' and does nothing when clicked")
    public void fullyBookedSlot_isDisabledAndUnclickable() {
        LocalDateTime[] slot = ApiSeeder.lastSlotOfThisWeekSunday();
        ApiSeeder.fillSlotToCapacity(API_URL, slot[0], slot[1], CAPACITY);

        driver.navigate().refresh();
        CalendarPage calendar = new CalendarPage(driver, wait);
        calendar.waitUntilGridLoaded();

        wait.until(d -> !calendar.findFullSlots().isEmpty());
        WebElement fullSlot = calendar.findFullSlots().get(0);

        assertEquals(fullSlot.getText().trim(), "Full");
        assertFalse(fullSlot.isEnabled(), "A fully-booked slot button should be disabled");

        fullSlot.click();
        assertTrue(driver.findElements(By.cssSelector(".modal")).isEmpty(),
                "Clicking a disabled/full slot must not open the booking modal");
    }
}
