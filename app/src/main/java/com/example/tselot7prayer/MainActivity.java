package com.example.tselot7prayer;

import android.Manifest;
import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    checkExactAlarmPermission();
                } else {
                    Toast.makeText(this, "Notification permission is required", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageButton btnBack = findViewById(R.id.btnBack);
        ImageButton btnRefresh = findViewById(R.id.btnRefresh);
        TextView tvToolbarTitle = findViewById(R.id.tvToolbarTitle);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (bottomNav.getSelectedItemId() != R.id.nav_alarms) {
                    bottomNav.setSelectedItemId(R.id.nav_alarms);
                } else {
                    Intent intent = new Intent(MainActivity.this, OnboardingActivity.class);
                    intent.putExtra("EXPLICIT_LAUNCH", true);
                    startActivity(intent);
                    finish();
                }
            }
        });

        btnBack.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        btnRefresh.setOnClickListener(v -> {
            PrayerManager.resetAllPrayers(this);
            AlarmHelper.scheduleAllAlarms(this);
            
            // Reload the Alarms Fragment to show the updated times
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new AlarmsFragment())
                    .commit();
            
            bottomNav.setSelectedItemId(R.id.nav_alarms);
            Toast.makeText(this, "ወደ ነባሪ (Default) ሰዓት ተመልሷል", Toast.LENGTH_SHORT).show();
        });

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();
            if (itemId == R.id.nav_alarms) {
                selectedFragment = new AlarmsFragment();
                tvToolbarTitle.setText("የሰባቱ ጊዜያት ጸሎት");
                btnRefresh.setVisibility(View.VISIBLE);
                btnBack.setVisibility(View.VISIBLE);
            } else if (itemId == R.id.nav_settings) {
                selectedFragment = new SettingsFragment();
                tvToolbarTitle.setText("ቅንብር (Settings)");
                btnRefresh.setVisibility(View.GONE);
                btnBack.setVisibility(View.VISIBLE);
            } else if (itemId == R.id.nav_about) {
                selectedFragment = new AboutFragment();
                tvToolbarTitle.setText("ስለ እኛ (About)");
                btnRefresh.setVisibility(View.GONE);
                btnBack.setVisibility(View.VISIBLE);
            }
            
            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
                return true;
            }
            return false;
        });

        // Set default fragment
        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_alarms);
        }

        checkPermissions();
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                new AlertDialog.Builder(this)
                        .setTitle("የማሳወቂያ ፈቃድ (Notification)")
                        .setMessage("አላርሙ ሲጮህ በስክሪኑ ላይ እንዲያዩት እባክዎ ቀጥሎ በሚመጣው ጥያቄ ላይ 'Allow' የሚለውን ይምረጡ።")
                        .setPositiveButton("እሺ", (dialog, which) -> {
                            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                        })
                        .setCancelable(false)
                        .show();
            } else {
                checkExactAlarmPermission();
            }
        } else {
            checkExactAlarmPermission();
        }
    }

    private void checkExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                new AlertDialog.Builder(this)
                        .setTitle("የአላርም ፈቃድ ያስፈልጋል")
                        .setMessage("አላርሙ ልክ በሰዓቱ አቋርጦ እንዲጮህ፣ እባክዎ በቀጣዩ ሴቲንግ ገጽ ላይ መተግበሪያውን (Tselot 7 Prayer) ፈልገው ያብሩት (Allow setting alarms and reminders)።")
                        .setPositiveButton("ወደ ሴቲንግ ሂድ", (dialog, which) -> {
                            Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                            intent.setData(Uri.parse("package:" + getPackageName()));
                            startActivity(intent);
                        })
                        .setCancelable(false)
                        .show();
            } else {
                AlarmHelper.scheduleAllAlarms(this);
            }
        } else {
            AlarmHelper.scheduleAllAlarms(this);
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null && alarmManager.canScheduleExactAlarms()) {
                AlarmHelper.scheduleAllAlarms(this);
            }
        } else {
            AlarmHelper.scheduleAllAlarms(this);
        }
    }
}