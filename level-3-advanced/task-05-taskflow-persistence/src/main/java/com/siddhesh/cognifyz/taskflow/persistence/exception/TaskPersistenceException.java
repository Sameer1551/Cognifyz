package com.siddhesh.cognifyz.taskflow.persistence.exception;

/** Unchecked wrapper around IOException so it fits the TaskRepository interface without checked-exception noise. */
public class TaskPersistenceException extends RuntimeException {
    public TaskPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
