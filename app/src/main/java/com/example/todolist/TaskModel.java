package com.example.todolist;

public class TaskModel {
    String title;
    String category;
    String time;
    boolean isCompleted;

    public TaskModel(String title, String category, String time) {
        this.title = title;
        this.category = category;
        this.time = time;
        this.isCompleted = false;
    }
}
