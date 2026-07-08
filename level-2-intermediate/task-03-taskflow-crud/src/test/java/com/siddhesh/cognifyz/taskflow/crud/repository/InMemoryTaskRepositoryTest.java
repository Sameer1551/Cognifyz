package com.siddhesh.cognifyz.taskflow.crud.repository;

import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.model.TaskPriority;
import com.siddhesh.cognifyz.taskflow.model.TaskStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryTaskRepositoryTest {

    @Test
    void savedTaskIsRetrievableById() {
        InMemoryTaskRepository repo = new InMemoryTaskRepository();
        Task saved = repo.save(new Task(repo.nextId(), "Test", "desc", TaskPriority.LOW, TaskStatus.TODO, null));
        assertEquals("Test", repo.findById(saved.getId()).orElseThrow().getTitle());
    }

    @Test
    void deleteRemovesTask() {
        InMemoryTaskRepository repo = new InMemoryTaskRepository();
        Task saved = repo.save(new Task(repo.nextId(), "Test", "desc", TaskPriority.LOW, TaskStatus.TODO, null));
        assertTrue(repo.deleteById(saved.getId()));
        assertTrue(repo.findById(saved.getId()).isEmpty());
    }

    @Test
    void nextIdIncrementsAcrossCalls() {
        InMemoryTaskRepository repo = new InMemoryTaskRepository();
        assertEquals(1, repo.nextId());
        assertEquals(2, repo.nextId());
    }
}
