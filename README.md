# Cognifyz Software Development Internship Portfolio

Welcome to my portfolio repository for the **Cognifyz Software Development Internship**. This repository contains solutions for all 6 assigned software development tasks, spanning from beginner to advanced levels.

The project is structured as a **portfolio-grade, multi-module Maven reactor**, ensuring code reusability, dependency inversion, and clean architecture across all tasks. Spring Boot was intentionally omitted per the project requirements to demonstrate strong foundational Java, OOP, and raw I/O skills.

## Architecture

The workspace is organized into a parent Maven project containing several sub-modules:
- **`common`**: A shared library containing robust utilities for terminal input handling, UI formatting, and validation.
- **`taskflow-core`**: The domain and service layer for the Task Management System (used in Tasks 3 and 5), providing a flexible, storage-agnostic API.
- **`level-1-beginner`**: Contains simple logic and loop-based applications.
- **`level-2-intermediate`**: Contains console CRUD applications and utility tools.
- **`level-3-advanced`**: Contains persistent file I/O applications and web scrapers.

## Prerequisites
- **Java**: JDK 17 or higher
- **Maven**: Apache Maven 3.8+ (Used for building the project)

## Build Instructions
To compile and package the entire portfolio into executable JAR files, run the following command from the root directory:

```bash
mvn clean package
```

*(Note: The build process uses the `maven-shade-plugin` to generate standalone "fat" JARs for each task, meaning no external classpath configurations are required to run them.)*

---

## Running the Tasks

After building the project, you can run each task interactively using the `java -jar` command from the root directory.

### Level 1: Beginner

**Task 1: CodeQuest (Text-Based Game)**
A terminal-based logic and quiz adventure game using robust conditional statements.
```bash
java -jar level-1-beginner\task-01-codequest\target\task-01-codequest-1.0.0.jar
```

**Task 2: PatternForge (Number Patterns)**
An ASCII art generator that utilizes loops to dynamically build and print complex number and star patterns.
```bash
java -jar level-1-beginner\task-02-patternforge\target\task-02-patternforge-1.0.0.jar
```

### Level 2: Intermediate

**Task 3: TaskFlow CRUD (In-Memory Task Manager)**
A comprehensive console application for managing tasks (Create, Read, Update, Delete) utilizing an in-memory repository architecture.
```bash
java -jar level-2-intermediate\task-03-taskflow-crud\target\task-03-taskflow-crud-1.0.0.jar

```

**Task 4: TempX (Temperature Converter)**
A utility for seamless conversions between Celsius and Fahrenheit, complete with climate classifications.
```bash
java -jar level-2-intermediate\task-04-tempx\target\task-04-tempx-1.0.0.jar
```

### Level 3: Advanced

**Task 5: TaskFlow Persistence (File I/O Task Manager)**
An extension of Task 3 that replaces the in-memory repository with a persistent File I/O system, ensuring tasks survive application restarts. Data is saved to the `data/` directory.
```bash
java -jar level-3-advanced\task-05-taskflow-persistence\target\task-05-taskflow-persistence-1.0.0.jar
```

**Task 6: ScrapeSphere (Web Scraper)**
An interactive web scraping tool built with Jsoup. It dynamically connects to web sources, parses HTML, and extracts structured data (e.g., quotes and authors).
```bash
java -jar level-3-advanced\task-06-scrapesphere\target\task-06-scrapesphere-1.0.0.jar
```

---
*Developed for the Cognifyz Technologies Internship Program.*
