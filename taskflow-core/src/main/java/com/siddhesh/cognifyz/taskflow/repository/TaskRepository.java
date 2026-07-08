package com.siddhesh.cognifyz.taskflow.repository;

import com.siddhesh.cognifyz.taskflow.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Storage abstraction. TaskService depends on this interface only — it never
 * knows or cares whether tasks live in a HashMap or a text file. Task 3
 * supplies an InMemoryTaskRepository; Task 5 supplies a FileTaskRepository.
 * Both live outside this module, in their own task folders.
 */
public interface TaskRepository {
    Task save(Task task);
    List<Task> findAll();
    Optional<Task> findById(int id);
    Task update(Task task);
    boolean deleteById(int id);
    int nextId();
}
