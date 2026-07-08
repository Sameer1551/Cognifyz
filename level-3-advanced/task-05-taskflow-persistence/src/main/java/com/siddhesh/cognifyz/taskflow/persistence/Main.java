package com.siddhesh.cognifyz.taskflow.persistence;

import com.siddhesh.cognifyz.common.io.InputReader;
import com.siddhesh.cognifyz.common.ui.AnsiColors;
import com.siddhesh.cognifyz.taskflow.controller.TaskController;
import com.siddhesh.cognifyz.taskflow.persistence.exception.TaskPersistenceException;
import com.siddhesh.cognifyz.taskflow.persistence.repository.FileTaskRepository;
import com.siddhesh.cognifyz.taskflow.service.TaskService;
import com.siddhesh.cognifyz.taskflow.ui.ConsoleUI;

import java.nio.file.Path;
import java.util.Scanner;

public final class Main {

    private static final Path DATA_FILE = Path.of("data", "tasks.txt");

    public static void main(String[] args) {
        System.out.println("TASKFLOW v2.0\n");
        System.out.println("Initializing application...\n");

        FileTaskRepository repository;
        try {
            repository = new FileTaskRepository(DATA_FILE);
            System.out.println(AnsiColors.success("[\u2713] Configuration loaded"));
            System.out.println(AnsiColors.success("[\u2713] Storage directory verified"));
            System.out.println(AnsiColors.success("[\u2713] Task database loaded"));
            System.out.println(AnsiColors.success("[\u2713] " + repository.size() + " task(s) restored"));
        } catch (TaskPersistenceException e) {
            System.out.println(AnsiColors.error("[\u2717] Failed to initialize storage: " + e.getMessage()));
            System.out.println(AnsiColors.error("Application cannot continue. Check file permissions at "
                    + DATA_FILE.toAbsolutePath()));
            return;
        }

        System.out.println("\nApplication ready.\n");

        Scanner scanner = new Scanner(System.in);
        InputReader input = new InputReader(scanner);
        ConsoleUI ui = new ConsoleUI();
        TaskService service = new TaskService(repository);
        TaskController controller = new TaskController(service, ui, input);

        controller.run("TASKFLOW", "TASK MANAGEMENT SYSTEM  v2.0  \u00B7  Persistent File Storage");
    }
}
