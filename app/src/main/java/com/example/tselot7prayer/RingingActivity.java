package com.example.tselot7prayer;

import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class RingingActivity extends AppCompatActivity {

    private BroadcastReceiver stopReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            finish();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Wake up screen and show over lockscreen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
            KeyguardManager keyguardManager = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            if (keyguardManager != null) {
                keyguardManager.requestDismissKeyguard(this, null);
            }
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                    WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON |
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }

        setContentView(R.layout.activity_ringing);

        TextView tvPrayerName = findViewById(R.id.tvPrayerName);
        TextView tvPrayerDesc = findViewById(R.id.tvPrayerDesc);
        Button btnStop = findViewById(R.id.btnStop);

        String prayerName = getIntent().getStringExtra("PRAYER_NAME");
        String prayerDesc = getIntent().getStringExtra("PRAYER_DESC");
        
        if (prayerName != null) {
            tvPrayerName.setText(prayerName);
        }
        
        if (prayerDesc != null && !prayerDesc.isEmpty()) {
            tvPrayerDesc.setText(prayerDesc);
        } else {
            tvPrayerDesc.setVisibility(View.GONE);
        }

        btnStop.setOnClickListener(v -> {
            // Stop the alarm service
            Intent stopIntent = new Intent(this, AlarmService.class);
            stopIntent.setAction("STOP");
            startService(stopIntent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(stopReceiver, new IntentFilter("com.example.tselot7prayer.ALARM_STOPPED"), Context.RECEIVER_NOT_EXPORTED);
        } else {
            // Use ContextCompat or simply cast appropriately for older versions if strict checking is there,
            // but for older Android standard registerReceiver is fine.
            ContextCompat.registerReceiver(this, stopReceiver, new IntentFilter("com.example.tselot7prayer.ALARM_STOPPED"), ContextCompat.RECEIVER_NOT_EXPORTED);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(stopReceiver);
    }
}