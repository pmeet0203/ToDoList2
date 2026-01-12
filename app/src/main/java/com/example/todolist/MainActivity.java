package com.example.todolist;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    EditText taskInput;
    Spinner categorySpinner;
    Button addTaskBtn, timeBtn;
    ProgressBar progressBar;
    TextView progressText;

    ArrayList<TaskModel> taskList;
    TaskAdapter adapter;

    String reminderTime = "No time";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        final boolean[] isInputVisible = {false};
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        taskInput = findViewById(R.id.taskInput);
        categorySpinner = findViewById(R.id.categorySpinner);
        addTaskBtn = findViewById(R.id.addTaskBtn);
        timeBtn = findViewById(R.id.timeBtn);
        progressBar = findViewById(R.id.progressBar);
        progressText = findViewById(R.id.progressText);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        taskList = new ArrayList<>();
        loadTasks();

        adapter = new TaskAdapter(taskList, this::updateProgress);
        recyclerView.setAdapter(adapter);

        createNotificationChannel();
        requestNotificationPermission();

        timeBtn.setOnClickListener(v -> pickTime());

        addTaskBtn.setOnClickListener(v -> {

            if (!isInputVisible[0]) {
                // SHOW INPUT
                taskInput.setVisibility(View.VISIBLE);
                taskInput.requestFocus();
                isInputVisible[0] = true;
                return;
            }

            // ADD TASK
            String task = taskInput.getText().toString().trim();
            String category = categorySpinner.getSelectedItem().toString();

            if (task.isEmpty()) {
                Toast.makeText(this, "Enter task", Toast.LENGTH_SHORT).show();
                return;
            }

            taskList.add(new TaskModel(task, category, reminderTime));
            adapter.notifyDataSetChanged();

            // RESET
            taskInput.setText("");
            taskInput.setVisibility(View.GONE);
            reminderTime = "No time";
            isInputVisible[0] = false;

            updateProgress();
            saveTasks();
        });



        updateProgress();
    }

    // ================= TIME PICKER + REMINDER =================
    void pickTime() {
        Calendar c = Calendar.getInstance();

        new TimePickerDialog(this, (view, hour, minute) -> {

            Calendar reminderCal = Calendar.getInstance();
            reminderCal.set(Calendar.HOUR_OF_DAY, hour);
            reminderCal.set(Calendar.MINUTE, minute);
            reminderCal.set(Calendar.SECOND, 0);

            if (reminderCal.before(Calendar.getInstance())) {
                reminderCal.add(Calendar.DAY_OF_MONTH, 1);
            }

            reminderTime = hour + ":" + minute;

            scheduleReminder(taskInput.getText().toString(), reminderCal);

        }, c.get(Calendar.HOUR_OF_DAY),
                c.get(Calendar.MINUTE),
                true).show();
    }

    private void scheduleReminder(String task, Calendar calendar) {

        AlarmManager alarmManager =
                (AlarmManager) getSystemService(ALARM_SERVICE);

        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("task", task);

        PendingIntent pendingIntent =
                PendingIntent.getBroadcast(
                        this,
                        (int) System.currentTimeMillis(),
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT
                                | PendingIntent.FLAG_IMMUTABLE
                );

        if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    pendingIntent
            );
        }
    }


    // ================= NOTIFICATION CHANNEL =================
    private void createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationChannel channel =
                    new android.app.NotificationChannel(
                            "TASK_CHANNEL",
                            "Task Reminders",
                            android.app.NotificationManager.IMPORTANCE_HIGH
                    );

            android.app.NotificationManager manager =
                    getSystemService(android.app.NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private void requestNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            requestPermissions(
                    new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                    101
            );
        }
    }

    // ================= PROGRESS =================
    void updateProgress() {
        int completed = 0;
        for (TaskModel task : taskList) {
            if (task.isCompleted) completed++;
        }

        progressBar.setMax(taskList.size());
        progressBar.setProgress(completed);
        progressText.setText(completed + " / " + taskList.size() + " Completed");
    }

    // ================= SAVE WITHOUT DATABASE =================
    void saveTasks() {
        SharedPreferences prefs = getSharedPreferences("todo_prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        Gson gson = new Gson();
        String json = gson.toJson(taskList);

        editor.putString("tasks", json);
        editor.apply();
    }

    void loadTasks() {
        SharedPreferences prefs = getSharedPreferences("todo_prefs", MODE_PRIVATE);
        String json = prefs.getString("tasks", null);

        if (json != null) {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<TaskModel>>() {}.getType();
            taskList.addAll(gson.fromJson(json, type));
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveTasks();
    }
}
