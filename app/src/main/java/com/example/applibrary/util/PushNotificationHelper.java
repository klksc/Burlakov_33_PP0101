package com.example.applibrary.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.applibrary.MainActivity;
import com.example.applibrary.R;

import java.util.Map;

public final class PushNotificationHelper {

    public static final String CHANNEL_ID = "library_push";
    private static int notificationSeq;

    private PushNotificationHelper() {}

    public static void ensureChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.push_channel_name),
                NotificationManager.IMPORTANCE_HIGH
        );
        channel.setDescription(context.getString(R.string.push_channel_description));
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    public static void show(Context context, String title, String body, Map<String, String> data) {
        ensureChannel(context);
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (data != null) {
            for (Map.Entry<String, String> entry : data.entrySet()) {
                intent.putExtra(entry.getKey(), entry.getValue());
            }
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title != null && !title.isEmpty() ? title : context.getString(R.string.app_name))
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);
        int id = nextNotificationId(data);
        NotificationManagerCompat.from(context).notify(id, builder.build());
    }

    private static int nextNotificationId(Map<String, String> data) {
        if (data != null) {
            String loanId = data.get("loanId");
            if (loanId != null && !loanId.isEmpty()) {
                return 2000 + Math.abs(loanId.hashCode() % 10000);
            }
            String bookId = data.get("bookId");
            if (bookId != null && !bookId.isEmpty()) {
                return 3000 + Math.abs(bookId.hashCode() % 10000);
            }
            String type = data.get("type");
            if (type != null && !type.isEmpty()) {
                return 4000 + Math.abs(type.hashCode() % 1000);
            }
        }
        return 1000 + (notificationSeq++ % 10000);
    }
}
