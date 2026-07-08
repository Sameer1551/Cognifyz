package com.siddhesh.cognifyz.taskflow.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Core domain object shared, unmodified, between Task 3 (in-memory) and
 * Task 5 (file-backed) via the taskflow-core module. Deliberately
 * persistence-agnostic: it has no idea whether it lives in a HashMap or a
 * text file. That decision belongs to the repository layer, not here.
 */
public final class Task {

    private final int id;
    private String title;
    private String description;
    private TaskPriority priority;
    private TaskStatus status;
    private LocalDate dueDate;          // nullable
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Task(int id, String title, String description, TaskPriority priority,
                TaskStatus status, LocalDate dueDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.dueDate = dueDate;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    // Full constructor used when rehydrating from any storage medium (e.g. Task 5's TaskFileMapper).
    public Task(int id, String title, String description, TaskPriority priority,
                TaskStatus status, LocalDate dueDate, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.dueDate = dueDate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TaskPriority getPriority() { return priority; }
    public TaskStatus getStatus() { return status; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setTitle(String title) { this.title = title; touch(); }
    public void setDescription(String description) { this.description = description; touch(); }
    public void setPriority(TaskPriority priority) { this.priority = priority; touch(); }
    public void setStatus(TaskStatus status) { this.status = status; touch(); }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; touch(); }

    private void touch() { this.updatedAt = LocalDateTime.now(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Task task)) return false;
        return id == task.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
