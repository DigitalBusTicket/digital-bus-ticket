package busticket.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Formats dates and 12-hour times in East Africa Time (GMT+3).
public class TimeFormat {
    private static final ZoneId EAT_ZONE = ZoneId.of("Africa/Addis_Ababa");
    private static final DateTimeFormatter TIME_12_FMT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH);

    public static String time(LocalTime t) {
        if (t == null) {
            return "";
        }
        return t.format(TIME_12_FMT).toUpperCase(Locale.ENGLISH);
    }

    public static String arrival(LocalTime arrival, boolean arrivesNextDay) {
        if (arrival == null) {
            return "";
        }
        return arrivesNextDay ? time(arrival) + " (next day)" : time(arrival);
    }

    public static String date(LocalDate d) {
        if (d == null) {
            return "";
        }
        return d.format(DATE_FMT);
    }

    public static LocalDateTime nowEat() {
        return LocalDateTime.now(EAT_ZONE);
    }

    public static LocalTime toTime24(int hour12, int minute, boolean isPm) {
        if (hour12 < 1 || hour12 > 12) {
            throw new IllegalArgumentException("Hour must be between 1 and 12");
        }
        int hour24 = hour12 % 12;
        if (isPm) {
            hour24 += 12;
        }
        return LocalTime.of(hour24, minute);
    }
}
