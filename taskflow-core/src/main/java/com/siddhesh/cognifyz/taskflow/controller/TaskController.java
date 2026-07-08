package com.siddhesh.cognifyz.taskflow.controller;

import com.siddhesh.cognifyz.common.io.InputReader;
import com.siddhesh.cognifyz.taskflow.exception.InvalidTaskException;
import com.siddhesh.cognifyz.taskflow.exception.TaskNotFoundException;
import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.model.TaskPriority;
import com.siddhesh.cognifyz.taskflow.model.TaskStatus;
import com.siddhesh.cognifyz.taskflow.service.TaskService;
import com.siddhesh.cognifyz.taskflow.ui.ConsoleUI;

import java.time.LocalDate;

/** Orchestrates ConsoleUI <-> TaskService. Shipped once in taskflow-core, consumed unmodified by Task 3 and Task 5. */
public final class TaskController {

    private final TaskService service;
    private final ConsoleUI ui;
    private final InputReader input;

    public TaskController(TaskService service, ConsoleUI ui, InputReader input) {
        this.service = service;
        this.ui = ui;
        this.input = input;
    }

    public void run(String appName, String subtitle) {
        ui.printHeader(appName, subtitle);
        boolean running = true;
        while (running) {
            ui.printDashboard(service.dashboard());
            ui.printMenu();
            int choice = input.readInt("\nSelect > ", 0, 7);
            try {
                switch (choice) {
                    case 1 -> createTask();
                    case 2 -> viewTasks();
                    case 3 -> updateTask();
                    case 4 -> deleteTask();
                    case 5 -> searchTasks();
                    case 6 -> filterTasks();
                    case 7 -> { /* dashboard already shown above the menu each loop */ }
                    case 0 -> running = false;
                }
            } catch (InvalidTaskException | TaskNotFoundException e) {
                ui.error(e.getMessage());
            }
        }
        System.out.println("\nGoodbye!");
    }

    private void createTask() {
        System.out.println("\nCREATE NEW TASK\n");
        String title = input.readNonEmptyString("Title       > ");
        String description = input.readLine("Description > ");
        TaskPriority priority = choosePriority();
        LocalDate dueDate = input.readDate("Due Date [yyyy-MM-dd] (blank = none) > ", true);

        Task task = service.createTask(title, description, priority, dueDate);
        ui.success("Task created successfully. Task ID: #" + task.getId());
    }

    private void viewTasks() {
        System.out.println();
        ui.printTaskTable(service.listAll());
    }

    private void updateTask() {
        int id = input.readInt("\nTask ID to update > ", 0, Integer.MAX_VALUE);
        Task existing = service.getById(id); // throws TaskNotFoundException if absent

        System.out.println("[1] Title  [2] Description  [3] Priority  [4] Status  [5] Due Date");
        int field = input.readInt("Field to update > ", 1, 5);
        switch (field) {
            case 1 -> service.updateTitle(id, input.readNonEmptyString("New Title > "));
            case 2 -> service.updateDescription(id, input.readLine("New Description > "));
            case 3 -> service.updatePriority(id, choosePriority());
            case 4 -> service.updateStatus(id, chooseStatus());
            case 5 -> service.updateDueDate(id, input.readDate("New Due Date [yyyy-MM-dd] > ", true));
        }
        ui.success("Task #" + existing.getId() + " updated.");
    }

    private void deleteTask() {
        int id = input.readInt("\nTask ID to delete > ", 0, Integer.MAX_VALUE);
        service.deleteTask(id);
        ui.success("Task #" + id + " deleted.");
    }

    private void searchTasks() {
        String keyword = input.readNonEmptyString("\nSearch keyword > ");
        ui.printTaskTable(service.search(keyword));
    }

    private void filterTasks() {
        System.out.println("\n[1] By Priority  [2] By Status");
        int mode = input.readInt("> ", 1, 2);
        if (mode == 1) {
            ui.printTaskTable(service.filterByPriority(choosePriority()));
        } else {
            ui.printTaskTable(service.filterByStatus(chooseStatus()));
        }
    }

    private TaskPriority choosePriority() {
        System.out.println("[1] LOW  [2] MEDIUM  [3] HIGH  [4] CRITICAL");
        int choice = input.readInt("Priority > ", 1, 4);
        return TaskPriority.values()[choice - 1];
    }

    private TaskStatus chooseStatus() {
        System.out.println("[1] TODO  [2] IN_PROGRESS  [3] COMPLETED");
        int choice = input.readInt("Status > ", 1, 3);
        return TaskStatus.values()[choice - 1];
    }
}
