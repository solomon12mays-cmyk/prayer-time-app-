package com.example.tselot7prayer;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;

public class TselotApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        if (SettingsHelper.isDarkMode(this)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}