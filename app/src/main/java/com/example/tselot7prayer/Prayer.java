package com.example.tselot7prayer;

public class Prayer {
    private int id;
    private String nameAmharic;
    private String description;
    private int defaultHour; // 24-hour format
    private int defaultMinute;
    private boolean enabled;

    public Prayer(int id, String nameAmharic, String description, int defaultHour, int defaultMinute, boolean enabled) {
        this.id = id;
        this.nameAmharic = nameAmharic;
        this.description = description;
        this.defaultHour = defaultHour;
        this.defaultMinute = defaultMinute;
        this.enabled = enabled;
    }

    public int getId() { return id; }
    public String getNameAmharic() { return nameAmharic; }
    public String getDescription() { return description; }
    public int getHour() { return defaultHour; } // in real app, might want to read from SharedPreferences
    public int getMinute() { return defaultMinute; }
    public boolean isEnabled() { return enabled; }
    
    public void setHour(int hour) { this.defaultHour = hour; }
    public void setMinute(int minute) { this.defaultMinute = minute; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}