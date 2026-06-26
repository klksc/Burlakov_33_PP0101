package com.example.library.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "library.notifications")
public class NotificationProperties {

    /** IANA timezone, e.g. Europe/Moscow */
    private String zone = "Europe/Moscow";

    /** Hour of day (0–23) when the daily batch may run */
    private int dailyHour = 9;

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public int getDailyHour() {
        return dailyHour;
    }

    public void setDailyHour(int dailyHour) {
        this.dailyHour = dailyHour;
    }
}
