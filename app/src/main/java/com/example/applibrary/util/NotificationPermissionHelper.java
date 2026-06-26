package com.example.applibrary.util;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import androidx.activity.result.ActivityResultLauncher;
import androidx.core.content.ContextCompat;

import com.example.applibrary.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public final class NotificationPermissionHelper {

    private NotificationPermissionHelper() {}

    public static void requestIfNeeded(
            Activity activity,
            ActivityResultLauncher<String> permissionLauncher
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        if (ContextCompat.checkSelfPermission(activity, android.Manifest.permission.POST_NOTIFICATIONS)
                == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            return;
        }
        if (activity.shouldShowRequestPermissionRationale(
                android.Manifest.permission.POST_NOTIFICATIONS)) {
            new MaterialAlertDialogBuilder(activity)
                    .setTitle(R.string.push_permission_title)
                    .setMessage(R.string.push_permission_message)
                    .setPositiveButton(R.string.push_permission_allow, (dialog, which) ->
                            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS))
                    .setNegativeButton(R.string.close, null)
                    .show();
            return;
        }
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.push_permission_title)
                .setMessage(R.string.push_permission_message)
                .setPositiveButton(R.string.push_permission_allow, (dialog, which) ->
                        permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS))
                .setNegativeButton(R.string.close, null)
                .show();
    }

    public static void openAppNotificationSettings(Activity activity) {
        Intent intent = new Intent();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            intent.setAction(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            intent.putExtra(Settings.EXTRA_APP_PACKAGE, activity.getPackageName());
        } else {
            intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.fromParts("package", activity.getPackageName(), null));
        }
        activity.startActivity(intent);
    }
}
