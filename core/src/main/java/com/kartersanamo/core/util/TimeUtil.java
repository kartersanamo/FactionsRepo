package com.kartersanamo.core.util;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

public class TimeUtil {

    /**
     * Global timezone used by every plugin. Eastern Time, including EST/EDT.
     */
    public static final ZoneId TIMEZONE = ZoneId.of("America/New_York");

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm z")
                    .withZone(TIMEZONE);

    public static void applyDefault() {
        TimeZone.setDefault(TimeZone.getTimeZone(TIMEZONE));
    }

    public static ZoneId timezone() {
        return TIMEZONE;
    }

    public static String formatUnix(long unixMillis) {
        if (unixMillis == 0) {
            return "None";
        }
        return FORMATTER.format(Instant.ofEpochMilli(unixMillis));
    }

    public static String formatAge(long startedAtMillis) {
        if (startedAtMillis <= 0L) {
            return "Unknown";
        }
        long elapsed = Math.max(0L, System.currentTimeMillis() - startedAtMillis);
        long minutes = elapsed / 60_000L;
        long days = minutes / (60L * 24L);
        long hours = (minutes / 60L) % 24L;
        long mins = minutes % 60L;
        if (days > 0L) {
            return days + "d " + hours + "h";
        }
        if (hours > 0L) {
            return hours + "h " + mins + "m";
        }
        return mins + "m";
    }
}
