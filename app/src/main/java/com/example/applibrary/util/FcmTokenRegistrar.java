package com.example.applibrary.util;

import android.content.Context;
import android.util.Log;

import com.example.applibrary.LibraryApplication;
import com.google.firebase.messaging.FirebaseMessaging;

public final class FcmTokenRegistrar {

    private static final String TAG = "FCM";

    public interface TokenCallback {
        void onToken(String token);
        void onError();
    }

    private FcmTokenRegistrar() {}

    public static void fetchToken(Context context, TokenCallback callback) {
        try {
            FirebaseMessaging.getInstance().getToken()
                    .addOnCompleteListener(task -> {
                        if (!task.isSuccessful() || task.getResult() == null) {
                            if (callback != null) {
                                callback.onError();
                            }
                            return;
                        }
                        String token = task.getResult();
                        Log.i(TAG, "Registration token: " + token);
                        if (callback != null) {
                            callback.onToken(token);
                        }
                    });
        } catch (Exception e) {
            if (callback != null) {
                callback.onError();
            }
        }
    }

    public static void registerIfLoggedIn(Context context) {
        LibraryApplication app = (LibraryApplication) context.getApplicationContext();
        if (!app.getAppContainer().getAuthRepository().isLoggedIn()) {
            return;
        }
        fetchToken(context, new TokenCallback() {
            @Override
            public void onToken(String token) {
                new Thread(() -> app.getAppContainer()
                        .getNotificationRepository()
                        .registerToken(token)).start();
            }

            @Override
            public void onError() {
            }
        });
    }

    public static void unregisterIfLoggedIn(Context context) {
        LibraryApplication app = (LibraryApplication) context.getApplicationContext();
        if (!app.getAppContainer().getAuthRepository().isLoggedIn()) {
            return;
        }
        fetchToken(context, new TokenCallback() {
            @Override
            public void onToken(String token) {
                LibraryApplication current = (LibraryApplication) context.getApplicationContext();
                if (!current.getAppContainer().getAuthRepository().isLoggedIn()) {
                    return;
                }
                new Thread(() -> current.getAppContainer()
                        .getNotificationRepository()
                        .unregisterToken(token)).start();
            }

            @Override
            public void onError() {
            }
        });
    }
}
