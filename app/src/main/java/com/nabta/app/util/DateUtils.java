package com.nabta.app.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DateUtils {

    // Backend sends ISO 8601 like "2026-08-20T14:23:00.000Z"
    private static final String[] ISO_PATTERNS = {
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
    };

    private static Date parseIso(String iso) {
        if (iso == null) return null;
        for (String pattern : ISO_PATTERNS) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.US);
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                return sdf.parse(iso);
            } catch (ParseException ignored) {
                // try the next pattern
            }
        }
        return null;
    }

    // True if the given ISO date string falls on today's calendar date
    public static boolean isToday(String isoDateString) {
        Date date = parseIso(isoDateString);
        if (date == null) return false;

        Calendar a = Calendar.getInstance();
        a.setTime(date);

        Calendar b = Calendar.getInstance();
        b.setTime(new Date());

        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    // Rough "time ago" label, mirroring the web app's timeAgo()
    public static String timeAgo(String isoDateString) {
        Date date = parseIso(isoDateString);
        if (date == null) return "";

        long seconds = (System.currentTimeMillis() - date.getTime()) / 1000;

        if (seconds < 60) return "Just now";
        long minutes = seconds / 60;
        if (minutes < 60) return minutes + " min ago";
        long hours = minutes / 60;
        if (hours < 24) return hours + (hours == 1 ? " hour ago" : " hours ago");
        long days = hours / 24;
        if (days == 1) return "Yesterday";
        return days + " days ago";
    }

    // "Month Year" label, e.g. "August 2026" — for things like "Member since"
    public static String formatMonthYear(String isoDateString) {
        Date date = parseIso(isoDateString);
        if (date == null) return "—";

        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.US);
        return sdf.format(date);
    }
}
