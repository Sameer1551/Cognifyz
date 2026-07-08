package com.siddhesh.cognifyz.taskflow.ui;

import com.siddhesh.cognifyz.common.ui.AnsiColors;
import com.siddhesh.cognifyz.common.ui.Banner;
import com.siddhesh.cognifyz.common.ui.Symbols;
import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.service.TaskService;

import java.util.List;

public final class ConsoleUI {

    public void printHeader(String appName, String subtitle) {
        Banner.print(appName, subtitle);
    }

    public void printDashboard(TaskService.DashboardStats stats) {
        System.out.println("\nDASHBOARD\n");
        System.out.println("Total Tasks        " + stats.total());
        System.out.println("Completed          " + stats.completed());
        System.out.println("In Progress        " + stats.inProgress());
        System.out.println("Pending            " + stats.pending());
        System.out.println(Symbols.RULE);
    }

    public void printMenu() {
        System.out.println("\n[1] Create Task");
        System.out.println("[2] View Tasks");
        System.out.println("[3] Update Task");
        System.out.println("[4] Delete Task");
        System.out.println("[5] Search Tasks");
        System.out.println("[6] Filter Tasks");
        System.out.println("[7] Dashboard");
        System.out.println("[0] Exit");
    }

    public void printTaskTable(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println(AnsiColors.warn("No tasks found."));
            return;
        }
        System.out.printf("%-4s %-28s %-10s %-12s %-12s%n", "ID", "TITLE", "PRIORITY", "STATUS", "DUE");
        System.out.println(Symbols.RULE);
        for (Task t : tasks) {
            String due = t.getDueDate() == null ? "-" : t.getDueDate().toString();
            System.out.printf("%-4d %-28s %-10s %-12s %-12s%n",
                    t.getId(), truncate(t.getTitle(), 28), t.getPriority(), t.getStatus(), due);
        }
    }

    private String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max - 3) + "...";
    }

    public void success(String message) { System.out.println(AnsiColors.success(Symbols.OK + " " + message)); }
    public void error(String message) { System.out.println(AnsiColors.error(Symbols.FAIL + " " + message)); }
    public void warn(String message) { System.out.println(AnsiColors.warn(Symbols.WARN + " " + message)); }
}
