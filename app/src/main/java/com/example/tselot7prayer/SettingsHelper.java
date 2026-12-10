package com.example.tselot7prayer;

import android.content.Context;
import android.content.SharedPreferences;

public class SettingsHelper {
    private static final String PREFS_NAME = "AppPrefs";

    public static boolean isFirstRun(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean("first_run_v2", true);
    }

    public static void setFirstRunDone(Context context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean("first_run_v2", false).apply();
    }

    public static boolean isDarkMode(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean("dark_mode", false);
    }

    public static void setDarkMode(Context context, boolean isDark) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putBoolean("dark_mode", isDark).apply();
    }

    public static int getAlarmDuration(Context context) {
        // Default is 60000 milliseconds (1 minute)
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt("alarm_duration", 60000);
    }

    public static void setAlarmDuration(Context context, int durationMillis) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().putInt("alarm_duration", durationMillis).apply();
    }
}