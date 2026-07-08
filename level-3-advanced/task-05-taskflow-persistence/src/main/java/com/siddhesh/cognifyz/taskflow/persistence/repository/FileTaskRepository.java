package com.siddhesh.cognifyz.taskflow.persistence.repository;

import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.persistence.exception.TaskPersistenceException;
import com.siddhesh.cognifyz.taskflow.repository.TaskRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * File-backed implementation of TaskRepository using java.nio.file (NIO.2).
 * Delegates all Task <-> text-line translation to TaskFileMapper so this
 * class only handles reading, writing, and caching.
 *
 * Strategy: keep an in-memory Map as a read cache for O(1) lookups, and
 * rewrite the entire file after every mutating operation. For a task list at
 * personal/team scale this trade-off (simplicity and correctness over
 * micro-optimized appends) is the right call, and it's documented here for
 * reviewers rather than left as an unexplained decision.
 */
public final class FileTaskRepository implements TaskRepository {

    private final Path filePath;
    private final TaskFileMapper mapper = new TaskFileMapper();
    private final Map<Integer, Task> cache = new LinkedHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);

    public FileTaskRepository(Path filePath) {
        this.filePath = filePath;
        initializeStorage();
        load();
    }

    private void initializeStorage() {
        try {
            Path parent = filePath.toAbsolutePath().getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            if (!Files.exists(filePath)) {
                Files.createFile(filePath);
            }
        } catch (IOException e) {
            throw new TaskPersistenceException("Could not initialize storage at " + filePath, e);
        }
    }

    private void load() {
        List<String> lines;
        try {
            lines = Files.readAllLines(filePath);
        } catch (IOException e) {
            throw new TaskPersistenceException("Could not read tasks from " + filePath, e);
        }

        int maxId = 0;
        int malformedCount = 0;
        for (String line : lines) {
            if (line.isBlank()) continue;
            try {
                Task task = mapper.deserialize(line);
                cache.put(task.getId(), task);
                maxId = Math.max(maxId, task.getId());
            } catch (RuntimeException e) {
                // Skip malformed records rather than crashing the whole application on startup.
                malformedCount++;
            }
        }
        if (malformedCount > 0) {
            System.out.println("[!] Skipped " + malformedCount + " malformed record(s) in " + filePath);
        }
        idGenerator.set(maxId + 1);
    }

    private void persist() {
        List<String> lines = cache.values().stream()
                .map(mapper::serialize)
                .collect(Collectors.toList());
        try {
            Files.write(filePath, lines);
        } catch (IOException e) {
            throw new TaskPersistenceException("Could not write tasks to " + filePath, e);
        }
    }

    @Override
    public Task save(Task task) {
        cache.put(task.getId(), task);
        persist();
        return task;
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(cache.values());
    }

    @Override
    public Optional<Task> findById(int id) {
        return Optional.ofNullable(cache.get(id));
    }

    @Override
    public Task update(Task task) {
        if (!cache.containsKey(task.getId())) {
            throw new NoSuchElementException("Task " + task.getId() + " does not exist.");
        }
        cache.put(task.getId(), task);
        persist();
        return task;
    }

    @Override
    public boolean deleteById(int id) {
        boolean removed = cache.remove(id) != null;
        if (removed) {
            persist();
        }
        return removed;
    }

    @Override
    public int nextId() {
        return idGenerator.getAndIncrement();
    }

    public int size() {
        return cache.size();
    }
}
