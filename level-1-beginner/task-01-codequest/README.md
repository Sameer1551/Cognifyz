# Task 01 — CodeQuest

**Level:** Beginner
**Objective:** Implement a simple game using conditional statements for game logic.

## Run it
```bash
mvn -pl level-1-beginner/task-01-codequest -am package
java -jar level-1-beginner/task-01-codequest/target/task-01-codequest-1.0.0.jar
```

## Design notes
CodeQuest is an interactive, text-based developer quiz game. It encapsulates the core logic inside a `ScoreManager` and uses `Difficulty` enums to manage point multipliers. The user input is handled via the shared `InputReader` from the `cognifyz-common` library, ensuring robust validation.

## Tests
```bash
mvn -pl level-1-beginner/task-01-codequest test
```

## Screenshot
![screenshot](../../docs/screenshots/task-01.png)
