package com.example.tselot7prayer;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Vibrator;
import android.os.VibratorManager;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class AlarmService extends Service {
    private static final String CHANNEL_ID = "PrayerAlarmChannel";
    private MediaPlayer mediaPlayer;
    private Vibrator vibrator;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable stopRunnable = this::stopAlarm;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String prayerName = "የጸሎት ሰዓት ደርሷል";
        String prayerDesc = "";
        int prayerId = 0;
        
        if (intent != null) {
            prayerName = intent.getStringExtra("PRAYER_NAME");
            prayerDesc = intent.getStringExtra("PRAYER_DESC");
            if (prayerName == null) prayerName = "የጸሎት ሰዓት ደርሷል";
            prayerId = intent.getIntExtra("PRAYER_ID", 0);
            
            if ("STOP".equals(intent.getAction())) {
                stopAlarm();
                return START_NOT_STICKY;
            }
        }

        // Full screen intent for ringing activity
        Intent ringIntent = new Intent(this, RingingActivity.class);
        ringIntent.putExtra("PRAYER_NAME", prayerName);
        ringIntent.putExtra("PRAYER_DESC", prayerDesc);
        ringIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        
        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            piFlags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(this, prayerId, ringIntent, piFlags);

        // Stop intent
        Intent stopIntent = new Intent(this, AlarmService.class);
        stopIntent.setAction("STOP");
        PendingIntent stopPendingIntent = PendingIntent.getService(this, prayerId, stopIntent, piFlags);

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher) // Make sure you have this
                .setContentTitle("ጸሎት")
                .setContentText(prayerName)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setFullScreenIntent(pendingIntent, true)
                .setDeleteIntent(stopPendingIntent) // Stops alarm when swiped away
                .addAction(R.mipmap.ic_launcher, "አቁም (Stop)", stopPendingIntent)
                .build();

        startForeground(1, notification);

        playAlarmSound(prayerId);
        
        // Auto stop after duration
        int duration = SettingsHelper.getAlarmDuration(this);
        handler.removeCallbacks(stopRunnable);
        handler.postDelayed(stopRunnable, duration);

        return START_STICKY;
    }

    private int getAudioResId(int prayerId) {
        switch (prayerId) {
            case 1: return R.raw.day_6_am;
            case 2: return R.raw.day_9_am;
            case 3: return R.raw.night_12_pm;
            case 4: return R.raw.day_3_pm;
            case 5: return R.raw.night_11_pm;
            case 6: return R.raw.night_9_pm;
            case 7: return R.raw.night_12_am;
            default: return R.raw.day_6_am;
        }
    }

    private void playAlarmSound(int prayerId) {
        try {
            int audioResId = getAudioResId(prayerId);
            Uri alarmUri = Uri.parse("android.resource://" + getPackageName() + "/" + audioResId);
            
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());
            mediaPlayer.setDataSource(this, alarmUri);
            
            // Set Volume based on Settings
            AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            if (audioManager != null) {
                // To apply the selected volume, we rely on the system's Alarm volume which we modify in SettingsFragment.
                // It automatically takes effect here since we set USAGE_ALARM.
            }
            
            mediaPlayer.setLooping(true);
            mediaPlayer.prepare();
            mediaPlayer.start();
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager vibratorManager = (VibratorManager) getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                if (vibratorManager != null) vibrator = vibratorManager.getDefaultVibrator();
            } else {
                vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            }
            
            if (vibrator != null) {
                long[] pattern = {0, 1000, 1000};
                vibrator.vibrate(pattern, 0);
            }
        } catch (Exception e) {
            e.printStackTrace();
            playDefaultAlarmSound();
        }
    }

    private void playDefaultAlarmSound() {
        try {
            Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }
            
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());
            mediaPlayer.setDataSource(this, alarmUri);
            
            // Set Volume based on Settings
            AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            if (audioManager != null) {
                // To apply the selected volume, we rely on the system's Alarm volume which we modify in SettingsFragment.
                // It automatically takes effect here since we set USAGE_ALARM.
            }
            
            mediaPlayer.setLooping(true);
            mediaPlayer.prepare();
            mediaPlayer.start();
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager vibratorManager = (VibratorManager) getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                if (vibratorManager != null) vibrator = vibratorManager.getDefaultVibrator();
            } else {
                vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            }
            
            if (vibrator != null) {
                long[] pattern = {0, 1000, 1000};
                vibrator.vibrate(pattern, 0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void stopAlarm() {
        handler.removeCallbacks(stopRunnable);
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
        if (vibrator != null) {
            vibrator.cancel();
        }
        
        // Broadcast to close RingingActivity if open
        sendBroadcast(new Intent("com.example.tselot7prayer.ALARM_STOPPED"));
        
        stopForeground(true);
        stopSelf();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopAlarm();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Prayer Alarm Channel",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Channel for prayer alarms");
            channel.setBypassDnd(true);
            
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}