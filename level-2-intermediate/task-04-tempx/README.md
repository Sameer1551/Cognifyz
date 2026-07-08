# Task 04 — TempX

**Level:** Intermediate
**Objective:** Enable users to input temperatures and choose the conversion direction between Fahrenheit and Celsius.

## Run it
```bash
mvn -pl level-2-intermediate/task-04-tempx -am package
java -jar level-2-intermediate/task-04-tempx/target/task-04-tempx-1.0.0.jar
```

## Design notes
TempX features a clean separation between the conversion logic (`TemperatureConverter`) and the application execution. The conversion logic is covered by parameterized JUnit tests to ensure high test coverage over various edge cases, including boiling and freezing points.

## Tests
```bash
mvn -pl level-2-intermediate/task-04-tempx test
```

## Screenshot
![screenshot](../../docs/screenshots/task-04.png)
