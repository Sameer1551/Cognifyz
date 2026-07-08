package com.siddhesh.cognifyz.taskflow.persistence.repository;

import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.model.TaskPriority;
import com.siddhesh.cognifyz.taskflow.model.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Translates between the persistence-agnostic Task domain object and the
 * pipe-delimited text-line format used on disk. This logic used to live
 * directly on Task itself; it's been pulled out here so the domain model
 * doesn't need to know a text file exists. If Task 5 ever swapped its
 * storage medium (JSON, CSV, a database), only this class would change.
 */
public final class TaskFileMapper {

    public String serialize(Task task) {
        return String.join("|",
                String.valueOf(task.getId()),
                escape(task.getTitle()),
                escape(task.getDescription() == null ? "" : task.getDescription()),
                task.getPriority().name(),
                task.getStatus().name(),
                task.getDueDate() == null ? "" : task.getDueDate().toString(),
                task.getCreatedAt().toString(),
                task.getUpdatedAt().toString());
    }

    public Task deserialize(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 8) {
            throw new IllegalArgumentException("Malformed task record: " + line);
        }
        int id = Integer.parseInt(parts[0]);
        String title = unescape(parts[1]);
        String description = unescape(parts[2]);
        TaskPriority priority = TaskPriority.valueOf(parts[3]);
        TaskStatus status = TaskStatus.valueOf(parts[4]);
        LocalDate dueDate = parts[5].isEmpty() ? null : LocalDate.parse(parts[5]);
        LocalDateTime createdAt = LocalDateTime.parse(parts[6]);
        LocalDateTime updatedAt = LocalDateTime.parse(parts[7]);
        return new Task(id, title, description, priority, status, dueDate, createdAt, updatedAt);
    }

    private String escape(String value) { return value.replace("|", "\u2758"); }
    private String unescape(String value) { return value.replace("\u2758", "|"); }
}
