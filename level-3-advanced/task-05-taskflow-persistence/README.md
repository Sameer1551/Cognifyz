# Task 05 — TaskFlow Persistence

**Level:** Advanced
**Objective:** Implement file storage for tasks to enable saving and loading from a text file.

## Run it
```bash
mvn -pl level-3-advanced/task-05-taskflow-persistence -am package
java -jar level-3-advanced/task-05-taskflow-persistence/target/task-05-taskflow-persistence-1.0.0.jar
```

## Design notes
This module contributes only a `FileTaskRepository` and a `TaskFileMapper`; all domain and business logic comes from `taskflow-core`. By injecting a file-backed repository instead of an in-memory one, we added persistent storage without modifying a single line of business logic from the shared core library.

## Tests
```bash
mvn -pl level-3-advanced/task-05-taskflow-persistence test
```

## Screenshot
![screenshot](../../docs/screenshots/task-05.png)
