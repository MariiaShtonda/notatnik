package com.example.natatnikpro;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {

    public interface OnDeleteClick { void onDelete(int position); }
    public interface OnLongClick { void onLongClick(int position); }

    private ArrayList<Task> visibleTasks;
    private OnDeleteClick deleteListener;
    private OnLongClick longListener;

    public TaskAdapter(ArrayList<Task> initialList, OnDeleteClick deleteListener, OnLongClick longListener) {
        this.visibleTasks = new ArrayList<>(initialList);
        this.deleteListener = deleteListener;
        this.longListener = longListener;
    }

    public void updateList(ArrayList<Task> newList) {
        this.visibleTasks = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    public Task getItem(int position) { return visibleTasks.get(position); }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.task_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Task t = visibleTasks.get(position);
        holder.text.setText(t.title);

        holder.deleteBtn.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDelete(position);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longListener != null) {
                longListener.onLongClick(position);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() { return visibleTasks.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView text;
        ImageButton deleteBtn;

        ViewHolder(@NonNull View v) {
            super(v);
            text = v.findViewById(R.id.taskText);
            deleteBtn = v.findViewById(R.id.deleteBtn);
        }
    }
}
