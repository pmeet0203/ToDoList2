package com.example.todolist;

import android.annotation.SuppressLint;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

public class ReminderReceiver extends BroadcastReceiver {

    @SuppressLint("NotificationPermission")
    @Override
    public void onReceive(Context context, Intent intent) {

        String task = intent.getStringExtra("task");

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, "TASK_CHANNEL")
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle("Task Reminder")
                        .setContentText(task)
                        .setPriority(NotificationCompat.PRIORITY_MAX)
                        .setDefaults(NotificationCompat.DEFAULT_ALL)
                        .setCategory(NotificationCompat.CATEGORY_ALARM)
                        .setAutoCancel(true);


        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }
}
