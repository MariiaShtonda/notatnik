package com.example.natatnikpro;

public class Task {
    public String id;
    public String title;
    public boolean completed;
    public String folderId;

    public Task() {}

    public Task(String id, String title, boolean completed, String folderId) {
        this.id = id;
        this.title = title;
        this.completed = completed;
        this.folderId = folderId;
    }
}
