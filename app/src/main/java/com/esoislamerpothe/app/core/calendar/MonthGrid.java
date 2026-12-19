package com.esoislamerpothe.app.core.calendar;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;

/** Gregorian month grid with Saturday first, local noon to avoid midnight/DST issues. */
public final class MonthGrid {
    private MonthGrid() {}
    public static Calendar day(TimeZone zone, int year, int month, int day) {
        Calendar c = new GregorianCalendar(zone, Locale.ROOT);
        c.clear();
        c.set(year, month, day, 12, 0, 0);
        return c;
    }
    public static long[] cells(TimeZone zone, int year, int month) {
        Calendar c = day(zone, year, month, 1);
        int leading = (c.get(Calendar.DAY_OF_WEEK) + 7 - Calendar.SATURDAY) % 7;
        int count = c.getActualMaximum(Calendar.DAY_OF_MONTH);
        long[] cells = new long[42];
        for (int i = 0; i < count; i++) {
            cells[leading + i] = c.getTimeInMillis();
            c.add(Calendar.DATE, 1);
        }
        return cells;
    }
}
