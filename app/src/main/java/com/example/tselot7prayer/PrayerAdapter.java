package com.example.tselot7prayer;

import android.app.TimePickerDialog;
import android.content.Context;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class PrayerAdapter extends RecyclerView.Adapter<PrayerAdapter.PrayerViewHolder> {
    private List<Prayer> prayerList;
    private Context context;

    public PrayerAdapter(Context context, List<Prayer> prayerList) {
        this.context = context;
        this.prayerList = prayerList;
    }

    @NonNull
    @Override
    public PrayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_prayer, parent, false);
        return new PrayerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PrayerViewHolder holder, int position) {
        Prayer prayer = prayerList.get(position);

        final String baseName;
        switch(prayer.getId()) {
            case 1: baseName = "ነግህ"; break;
            case 2: baseName = "ሠለስት"; break;
            case 3: baseName = "ቀትር"; break;
            case 4: baseName = "ተሰዓት"; break;
            case 5: baseName = "ሠርክ"; break;
            case 6: baseName = "ንዋም"; break;
            case 7: baseName = "መንፈቀ ሌሊት"; break;
            default: baseName = "ጸሎት"; break;
        }

        holder.tvName.setText(baseName);
        holder.tvTime.setText(formatTimeWithEthiopian(prayer.getHour(), prayer.getMinute()));
        holder.tvDescription.setText(prayer.getDescription());
        
        // Remove listener to prevent triggering on bind
        holder.switchEnabled.setOnCheckedChangeListener(null);
        holder.switchEnabled.setChecked(prayer.isEnabled());
        
        holder.switchEnabled.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prayer.setEnabled(isChecked);
            PrayerManager.savePrayerState(context, prayer.getId(), isChecked);
            AlarmHelper.scheduleAllAlarms(context);
        });

        holder.llTimeContainer.setOnClickListener(v -> {
            // ተጠቃሚው ለመሞከር እንዲመቸው (Testing) የTimePicker ሲከፈት ቀጥታ አሁን ባለው ሰዓት (Current Time) እንዲከፍት
            TimeZone ethiopiaTz = TimeZone.getTimeZone("Africa/Addis_Ababa");
            Calendar c = Calendar.getInstance(ethiopiaTz);
            int currentHour = c.get(Calendar.HOUR_OF_DAY);
            int currentMinute = c.get(Calendar.MINUTE);

            TimePickerDialog dialog = new TimePickerDialog(context, (view, hourOfDay, minute) -> {
                // ለጊዜያዊ መሞከሪያ አላርሙን ሴት ያደርጋል
                prayer.setHour(hourOfDay);
                prayer.setMinute(minute);
                PrayerManager.savePrayerTime(context, prayer.getId(), hourOfDay, minute);
                AlarmHelper.scheduleAllAlarms(context);
                notifyItemChanged(position);
            }, currentHour, currentMinute, DateFormat.is24HourFormat(context));
            dialog.show();
        });
        
        // Reset to Default button logic (Long press on time container)
        holder.llTimeContainer.setOnLongClickListener(v -> {
            // ነባሪ (Default) ሰዓቶችን መመለስ
            int defaultHour = 0;
            switch(prayer.getId()) {
                case 1: defaultHour = 6; break;
                case 2: defaultHour = 9; break;
                case 3: defaultHour = 12; break;
                case 4: defaultHour = 15; break;
                case 5: defaultHour = 17; break;
                case 6: defaultHour = 21; break;
                case 7: defaultHour = 0; break;
            }
            
            prayer.setHour(defaultHour);
            prayer.setMinute(0);
            PrayerManager.savePrayerTime(context, prayer.getId(), defaultHour, 0);
            AlarmHelper.scheduleAllAlarms(context);
            notifyItemChanged(position);
            
            Toast.makeText(context, baseName + " ጸሎት ወደ ነባሪ ሰዓት ተመልሷል", Toast.LENGTH_SHORT).show();
            return true;
        });
    }

    private String formatTimeWithEthiopian(int hour, int minute) {
        String amPm = hour >= 12 ? "PM" : "AM";
        int westernH = hour % 12;
        if (westernH == 0) westernH = 12;
        
        int ethH = (hour + 6) % 12;
        if (ethH == 0) ethH = 12;
        
        String ethPeriod;
        if (hour >= 6 && hour < 12) ethPeriod = "ጠዋት";
        else if (hour >= 12 && hour < 18) ethPeriod = "ከሰዓት";
        else if (hour >= 18 && hour <= 23) ethPeriod = "ምሽት";
        else ethPeriod = "ሌሊት";
        
        return String.format(Locale.getDefault(), "%d:%02d %s (%d:%02d %s)", westernH, minute, amPm, ethH, minute, ethPeriod);
    }

    @Override
    public int getItemCount() {
        return prayerList.size();
    }

    public static class PrayerViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        TextView tvTime;
        TextView tvDescription;
        LinearLayout llTimeContainer;
        SwitchCompat switchEnabled;

        public PrayerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            llTimeContainer = itemView.findViewById(R.id.llTimeContainer);
            switchEnabled = itemView.findViewById(R.id.switchEnabled);
        }
    }
}