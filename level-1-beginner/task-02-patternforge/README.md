# Task 02 — PatternForge

**Level:** Beginner
**Objective:** Utilize loops to control the structure of number patterns.

## Run it
```bash
mvn -pl level-1-beginner/task-02-patternforge -am package
java -jar level-1-beginner/task-02-patternforge/target/task-02-patternforge-1.0.0.jar
```

## Design notes
PatternForge uses polymorphism via a `Pattern` interface. Each pattern class implements `generate(int value)` where the parameter strictly corresponds to what the pattern naturally requires (e.g., number of rows, or the base number for a multiplication table), which is exposed by `inputLabel()`.

## Tests
```bash
mvn -pl level-1-beginner/task-02-patternforge test
```

## Screenshot
![screenshot](../../docs/screenshots/task-02.png)
