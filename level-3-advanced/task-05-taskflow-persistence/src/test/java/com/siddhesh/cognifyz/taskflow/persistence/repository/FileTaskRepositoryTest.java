package com.siddhesh.cognifyz.taskflow.persistence.repository;

import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.model.TaskPriority;
import com.siddhesh.cognifyz.taskflow.model.TaskStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileTaskRepositoryTest {

    @Test
    void savedTaskSurvivesRepositoryRestart(@TempDir Path tempDir) throws Exception {
        Path dataFile = tempDir.resolve("tasks.txt");

        // First "run" of the application
        FileTaskRepository first = new FileTaskRepository(dataFile);
        Task created = first.save(new Task(first.nextId(), "Persisted Task", "desc",
                TaskPriority.HIGH, TaskStatus.TODO, null));

        // Simulate a full application restart by constructing a brand-new repository
        // instance against the same file, exactly like re-launching the app would.
        FileTaskRepository second = new FileTaskRepository(dataFile);
        Task reloaded = second.findById(created.getId()).orElseThrow();

        assertEquals("Persisted Task", reloaded.getTitle());
        assertEquals(TaskPriority.HIGH, reloaded.getPriority());
    }

    @Test
    void malformedLinesAreSkippedNotFatal(@TempDir Path tempDir) throws Exception {
        Path dataFile = tempDir.resolve("tasks.txt");
        Files.writeString(dataFile, "this-is-not-a-valid-record\n");

        FileTaskRepository repo = new FileTaskRepository(dataFile);
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void deleteRemovesTaskFromDiskAcrossRestarts(@TempDir Path tempDir) throws Exception {
        Path dataFile = tempDir.resolve("tasks.txt");
        FileTaskRepository first = new FileTaskRepository(dataFile);
        Task t = first.save(new Task(first.nextId(), "Temp", "desc", TaskPriority.LOW, TaskStatus.TODO, null));
        first.deleteById(t.getId());

        FileTaskRepository second = new FileTaskRepository(dataFile);
        assertTrue(second.findAll().isEmpty());
    }

    @Test
    void pipeCharacterInTitleIsEscapedAndRestoredCorrectly(@TempDir Path tempDir) throws Exception {
        Path dataFile = tempDir.resolve("tasks.txt");
        FileTaskRepository first = new FileTaskRepository(dataFile);
        first.save(new Task(first.nextId(), "Fix bug | edge case", "desc", TaskPriority.LOW, TaskStatus.TODO, null));

        FileTaskRepository second = new FileTaskRepository(dataFile);
        List<Task> all = second.findAll();
        assertEquals("Fix bug | edge case", all.get(0).getTitle());
    }
}
