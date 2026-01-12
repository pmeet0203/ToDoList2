package com.example.todolist;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    ArrayList<TaskModel> taskList;
    ProgressListener listener;

    interface ProgressListener {
        void updateProgress();
    }

    public TaskAdapter(ArrayList<TaskModel> taskList, ProgressListener listener) {
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskModel task = taskList.get(position);

        holder.title.setText(task.title);
        holder.category.setText(task.category);

        if (task.time != null && !task.time.equals("No time")) {
            holder.time.setText(task.time);
            holder.time.setVisibility(View.VISIBLE);
        } else {
            holder.time.setVisibility(View.GONE);
        }

        // Category color
        switch (task.category) {
            case "Work":
                holder.category.setTextColor(0xFF1565C0);
                break;
            case "Study":
                holder.category.setTextColor(0xFF2E7D32);
                break;
            case "Personal":
                holder.category.setTextColor(0xFFF57C00);
                break;
            case "Health":
                holder.category.setTextColor(0xFFC62828);
                break;
        }

        holder.checkBox.setChecked(task.isCompleted);

        applyStrikeThrough(holder, task.isCompleted);

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            task.isCompleted = isChecked;
            applyStrikeThrough(holder, isChecked);
            listener.updateProgress();
        });

        holder.delete.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                taskList.remove(pos);
                notifyItemRemoved(pos);
                listener.updateProgress();
            }
        });
    }

    private void applyStrikeThrough(TaskViewHolder holder, boolean completed) {
        if (completed) {
            holder.title.setPaintFlags(holder.title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.category.setPaintFlags(holder.category.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.time.setPaintFlags(holder.time.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.title.setPaintFlags(holder.title.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.category.setPaintFlags(holder.category.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.time.setPaintFlags(holder.time.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView title, category, time;
        CheckBox checkBox;
        ImageView delete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.taskTitle);
            category = itemView.findViewById(R.id.taskCategory);
            time = itemView.findViewById(R.id.taskTime);
            checkBox = itemView.findViewById(R.id.taskCheckBox);
            delete = itemView.findViewById(R.id.deleteTask);
        }
    }
}
