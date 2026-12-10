package com.example.tselot7prayer;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

public class SettingsFragment extends Fragment {

    private AudioManager audioManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        SwitchCompat switchDarkMode = view.findViewById(R.id.switchDarkMode);
        SeekBar seekBarVolume = view.findViewById(R.id.seekBarVolume);
        Spinner spinnerDuration = view.findViewById(R.id.spinnerDuration);

        if (getContext() != null) {
            // Dark Mode Setup
            boolean isDark = SettingsHelper.isDarkMode(getContext());
            switchDarkMode.setChecked(isDark);
            
            switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
                SettingsHelper.setDarkMode(getContext(), isChecked);
                if (isChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                }
            });

            // Volume Control Setup
            audioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
            if (audioManager != null) {
                int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM);
                int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM);
                
                seekBarVolume.setMax(maxVolume);
                seekBarVolume.setProgress(currentVolume);
                
                seekBarVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        if (fromUser) {
                            audioManager.setStreamVolume(AudioManager.STREAM_ALARM, progress, 0);
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                });
            }

            // Duration Setup
            String[] durations = {"30 ሰከንድ (30 Sec)", "1 ደቂቃ (1 Min)", "2 ደቂቃ (2 Min)", "3 ደቂቃ (3 Min)", "4 ደቂቃ (4 Min)", "5 ደቂቃ (5 Min)", "10 ደቂቃ (10 Min)"};
            int[] durationValues = {30000, 60000, 120000, 180000, 240000, 300000, 600000};
            
            ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, durations);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerDuration.setAdapter(adapter);
            
            int currentDuration = SettingsHelper.getAlarmDuration(getContext());
            for (int i = 0; i < durationValues.length; i++) {
                if (durationValues[i] == currentDuration) {
                    spinnerDuration.setSelection(i);
                    break;
                }
            }
            
            spinnerDuration.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    SettingsHelper.setAlarmDuration(getContext(), durationValues[position]);
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        }
        
        return view;
    }
}