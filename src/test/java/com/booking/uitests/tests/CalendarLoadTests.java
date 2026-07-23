package com.booking.uitests.tests;

import com.booking.uitests.base.BaseUiTest;
import com.booking.uitests.pages.CalendarPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;

/** Initial page load and week navigation. */
public class CalendarLoadTests extends BaseUiTest {

    @Test(groups = "happy-path", description = "Header and calendar grid render on initial load")
    public void pageLoads_headerAndCalendarGridRendered() {
        CalendarPage calendar = new CalendarPage(driver, wait);
        calendar.waitUntilGridLoaded();

        assertEquals(calendar.getHeaderTitle(), "Book an Appointment");
        assertTrue(calendar.getWeekLabel().startsWith("Week of "), "Week label should start with 'Week of ': " + calendar.getWeekLabel());
    }

    @Test(groups = "happy-path", description = "Next week then Prv week returns to the original week label")
    public void weekNavigation_nextThenPrevReturnsToOriginalWeekLabel() {
        CalendarPage calendar = new CalendarPage(driver, wait);
        calendar.waitUntilGridLoaded();

        String originalWeekLabel = calendar.getWeekLabel();

        calendar.clickNextWeek();
        calendar.waitUntilGridLoaded();
        String nextWeekLabel = calendar.getWeekLabel();
        assertNotEquals(nextWeekLabel, originalWeekLabel, "Week label should change after clicking Next week");

        calendar.clickPrevWeek();
        calendar.waitUntilGridLoaded();
        assertEquals(calendar.getWeekLabel(), originalWeekLabel, "Week label should return to the original week after Prv week");
    }
}
