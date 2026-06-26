package com.example.applibrary.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import com.example.applibrary.BuildConfig;

public class ServerUrlStorage {

    private static final String PREFS = "library_server";
    private static final String KEY_BASE_URL = "api_base_url";

    private final SharedPreferences prefs;

    public ServerUrlStorage(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        clearInvalidOverrideIfNeeded();
    }

    public String getEffectiveBaseUrl() {
        if (!isEmulator()) {
            return BuildConfig.CLOUD_BASE_URL;
        }
        if (BuildConfig.DEBUG) {
            String stored = prefs.getString(KEY_BASE_URL, "");
            if (stored != null && !stored.isBlank()) {
                return stored;
            }
        }
        return BuildConfig.BASE_URL;
    }

    public void saveBaseUrl(String input) {
        if (!BuildConfig.DEBUG || !isEmulator()) {
            return;
        }
        prefs.edit().putString(KEY_BASE_URL, normalize(input)).apply();
    }

    public void clear() {
        prefs.edit().remove(KEY_BASE_URL).apply();
    }

    public boolean hasOverride() {
        String stored = prefs.getString(KEY_BASE_URL, "");
        return stored != null && !stored.isBlank();
    }

    public static boolean isCloudUrl(String url) {
        if (url == null || url.isBlank()) {
            return false;
        }
        String lower = url.toLowerCase();
        return lower.startsWith("https://")
                && !isPrivateOrLocalUrl(lower);
    }

    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String url = input.trim();
        if (url.isEmpty()) {
            return "";
        }
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        if (!url.matches("(?i)https?://.*")) {
            url = "https://" + url;
        }
        if (!url.endsWith("/api/v1")) {
            if (url.endsWith("/api")) {
                url = url + "/v1";
            } else {
                url = url + "/api/v1";
            }
        }
        return url + "/";
    }

    private void clearInvalidOverrideIfNeeded() {
        if (isEmulator()) {
            return;
        }
        prefs.edit().remove(KEY_BASE_URL).apply();
    }

    private static boolean isPrivateOrLocalUrl(String url) {
        String lower = url.toLowerCase();
        if (lower.contains("10.0.2.2")
                || lower.contains("127.0.0.1")
                || lower.contains("localhost")) {
            return true;
        }
        if (lower.contains("192.168.")) {
            return true;
        }
        return lower.matches(".*://10\\..*")
                || lower.matches(".*://172\\.(1[6-9]|2\\d|3[01])\\..*");
    }

    static boolean isEmulator() {
        String fingerprint = Build.FINGERPRINT != null ? Build.FINGERPRINT : "";
        String model = Build.MODEL != null ? Build.MODEL : "";
        String product = Build.PRODUCT != null ? Build.PRODUCT : "";
        String manufacturer = Build.MANUFACTURER != null ? Build.MANUFACTURER : "";
        String hardware = Build.HARDWARE != null ? Build.HARDWARE : "";
        return fingerprint.startsWith("generic")
                || fingerprint.contains("emulator")
                || fingerprint.contains("ranchu")
                || model.contains("google_sdk")
                || model.contains("Emulator")
                || model.contains("Android SDK built for x86")
                || manufacturer.contains("Genymotion")
                || product.contains("emulator")
                || product.contains("simulator")
                || product.startsWith("sdk_gphone")
                || hardware.contains("goldfish")
                || hardware.contains("ranchu");
    }
}
