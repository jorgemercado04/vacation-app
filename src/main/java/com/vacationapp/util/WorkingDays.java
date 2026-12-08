package com.vacationapp.util;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Counts working days (Monday to Friday) in a date range.
 * Public holidays are not taken into account yet.
 */
public final class WorkingDays {

    private WorkingDays() {} // utility class: only static methods, never instantiated

    /** Number of Monday–Friday days between start and end, both dates included. */
    public static int between(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end date are required");
        }
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date " + end + " is before start date " + start);
        }

        int count = 0;
        for (LocalDate day = start; !day.isAfter(end); day = day.plusDays(1)) {
            DayOfWeek dow = day.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY) {
                count++;
            }
        }
        return count;
    }
}
