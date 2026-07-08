package com.siddhesh.cognifyz.taskflow.crud.repository;

import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.repository.TaskRepository;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class InMemoryTaskRepository implements TaskRepository {

    private final Map<Integer, Task> store = new LinkedHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);

    @Override
    public Task save(Task task) {
        store.put(task.getId(), task);
        return task;
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public Optional<Task> findById(int id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Task update(Task task) {
        if (!store.containsKey(task.getId())) {
            throw new NoSuchElementException("Task " + task.getId() + " does not exist.");
        }
        store.put(task.getId(), task);
        return task;
    }

    @Override
    public boolean deleteById(int id) {
        return store.remove(id) != null;
    }

    @Override
    public int nextId() {
        return idGenerator.getAndIncrement();
    }
}
