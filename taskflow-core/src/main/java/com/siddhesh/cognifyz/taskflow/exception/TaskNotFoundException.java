package com.siddhesh.cognifyz.taskflow.exception;

public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(int id) {
        super("No task found with ID #" + id);
    }
}
