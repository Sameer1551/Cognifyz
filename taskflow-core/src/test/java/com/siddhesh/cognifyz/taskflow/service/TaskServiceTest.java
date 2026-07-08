package com.siddhesh.cognifyz.taskflow.service;

import com.siddhesh.cognifyz.taskflow.exception.InvalidTaskException;
import com.siddhesh.cognifyz.taskflow.exception.TaskNotFoundException;
import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.model.TaskPriority;
import com.siddhesh.cognifyz.taskflow.model.TaskStatus;
import com.siddhesh.cognifyz.taskflow.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    private TaskService service;

    /** Minimal in-memory stub so this module's tests don't depend on Task 3's repository. */
    private static final class StubTaskRepository implements TaskRepository {
        private final Map<Integer, Task> store = new LinkedHashMap<>();
        private final AtomicInteger idGenerator = new AtomicInteger(1);

        @Override public Task save(Task task) { store.put(task.getId(), task); return task; }
        @Override public List<Task> findAll() { return new ArrayList<>(store.values()); }
        @Override public Optional<Task> findById(int id) { return Optional.ofNullable(store.get(id)); }
        @Override public Task update(Task task) { store.put(task.getId(), task); return task; }
        @Override public boolean deleteById(int id) { return store.remove(id) != null; }
        @Override public int nextId() { return idGenerator.getAndIncrement(); }
    }

    @BeforeEach
    void setUp() {
        service = new TaskService(new StubTaskRepository());
    }

    @Test
    void createTaskAssignsIncrementingIds() {
        Task t1 = service.createTask("First", "desc", TaskPriority.LOW, null);
        Task t2 = service.createTask("Second", "desc", TaskPriority.HIGH, null);
        assertEquals(1, t1.getId());
        assertEquals(2, t2.getId());
    }

    @Test
    void createTaskRejectsBlankTitle() {
        assertThrows(InvalidTaskException.class,
                () -> service.createTask("   ", "desc", TaskPriority.LOW, null));
    }

    @Test
    void newTaskStartsAsTodo() {
        Task t = service.createTask("Task", "desc", TaskPriority.MEDIUM, LocalDate.now());
        assertEquals(TaskStatus.TODO, t.getStatus());
    }

    @Test
    void updateStatusPersistsChange() {
        Task t = service.createTask("Task", "desc", TaskPriority.MEDIUM, null);
        service.updateStatus(t.getId(), TaskStatus.COMPLETED);
        assertEquals(TaskStatus.COMPLETED, service.getById(t.getId()).getStatus());
    }

    @Test
    void deleteTaskRemovesFromRepository() {
        Task t = service.createTask("Task", "desc", TaskPriority.LOW, null);
        service.deleteTask(t.getId());
        assertThrows(TaskNotFoundException.class, () -> service.getById(t.getId()));
    }

    @Test
    void deletingNonexistentTaskThrows() {
        assertThrows(TaskNotFoundException.class, () -> service.deleteTask(999));
    }

    @Test
    void searchMatchesTitleCaseInsensitively() {
        service.createTask("Write Report", "quarterly", TaskPriority.HIGH, null);
        service.createTask("Buy Groceries", "milk, eggs", TaskPriority.LOW, null);
        List<Task> results = service.search("report");
        assertEquals(1, results.size());
        assertEquals("Write Report", results.get(0).getTitle());
    }

    @Test
    void filterByPriorityReturnsOnlyMatching() {
        service.createTask("A", "", TaskPriority.HIGH, null);
        service.createTask("B", "", TaskPriority.LOW, null);
        assertEquals(1, service.filterByPriority(TaskPriority.HIGH).size());
    }

    @Test
    void dashboardCountsReflectStatuses() {
        Task t1 = service.createTask("A", "", TaskPriority.LOW, null);
        service.createTask("B", "", TaskPriority.LOW, null);
        service.updateStatus(t1.getId(), TaskStatus.COMPLETED);

        TaskService.DashboardStats stats = service.dashboard();
        assertEquals(2, stats.total());
        assertEquals(1, stats.completed());
        assertEquals(1, stats.pending());
    }
}
