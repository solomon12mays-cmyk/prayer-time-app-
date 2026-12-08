package com.example.tselot7prayer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

public class PrayerAlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // Reschedule all alarms when device reboots
            AlarmHelper.scheduleAllAlarms(context);
            return;
        }

        int prayerId = intent.getIntExtra("PRAYER_ID", 0);
        String prayerName = intent.getStringExtra("PRAYER_NAME");
        String prayerDesc = intent.getStringExtra("PRAYER_DESC");

        Log.d("PrayerAlarmReceiver", "Alarm received for: " + prayerName);

        // Start Foreground Service
        Intent serviceIntent = new Intent(context, AlarmService.class);
        serviceIntent.putExtra("PRAYER_ID", prayerId);
        serviceIntent.putExtra("PRAYER_NAME", prayerName);
        serviceIntent.putExtra("PRAYER_DESC", prayerDesc);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }

        // Reschedule for next day (since it's a daily alarm)
        // A better approach is to rely on setRepeating, but setExact is used for exactness.
        // Re-scheduling all alarms will calculate the next time correctly.
        AlarmHelper.scheduleAllAlarms(context);
    }
}