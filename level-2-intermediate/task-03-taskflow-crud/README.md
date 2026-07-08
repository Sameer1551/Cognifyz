# Task 03 — TaskFlow CRUD

**Level:** Intermediate
**Objective:** Implement Create, Read, Update, and Delete operations using arrays or lists for data storage.

## Run it
```bash
mvn -pl level-2-intermediate/task-03-taskflow-crud -am package
java -jar level-2-intermediate/task-03-taskflow-crud/target/task-03-taskflow-crud-1.0.0.jar
```

## Design notes
This module contributes only an `InMemoryTaskRepository` (backed by a Java `List`); all domain and business logic (like `TaskService` and `ConsoleUI`) is imported directly from the shared `taskflow-core` module. This perfectly demonstrates the Dependency Inversion Principle.

## Tests
```bash
mvn -pl level-2-intermediate/task-03-taskflow-crud test
```

## Screenshot
![screenshot](../../docs/screenshots/task-03.png)
