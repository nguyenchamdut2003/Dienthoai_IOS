package com.example.dienthoai_ios.controller;

import android.app.Activity;
import android.app.AlertDialog;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class Dialogthongbao {

    @Nullable
    public static AlertDialog showSuccessDialog(@NonNull Activity activity,
                                                @NonNull String title,
                                                @NonNull String message) {
        if (activity.isFinishing() || activity.isDestroyed()) return null;
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", (d, which) -> d.dismiss())
                .create();
        dialog.show();
        return dialog;
    }
}
