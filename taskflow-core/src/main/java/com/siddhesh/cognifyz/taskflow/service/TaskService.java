package com.siddhesh.cognifyz.taskflow.service;

import com.siddhesh.cognifyz.taskflow.exception.InvalidTaskException;
import com.siddhesh.cognifyz.taskflow.exception.TaskNotFoundException;
import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.model.TaskPriority;
import com.siddhesh.cognifyz.taskflow.model.TaskStatus;
import com.siddhesh.cognifyz.taskflow.repository.TaskRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * All business rules live here. This class ships once, inside
 * cognifyz-taskflow-core.jar, and is consumed unmodified by both Task 3 and
 * Task 5 — only the TaskRepository implementation injected into its
 * constructor differs between them.
 */
public final class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task createTask(String title, String description, TaskPriority priority, LocalDate dueDate) {
        if (title == null || title.isBlank()) {
            throw new InvalidTaskException("Title cannot be empty.");
        }
        int id = repository.nextId();
        Task task = new Task(id, title.trim(), description, priority, TaskStatus.TODO, dueDate);
        return repository.save(task);
    }

    public List<Task> listAll() {
        return repository.findAll();
    }

    public Task getById(int id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Task updateTitle(int id, String newTitle) {
        if (newTitle == null || newTitle.isBlank()) {
            throw new InvalidTaskException("Title cannot be empty.");
        }
        Task task = getById(id);
        task.setTitle(newTitle.trim());
        return repository.update(task);
    }

    public Task updateDescription(int id, String newDescription) {
        Task task = getById(id);
        task.setDescription(newDescription);
        return repository.update(task);
    }

    public Task updatePriority(int id, TaskPriority priority) {
        Task task = getById(id);
        task.setPriority(priority);
        return repository.update(task);
    }

    public Task updateStatus(int id, TaskStatus status) {
        Task task = getById(id);
        task.setStatus(status);
        return repository.update(task);
    }

    public Task updateDueDate(int id, LocalDate dueDate) {
        Task task = getById(id);
        task.setDueDate(dueDate);
        return repository.update(task);
    }

    public void deleteTask(int id) {
        if (!repository.deleteById(id)) {
            throw new TaskNotFoundException(id);
        }
    }

    public List<Task> search(String keyword) {
        String needle = keyword.toLowerCase();
        return repository.findAll().stream()
                .filter(t -> t.getTitle().toLowerCase().contains(needle)
                        || (t.getDescription() != null && t.getDescription().toLowerCase().contains(needle)))
                .collect(Collectors.toList());
    }

    public List<Task> filterByPriority(TaskPriority priority) {
        return repository.findAll().stream()
                .filter(t -> t.getPriority() == priority)
                .collect(Collectors.toList());
    }

    public List<Task> filterByStatus(TaskStatus status) {
        return repository.findAll().stream()
                .filter(t -> t.getStatus() == status)
                .collect(Collectors.toList());
    }

    public DashboardStats dashboard() {
        List<Task> all = repository.findAll();
        long completed = all.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
        long inProgress = all.stream().filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS).count();
        long pending = all.stream().filter(t -> t.getStatus() == TaskStatus.TODO).count();
        return new DashboardStats(all.size(), (int) completed, (int) inProgress, (int) pending);
    }

    public record DashboardStats(int total, int completed, int inProgress, int pending) {}
}
