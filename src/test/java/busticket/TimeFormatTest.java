package busticket;

import busticket.util.TimeFormat;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

// JUnit 5 tests for 12-hour AM/PM time formatting, date formatting, and 24-hour conversion.
public class TimeFormatTest {

    @Test
    public void testTimeFormatting12HourAmPm() {
        assertEquals("6:30 AM", TimeFormat.time(LocalTime.of(6, 30)));
        assertEquals("12:00 PM", TimeFormat.time(LocalTime.of(12, 0)));
        assertEquals("12:00 AM", TimeFormat.time(LocalTime.of(0, 0)));
        assertEquals("11:45 PM", TimeFormat.time(LocalTime.of(23, 45)));
    }

    @Test
    public void testToTime24Conversions() {
        assertEquals(LocalTime.of(0, 0), TimeFormat.toTime24(12, 0, false));
        assertEquals(LocalTime.of(12, 0), TimeFormat.toTime24(12, 0, true));
        assertEquals(LocalTime.of(13, 0), TimeFormat.toTime24(1, 0, true));
        assertEquals(LocalTime.of(6, 30), TimeFormat.toTime24(6, 30, false));
    }

    @Test
    public void testDateAndArrivalFormatting() {
        assertEquals("Mon, 28 Dec 2026", TimeFormat.date(LocalDate.of(2026, 12, 28)));
        assertEquals("5:00 AM (next day)", TimeFormat.arrival(LocalTime.of(5, 0), true));
        assertEquals("5:00 PM", TimeFormat.arrival(LocalTime.of(17, 0), false));
        assertNotNull(TimeFormat.nowEat());
    }
}
