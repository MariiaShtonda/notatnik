package com.example.natatnikpro;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class FolderAdapter extends RecyclerView.Adapter<FolderAdapter.ViewHolder> {

    public interface OnFolderClick { void onFolderClick(String folderId); }

    private ArrayList<Folder> folders;
    private String selectedId;
    private OnFolderClick listener;

    public FolderAdapter(ArrayList<Folder> folders, String selectedId, OnFolderClick listener) {
        this.folders = folders;
        this.selectedId = selectedId;
        this.listener = listener;
    }

    public void setSelectedId(String id) {
        this.selectedId = id;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FolderAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.folder_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull FolderAdapter.ViewHolder holder, int position) {
        Folder f = folders.get(position);
        holder.name.setText(f.name);
        holder.container.setOnClickListener(v -> {
            if (listener != null) listener.onFolderClick(f.id);
        });
        if (f.id.equals(selectedId)) {
            holder.name.setTypeface(null, Typeface.BOLD);
        } else {
            holder.name.setTypeface(null, Typeface.NORMAL);
        }
    }

    @Override
    public int getItemCount() { return folders.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        LinearLayout container;

        ViewHolder(@NonNull View v) {
            super(v);
            container = v.findViewById(R.id.folderContainer);
            name = v.findViewById(R.id.folderName);
        }
    }
}
