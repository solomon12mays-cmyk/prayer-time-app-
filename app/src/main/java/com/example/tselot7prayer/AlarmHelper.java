package com.example.tselot7prayer;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

public class AlarmHelper {
    private static final String TAG = "AlarmHelper";

    public static void scheduleAllAlarms(Context context) {
        List<Prayer> prayers = PrayerManager.getDefaultPrayers(context);
        for (Prayer prayer : prayers) {
            if (prayer.isEnabled()) {
                scheduleAlarm(context, prayer);
            } else {
                cancelAlarm(context, prayer);
            }
        }
    }

    public static void scheduleAlarm(Context context, Prayer prayer) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, PrayerAlarmReceiver.class);
        intent.putExtra("PRAYER_ID", prayer.getId());
        intent.putExtra("PRAYER_NAME", prayer.getNameAmharic());
        intent.putExtra("PRAYER_DESC", prayer.getDescription());

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, prayer.getId(), intent, flags);

        // ተጠቃሚው የትኛውም ዓለም ላይ ቢሆን (የስልኩ ሰዓት ቢለያይም) አላርሙ ትክክለኛውን የኢትዮጵያን ሰዓት ጠብቆ እንዲጮህ
        TimeZone ethiopiaTz = TimeZone.getTimeZone("Africa/Addis_Ababa");
        Calendar calendar = Calendar.getInstance(ethiopiaTz);
        long currentTime = System.currentTimeMillis();
        calendar.setTimeInMillis(currentTime);
        
        calendar.set(Calendar.HOUR_OF_DAY, prayer.getHour());
        calendar.set(Calendar.MINUTE, prayer.getMinute());
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        if (calendar.getTimeInMillis() <= currentTime) {
            // If time is in the past in Ethiopia, schedule for tomorrow
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            }
            Log.d(TAG, "Scheduled alarm for " + prayer.getNameAmharic() + " at " + calendar.getTime());
        } catch (SecurityException e) {
            Log.e(TAG, "Exact alarm permission not granted", e);
        }
    }

    public static void cancelAlarm(Context context, Prayer prayer) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        Intent intent = new Intent(context, PrayerAlarmReceiver.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, prayer.getId(), intent, flags);

        alarmManager.cancel(pendingIntent);
        Log.d(TAG, "Cancelled alarm for " + prayer.getNameAmharic());
    }
}