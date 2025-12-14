package com.example.natatnikpro;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "todo";
    private static final String KEY_TASKS = "tasks";
    private static final String KEY_FOLDERS = "folders";

    private ArrayList<Task> tasks;
    private ArrayList<Folder> folders;

    private TaskAdapter taskAdapter;
    private FolderAdapter folderAdapter;

    private SharedPreferences prefs;
    private Gson gson;

    private String selectedFolderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        gson = new Gson();

        loadFolders();
        ensureDefaultFolderExists();
        selectedFolderId = folders.get(0).id; // Default folder

        loadTasks();



        RecyclerView folderRv = findViewById(R.id.folderRecyclerView);
        RecyclerView taskRv = findViewById(R.id.recyclerView);
        Button addTaskBtn = findViewById(R.id.addTaskBtn);
        Button addFolderBtn = findViewById(R.id.addFolderBtn);

        folderRv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        folderAdapter = new FolderAdapter(folders, selectedFolderId, folderId -> {
            selectedFolderId = folderId;
            folderAdapter.setSelectedId(folderId);
            refreshTasksList();
        });
        folderRv.setAdapter(folderAdapter);

        taskRv.setLayoutManager(new LinearLayoutManager(this));
        taskAdapter = new TaskAdapter(tasks,
                position -> { // delete
                    Task t = taskAdapter.getItem(position);
                    tasks.removeIf(task -> task.id.equals(t.id));
                    saveTasks();
                    refreshTasksList();
                },
                position -> { // move
                    showMoveDialog(position);
                });
        taskRv.setAdapter(taskAdapter);

        addTaskBtn.setOnClickListener(v -> showAddTaskDialog());

        addFolderBtn.setOnClickListener(v -> showCreateFolderDialog());

        refreshTasksList();
    }

    private void ensureDefaultFolderExists() {
        boolean defaultExists = false;
        for (Folder f : folders) {
            if ("Default".equals(f.name)) {
                defaultExists = true;
                break;
            }
        }
        if (!defaultExists) {
            Folder defaultFolder = new Folder(UUID.randomUUID().toString(), "Default");
            folders.add(0, defaultFolder);
            saveFolders();
        }
    }

    private void refreshTasksList() {
        ArrayList<Task> filtered = new ArrayList<>();
        for (Task t : tasks) {
            if (t.folderId.equals(selectedFolderId)) filtered.add(t);
        }
        taskAdapter.updateList(filtered);
        folderAdapter.setSelectedId(selectedFolderId);
    }

    private void showAddTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Task");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null);
        final EditText taskTitleInput = dialogView.findViewById(R.id.taskTitleInput);
        final Spinner folderSpinner = dialogView.findViewById(R.id.folderSpinner);

        ArrayList<String> folderNames = new ArrayList<>();
        for (Folder f : folders) folderNames.add(f.name);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, folderNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        folderSpinner.setAdapter(adapter);
        int selectedIndex = 0;
        for (int i = 0; i < folders.size(); i++) {
            if (folders.get(i).id.equals(selectedFolderId)) selectedIndex = i;
        }
        folderSpinner.setSelection(selectedIndex);

        builder.setView(dialogView);
        builder.setPositiveButton("Add", (dialog, which) -> {
            String title = taskTitleInput.getText().toString().trim();
            if (title.isEmpty()) {
                Toast.makeText(this, "Task title cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            int folderPos = folderSpinner.getSelectedItemPosition();
            String folderId = folders.get(folderPos).id;
            Task t = new Task(UUID.randomUUID().toString(), title, false, folderId);
            tasks.add(t);
            saveTasks();
            selectedFolderId = folderId;
            refreshTasksList();
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showCreateFolderDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Create Folder");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setHint("Folder Name");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        input.setLayoutParams(lp);

        builder.setView(input);

        builder.setPositiveButton("Create", (dialog, which) -> {
            String name = input.getText().toString().trim();
            if (!name.isEmpty()) {
                Folder f = new Folder(UUID.randomUUID().toString(), name);
                folders.add(f);
                saveFolders();
                folderAdapter.notifyItemInserted(folders.size() - 1);
                selectedFolderId = f.id;
                folderAdapter.setSelectedId(selectedFolderId);
                refreshTasksList();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showMoveDialog(int taskPositionInFiltered) {
        ArrayList<String> folderNames = new ArrayList<>();
        for (Folder f : folders) folderNames.add(f.name);

        String[] arr = folderNames.toArray(new String[0]);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Move Task to Folder");
        builder.setItems(arr, (dialog, which) -> {
            String targetFolderId = folders.get(which).id;
            Task taskToMove = taskAdapter.getItem(taskPositionInFiltered);
            for (Task t : tasks) {
                if (t.id.equals(taskToMove.id)) {
                    t.folderId = targetFolderId;
                    break;
                }
            }
            saveTasks();
            selectedFolderId = targetFolderId;
            refreshTasksList();
        });
        builder.show();
    }

    private void saveTasks() {
        prefs.edit().putString(KEY_TASKS, gson.toJson(tasks)).apply();
    }

    private void loadTasks() {
        String json = prefs.getString(KEY_TASKS, "[]");
        Task[] arr = gson.fromJson(json, Task[].class);
        tasks = new ArrayList<>(Arrays.asList(arr));
    }

    private void saveFolders() {
        prefs.edit().putString(KEY_FOLDERS, gson.toJson(folders)).apply();
    }

    private void loadFolders() {
        String json = prefs.getString(KEY_FOLDERS, "[]");
        Folder[] arr = gson.fromJson(json, Folder[].class);
        folders = new ArrayList<>(Arrays.asList(arr));
    }
}
