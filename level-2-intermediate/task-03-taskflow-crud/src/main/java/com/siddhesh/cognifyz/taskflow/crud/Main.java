package com.siddhesh.cognifyz.taskflow.crud;

import com.siddhesh.cognifyz.common.io.InputReader;
import com.siddhesh.cognifyz.taskflow.controller.TaskController;
import com.siddhesh.cognifyz.taskflow.crud.repository.InMemoryTaskRepository;
import com.siddhesh.cognifyz.taskflow.service.TaskService;
import com.siddhesh.cognifyz.taskflow.ui.ConsoleUI;

import java.util.Scanner;

public final class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InputReader input = new InputReader(scanner);
        ConsoleUI ui = new ConsoleUI();

        TaskService service = new TaskService(new InMemoryTaskRepository());
        TaskController controller = new TaskController(service, ui, input);

        controller.run("TASKFLOW", "TASK MANAGEMENT SYSTEM  v1.0  \u00B7  In-Memory Storage");
    }
}
