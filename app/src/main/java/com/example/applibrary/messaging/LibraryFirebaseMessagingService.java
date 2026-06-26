package com.example.applibrary.messaging;

import androidx.annotation.NonNull;

import com.example.applibrary.util.FcmTokenRegistrar;
import com.example.applibrary.util.PushNotificationHelper;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

public class LibraryFirebaseMessagingService extends FirebaseMessagingService {

    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        String title = null;
        String body = null;
        if (message.getNotification() != null) {
            title = message.getNotification().getTitle();
            body = message.getNotification().getBody();
        }
        Map<String, String> data = message.getData();
        if ((title == null || title.isEmpty()) && data != null) {
            title = data.get("title");
        }
        if ((body == null || body.isEmpty()) && data != null) {
            body = data.get("body");
        }
        PushNotificationHelper.show(this, title, body, data);
    }

    @Override
    public void onNewToken(@NonNull String token) {
        FcmTokenRegistrar.registerIfLoggedIn(this);
    }
}
