package com.vacationapp.util;

import java.time.DayOfWeek;
import java.time.LocalDate;

public class WorkingDays {

    private WorkingDays(){}

    public static int between(LocalDate start, LocalDate end){
        if (start == null || end == null){
            throw new IllegalArgumentException("Start and end date are required");
        }
        if (end.isBefore(start)){
            throw new IllegalArgumentException("End date " + end + " is before start date " + start);
        }

        int count = 0;
        for (LocalDate day = start; !day.isAfter(end); day = day.plusDays(1)){
            DayOfWeek dayOfWeek = day.getDayOfWeek();
            if (dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY){
                count++;
            }
        }
        return count;
    }
}
