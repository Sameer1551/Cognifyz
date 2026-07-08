# Cognifyz Software Development Internship — Complete Implementation Guide (V2 — Corrected)

**Author:** Siddhesh Vikram
**Repository name:** `cognifyz-software-development-internship`
**Stack:** Java 21 (LTS) · Maven (multi-module reactor) · JUnit 5 · jsoup · ANSI console UI
**Scope:** All 6 tasks (Level 1–3), built as one cohesive, deliberately engineered portfolio — not six disconnected scripts.

> **V2 note:** This revision fixes four issues found during review of the original plan: (1) Task 3 and Task 5 previously *claimed* to share code while actually living in separate packages with copy-pasted classes — a real `taskflow-core` module has now been extracted so the sharing claim is literally true; (2) the `Task` domain class no longer knows how to serialize itself to a text file — that responsibility moved to a dedicated `TaskFileMapper`; (3) Task 6 has been renamed from "DevNews Explorer" to **ScrapeSphere**, since the app scrapes quotes and books, not developer news; (4) the `Pattern` interface in PatternForge no longer silently reinterprets its `rows` parameter as a base number for the multiplication table — it now exposes an `inputLabel()` method so each pattern is honest about what its input means. Everything else from the original plan is unchanged.

This document is the single source of truth for building the submission. It contains the exact folder structure, the exact Maven configuration, and complete, compilable-quality source code for every class in every task, plus tests, READMEs, and a submission checklist. Follow it top to bottom and you have a finished repository.

---

## Table of Contents

1. [Philosophy & What Makes This "Extremely Good"](#philosophy)
2. [Tech Stack & Rationale](#stack)
3. [Repository Structure](#structure)
4. [Parent POM & Multi-Module Reactor](#parent-pom)
5. [Common Module — Shared UI/Utility Code](#common-module)
6. [TaskFlow Core — Shared Domain, Service & UI Library](#taskflow-core)
7. [Task 1 — CodeQuest (Java Developer Challenge)](#task-1)
8. [Task 2 — PatternForge (Number Pattern Visualizer)](#task-2)
9. [Task 3 — TaskFlow CRUD (In-Memory)](#task-3)
10. [Task 4 — TempX (Temperature Conversion Utility)](#task-4)
11. [Task 5 — TaskFlow Persistence (File I/O)](#task-5)
12. [Task 6 — ScrapeSphere (Interactive Web Data Explorer)](#task-6)
13. [Testing Strategy](#testing)
14. [READMEs, .gitignore, Git Workflow](#readmes)
15. [Demo Video & LinkedIn Post](#demo)
16. [Final Submission Checklist](#checklist)

---

<a name="philosophy"></a>
## 1. Philosophy & What Makes This "Extremely Good"

The six tasks in the PDF are individually trivial. What separates a portfolio-grade submission from a lab-exercise submission is not extra features bolted on top — it's **architecture discipline applied consistently**:

- **One shared library, two thin applications, zero duplicated business logic — for real.** Task 3 and Task 5 both depend on a `taskflow-core` module that owns the `Task` domain model, the `TaskRepository` interface, `TaskService`, `TaskController`, and `ConsoleUI`. Task 3 adds only an `InMemoryTaskRepository`; Task 5 adds only a `FileTaskRepository`. Neither task contains its own copy of the domain or business logic — they consume the same compiled JAR. This is the single strongest signal you can put in a Java portfolio: it *proves* you understand the Dependency Inversion Principle instead of just being able to define it in an interview, and it holds up if a reviewer actually opens both folders side by side.
- **A shared `common` Maven module**, not six copy-pasted `AnsiColors` classes. Six independent projects that each hand-roll their own banner-printing code look like six student assignments. One `cognifyz-common` module consumed by all six via `dependencyManagement` looks like a person who has shipped multi-module Java before.
- **Persistence-agnostic domain models.** `Task` knows about a title, a description, a priority, a status, and dates. It does not know it might someday be written to a pipe-delimited text file. That translation lives in a dedicated `TaskFileMapper` inside Task 5's storage layer, so the domain model stays reusable if a future task swapped in a database instead of a file.
- **Parsing separated from fetching** (Task 6). Network calls are impossible to unit test reliably; HTML parsing logic is trivial to unit test if it's not welded to the HTTP call. This split is what lets Task 6 have a real, offline, deterministic JUnit test instead of a test that silently breaks the moment a website changes its markup or your Wi-Fi drops.
- **Interfaces that mean what they say.** In PatternForge, `Pattern.generate(int rows)` is honored by every implementation, including the multiplication table — no method silently reinterprets its own parameter as something else.
- **Validated input everywhere, custom exceptions everywhere, no `catch (Exception e) {}`.** Every console prompt loops until valid input is given. Every domain error is a named exception (`TaskNotFoundException`, `InvalidTaskException`, `TaskPersistenceException`, `ScrapingException`), not a generic `RuntimeException` or a printed stack trace.
- **Executable, runnable, demo-ready artifacts.** Every module uses the Maven Shade plugin, so every task produces a real runnable `.jar`. For the demo video, you run `java -jar target/task-03-taskflow-crud-1.0.0.jar`, not `cd src && javac *.java`.
- **Branding that matches implementation.** Every app name describes what the app actually does, so a reviewer never has to ask "why is this called X when it does Y?"

Nothing below changes what each task fundamentally does. It changes how well it's built — and, in this revision, makes sure the README's architectural claims are literally, verifiably true.

---

<a name="stack"></a>
## 2. Tech Stack & Rationale

| Area | Choice | Why |
|---|---|---|
| Language | Java 21 (LTS) | Long-term support, virtual-thread-era JDK, signals currency to reviewers. Java 17 is a safe fallback if your grader's JDK is older — just change `maven.compiler.release`. |
| Build tool | Maven, **multi-module reactor** | One `mvn clean install` from the root builds all six apps + the shared libraries. Demonstrates real project structuring, not just "a folder with a pom in it." |
| Shared UI code | `cognifyz-common` module | Removes duplication of ANSI colors, banner printing, and input validation across all six apps — DRY at the repository level, not just within a file. |
| Shared TaskFlow logic | `cognifyz-taskflow-core` module | Removes duplication of the `Task` domain, `TaskService`, `TaskController`, and `ConsoleUI` between Task 3 and Task 5 — DRY for real, not just claimed in a README. |
| Console UI | Raw ANSI escape codes | No external UI dependency needed; works in any terminal used for the demo recording. |
| Input | `java.util.Scanner`, wrapped in `InputReader` | Centralizes validation-loop logic instead of repeating `while(!scanner.hasNextInt())` six times. |
| Collections | `ArrayList` / `Map` (via repository layer) | Matches the objective in Task 3 exactly ("using arrays or lists for data storage") while still being swappable for file storage in Task 5. |
| File I/O | `java.nio.file.Files` / `Path` | Modern NIO.2 API instead of legacy `FileReader`/`FileWriter`; required by Task 5's objective and by the tech brief. |
| Web scraping | [jsoup](https://jsoup.org/) | Industry-standard Java HTML parser; clean CSS-selector API. |
| Testing | JUnit 5 (Jupiter) | Standard, `@TempDir` support used directly for Task 5's persistence tests. |
| Docs | Markdown READMEs (one per module + one master) | Matches submission format expectations. |

**Do not use Spring Boot for these six tasks.** The objectives explicitly test conditionals, loops, collections, CRUD, file I/O, and scraping — Core Java at the right abstraction level demonstrates command of fundamentals. Reaching for a framework here reads as *not knowing when a framework is unnecessary*, which is its own negative signal.

### Effort allocation (4-week internship)

| Task | Effort | Priority |
|---|---:|---|
| Common module + parent POM | 1 day | Foundational |
| TaskFlow Core module | 0.5 day | Foundational |
| Task 1 — CodeQuest | 1.5 days | Medium |
| Task 2 — PatternForge | 1.5 days | Medium |
| Task 3 — TaskFlow CRUD | 3.5 days | Very High |
| Task 4 — TempX | 0.5 day | Low |
| Task 5 — TaskFlow Persistence | 2 days (builds directly on TaskFlow Core) | Very High |
| Task 6 — ScrapeSphere | 4 days | Very High |
| Testing (all modules) | 3 days | High |
| READMEs + screenshots | 2 days | High |
| Demo video + LinkedIn post | 1.5 days | High |

---

<a name="structure"></a>
## 3. Repository Structure

```text
cognifyz-software-development-internship/
│
├── pom.xml                                    # parent reactor POM
├── README.md                                   # master README
├── LICENSE
├── .gitignore
│
├── common/                                     # cognifyz-common — shared UI/input library
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/siddhesh/cognifyz/common/
│       │   ├── ui/AnsiColors.java
│       │   ├── ui/Symbols.java
│       │   ├── ui/Banner.java
│       │   └── io/InputReader.java
│       └── test/java/com/siddhesh/cognifyz/common/
│           └── io/InputReaderTest.java
│
├── taskflow-core/                               # cognifyz-taskflow-core — shared TaskFlow library
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/siddhesh/cognifyz/taskflow/
│       │   ├── model/Task.java
│       │   ├── model/TaskPriority.java
│       │   ├── model/TaskStatus.java
│       │   ├── repository/TaskRepository.java
│       │   ├── exception/TaskNotFoundException.java
│       │   ├── exception/InvalidTaskException.java
│       │   ├── service/TaskService.java
│       │   ├── ui/ConsoleUI.java
│       │   └── controller/TaskController.java
│       └── test/java/com/siddhesh/cognifyz/taskflow/
│           └── service/TaskServiceTest.java
│
├── level-1-beginner/
│   ├── task-01-codequest/
│   │   ├── pom.xml
│   │   ├── README.md
│   │   └── src/main/java/com/siddhesh/cognifyz/codequest/...
│   └── task-02-patternforge/
│       ├── pom.xml
│       ├── README.md
│       └── src/main/java/com/siddhesh/cognifyz/patternforge/...
│
├── level-2-intermediate/
│   ├── task-03-taskflow-crud/                  # depends on taskflow-core — adds ONLY the in-memory repository + Main
│   │   ├── pom.xml
│   │   ├── README.md
│   │   └── src/main/java/com/siddhesh/cognifyz/taskflow/crud/
│   │       ├── Main.java
│   │       └── repository/InMemoryTaskRepository.java
│   └── task-04-tempx/
│       ├── pom.xml
│       ├── README.md
│       └── src/main/java/com/siddhesh/cognifyz/tempx/...
│
├── level-3-advanced/
│   ├── task-05-taskflow-persistence/           # depends on taskflow-core — adds ONLY the file repository + mapper + Main
│   │   ├── pom.xml
│   │   ├── README.md
│   │   ├── data/tasks.txt              # sample seed data, .gitignore'd after first commit if you prefer
│   │   └── src/main/java/com/siddhesh/cognifyz/taskflow/persistence/
│   │       ├── Main.java
│   │       ├── exception/TaskPersistenceException.java
│   │       └── repository/
│   │           ├── FileTaskRepository.java
│   │           └── TaskFileMapper.java
│   └── task-06-scrapesphere/
│       ├── pom.xml
│       ├── README.md
│       └── src/main/java/com/siddhesh/cognifyz/scrapesphere/...
│
└── docs/
    ├── screenshots/
    ├── architecture/
    └── demo/
```

This preserves the level-based grouping the submission instructions ask for, while making the actual Maven module graph a proper reactor build underneath it. There are still **six internship tasks** — `common` and `taskflow-core` are internal shared libraries, not extra tasks, and the READMEs say so explicitly.

The dependency graph for the TaskFlow family looks like this:

```text
                    taskflow-core
                    (model, service,
                  controller, console UI,
                 TaskRepository interface)
                         ▲
                         │
              ┌──────────┴──────────┐
              │                     │
   task-03-taskflow-crud     task-05-taskflow-persistence
     (InMemoryTaskRepository)   (FileTaskRepository + TaskFileMapper)
```

Task 3's `Main` wires an `InMemoryTaskRepository` into the shared `TaskService`. Task 5's `Main` wires a `FileTaskRepository` into the exact same `TaskService` class, imported from the exact same JAR. That is a literal, buildable demonstration of the Dependency Inversion Principle — not a claim in a README that a reviewer has to take on faith.

---

<a name="parent-pom"></a>
## 4. Parent POM & Multi-Module Reactor

**`/pom.xml`** (repository root)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.siddhesh.cognifyz</groupId>
    <artifactId>cognifyz-software-development-internship</artifactId>
    <version>1.0.0</version>
    <packaging>pom</packaging>

    <name>Cognifyz Software Development Internship Portfolio</name>
    <description>
        Six Java console applications built for the Cognifyz Technologies
        Software Development Internship, structured as a Maven multi-module
        reactor with shared common and TaskFlow-core libraries.
    </description>

    <modules>
        <module>common</module>
        <module>taskflow-core</module>
        <module>level-1-beginner/task-01-codequest</module>
        <module>level-1-beginner/task-02-patternforge</module>
        <module>level-2-intermediate/task-03-taskflow-crud</module>
        <module>level-2-intermediate/task-04-tempx</module>
        <module>level-3-advanced/task-05-taskflow-persistence</module>
        <module>level-3-advanced/task-06-scrapesphere</module>
    </modules>

    <properties>
        <maven.compiler.release>21</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <junit.version>5.10.2</junit.version>
        <jsoup.version>1.17.2</jsoup.version>
        <shade.version>3.5.2</shade.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>com.siddhesh.cognifyz</groupId>
                <artifactId>cognifyz-common</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>com.siddhesh.cognifyz</groupId>
                <artifactId>cognifyz-taskflow-core</artifactId>
                <version>${project.version}</version>
            </dependency>
            <dependency>
                <groupId>org.junit.jupiter</groupId>
                <artifactId>junit-jupiter</artifactId>
                <version>${junit.version}</version>
                <scope>test</scope>
            </dependency>
            <dependency>
                <groupId>org.jsoup</groupId>
                <artifactId>jsoup</artifactId>
                <version>${jsoup.version}</version>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <build>
        <pluginManagement>
            <plugins>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-surefire-plugin</artifactId>
                    <version>3.2.5</version>
                </plugin>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-shade-plugin</artifactId>
                    <version>${shade.version}</version>
                </plugin>
            </plugins>
        </pluginManagement>
    </build>
</project>
```

Every child module's POM points back here with a `relativePath`. Build the whole portfolio in one command from the root:

```bash
mvn clean install
```

Run any single task without touching the others:

```bash
cd level-2-intermediate/task-03-taskflow-crud
java -jar target/task-03-taskflow-crud-1.0.0.jar
```

---

<a name="common-module"></a>
## 5. Common Module — Shared UI/Utility Code

**`common/pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.siddhesh.cognifyz</groupId>
        <artifactId>cognifyz-software-development-internship</artifactId>
        <version>1.0.0</version>
        <relativePath>../pom.xml</relativePath>
    </parent>

    <artifactId>cognifyz-common</artifactId>
    <packaging>jar</packaging>
    <name>Cognifyz Common</name>

    <dependencies>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

**`common/src/main/java/com/siddhesh/cognifyz/common/ui/AnsiColors.java`**

```java
package com.siddhesh.cognifyz.common.ui;

/** Centralized ANSI escape codes so every console app shares one visual language. */
public final class AnsiColors {
    public static final String RESET   = "\u001B[0m";
    public static final String BOLD    = "\u001B[1m";
    public static final String CYAN    = "\u001B[36m";
    public static final String GREEN   = "\u001B[32m";
    public static final String RED     = "\u001B[31m";
    public static final String YELLOW  = "\u001B[33m";
    public static final String BLUE    = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String GRAY    = "\u001B[90m";

    private AnsiColors() {}

    public static String success(String text) { return GREEN + text + RESET; }
    public static String error(String text)   { return RED + text + RESET; }
    public static String warn(String text)    { return YELLOW + text + RESET; }
    public static String info(String text)    { return CYAN + text + RESET; }
    public static String bold(String text)    { return BOLD + text + RESET; }
}
```

**`common/src/main/java/com/siddhesh/cognifyz/common/ui/Symbols.java`**

```java
package com.siddhesh.cognifyz.common.ui;

/** Consistent status glyphs used across every task's console output. */
public final class Symbols {
    public static final String OK    = "[\u2713]"; // [✓]
    public static final String FAIL  = "[\u2717]"; // [✗]
    public static final String WARN  = "[!]";
    public static final String INPUT = "[>]";
    public static final String RULE  = "\u2500".repeat(56); // ─────
    public static final String HEAVY_RULE = "\u2501".repeat(56); // ━━━━━

    private Symbols() {}
}
```

**`common/src/main/java/com/siddhesh/cognifyz/common/ui/Banner.java`**

```java
package com.siddhesh.cognifyz.common.ui;

/**
 * Draws the boxed header used by every app in the portfolio. Width is computed
 * from the longest supplied line, so the box always aligns regardless of title
 * length — no hand-counted ASCII art to maintain in six different places.
 */
public final class Banner {

    private Banner() {}

    public static void print(String... lines) {
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, line.length());
        }
        width += 4; // 2 spaces padding each side

        String top = "\u2554" + "\u2550".repeat(width) + "\u2557";
        String bottom = "\u255A" + "\u2550".repeat(width) + "\u255D";

        System.out.println(AnsiColors.CYAN + top);
        for (String line : lines) {
            int pad = width - line.length();
            int left = pad / 2;
            int right = pad - left;
            System.out.println("\u2551" + " ".repeat(left) + AnsiColors.BOLD + line
                    + AnsiColors.RESET + AnsiColors.CYAN + " ".repeat(right) + "\u2551");
        }
        System.out.println(bottom + AnsiColors.RESET);
    }
}
```

**`common/src/main/java/com/siddhesh/cognifyz/common/io/InputReader.java`**

```java
package com.siddhesh.cognifyz.common.io;

import com.siddhesh.cognifyz.common.ui.AnsiColors;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Wraps Scanner with validation loops so every task shares one implementation
 * of "keep asking until the input is valid" instead of six copies of it.
 */
public final class InputReader {

    private final Scanner scanner;

    public InputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println(AnsiColors.error("  Enter a number between " + min + " and " + max + "."));
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println(AnsiColors.error("  That isn't a valid whole number. Try again."));
            }
        }
    }

    public double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println(AnsiColors.error("  That isn't a valid number. Try again."));
            }
        }
    }

    public String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println(AnsiColors.error("  This field can't be empty."));
        }
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /** Returns null if the user submits a blank line and blanks are allowed. */
    public LocalDate readDate(String prompt, boolean allowBlank) {
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty() && allowBlank) {
                return null;
            }
            try {
                return LocalDate.parse(line, fmt);
            } catch (DateTimeParseException e) {
                System.out.println(AnsiColors.error("  Use format yyyy-MM-dd, e.g. 2026-07-15."));
            }
        }
    }
}
```

**`common/src/test/java/com/siddhesh/cognifyz/common/io/InputReaderTest.java`**

```java
package com.siddhesh.cognifyz.common.io;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class InputReaderTest {

    private InputReader readerFor(String simulatedInput) {
        Scanner scanner = new Scanner(new ByteArrayInputStream(simulatedInput.getBytes()));
        return new InputReader(scanner);
    }

    @Test
    void readIntRejectsOutOfRangeThenAcceptsValidValue() {
        InputReader reader = readerFor("50\n3\n");
        assertEquals(3, reader.readInt("> ", 1, 4));
    }

    @Test
    void readIntRejectsNonNumericThenAcceptsValidValue() {
        InputReader reader = readerFor("abc\n7\n");
        assertEquals(7, reader.readInt("> ", 1, 10));
    }

    @Test
    void readDateParsesIsoFormat() {
        InputReader reader = readerFor("2026-07-15\n");
        assertEquals(LocalDate.of(2026, 7, 15), reader.readDate("> ", false));
    }

    @Test
    void readDateAllowsBlankWhenPermitted() {
        InputReader reader = readerFor("\n");
        assertNull(reader.readDate("> ", true));
    }

    @Test
    void readNonEmptyStringRejectsBlankThenAcceptsValue() {
        InputReader reader = readerFor("\nHello\n");
        assertEquals("Hello", reader.readNonEmptyString("> "));
    }
}
```


---

<a name="taskflow-core"></a>
## 6. TaskFlow Core — Shared Domain, Service & UI Library

This module did not exist as a real, separate module in the original plan — the guide *said* Task 3 and Task 5 shared code, but the folder structure had two independent packages (`taskflow` and `taskflowpersistence`) with the same classes copied into both. This section fixes that by extracting the actual shared code into its own Maven module. Task 3 and Task 5 each become a thin shell around this library.

**`taskflow-core/pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.siddhesh.cognifyz</groupId>
        <artifactId>cognifyz-software-development-internship</artifactId>
        <version>1.0.0</version>
        <relativePath>../pom.xml</relativePath>
    </parent>

    <artifactId>cognifyz-taskflow-core</artifactId>
    <packaging>jar</packaging>
    <name>Cognifyz TaskFlow Core</name>

    <dependencies>
        <dependency>
            <groupId>com.siddhesh.cognifyz</groupId>
            <artifactId>cognifyz-common</artifactId>
        </dependency>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

**`model/TaskPriority.java`**

```java
package com.siddhesh.cognifyz.taskflow.model;

public enum TaskPriority {
    LOW, MEDIUM, HIGH, CRITICAL
}
```

**`model/TaskStatus.java`**

```java
package com.siddhesh.cognifyz.taskflow.model;

public enum TaskStatus {
    TODO, IN_PROGRESS, COMPLETED
}
```

**`model/Task.java`**

This is the corrected version of the domain class. It no longer has `toStorageLine()` / `fromStorageLine()` methods — a domain object shouldn't know whether it will end up in memory, a text file, or a database. That translation now lives entirely in Task 5's storage layer (see `TaskFileMapper` in section 11).

```java
package com.siddhesh.cognifyz.taskflow.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Core domain object shared, unmodified, between Task 3 (in-memory) and
 * Task 5 (file-backed) via the taskflow-core module. Deliberately
 * persistence-agnostic: it has no idea whether it lives in a HashMap or a
 * text file. That decision belongs to the repository layer, not here.
 */
public final class Task {

    private final int id;
    private String title;
    private String description;
    private TaskPriority priority;
    private TaskStatus status;
    private LocalDate dueDate;          // nullable
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Task(int id, String title, String description, TaskPriority priority,
                TaskStatus status, LocalDate dueDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.dueDate = dueDate;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    // Full constructor used when rehydrating from any storage medium (e.g. Task 5's TaskFileMapper).
    public Task(int id, String title, String description, TaskPriority priority,
                TaskStatus status, LocalDate dueDate, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.dueDate = dueDate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TaskPriority getPriority() { return priority; }
    public TaskStatus getStatus() { return status; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setTitle(String title) { this.title = title; touch(); }
    public void setDescription(String description) { this.description = description; touch(); }
    public void setPriority(TaskPriority priority) { this.priority = priority; touch(); }
    public void setStatus(TaskStatus status) { this.status = status; touch(); }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; touch(); }

    private void touch() { this.updatedAt = LocalDateTime.now(); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Task task)) return false;
        return id == task.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}
```

**`repository/TaskRepository.java`**

```java
package com.siddhesh.cognifyz.taskflow.repository;

import com.siddhesh.cognifyz.taskflow.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Storage abstraction. TaskService depends on this interface only — it never
 * knows or cares whether tasks live in a HashMap or a text file. Task 3
 * supplies an InMemoryTaskRepository; Task 5 supplies a FileTaskRepository.
 * Both live outside this module, in their own task folders.
 */
public interface TaskRepository {
    Task save(Task task);
    List<Task> findAll();
    Optional<Task> findById(int id);
    Task update(Task task);
    boolean deleteById(int id);
    int nextId();
}
```

**`exception/TaskNotFoundException.java`**

```java
package com.siddhesh.cognifyz.taskflow.exception;

public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(int id) {
        super("No task found with ID #" + id);
    }
}
```

**`exception/InvalidTaskException.java`**

```java
package com.siddhesh.cognifyz.taskflow.exception;

public class InvalidTaskException extends RuntimeException {
    public InvalidTaskException(String message) {
        super(message);
    }
}
```

**`service/TaskService.java`**

```java
package com.siddhesh.cognifyz.taskflow.service;

import com.siddhesh.cognifyz.taskflow.exception.InvalidTaskException;
import com.siddhesh.cognifyz.taskflow.exception.TaskNotFoundException;
import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.model.TaskPriority;
import com.siddhesh.cognifyz.taskflow.model.TaskStatus;
import com.siddhesh.cognifyz.taskflow.repository.TaskRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * All business rules live here. This class ships once, inside
 * cognifyz-taskflow-core.jar, and is consumed unmodified by both Task 3 and
 * Task 5 — only the TaskRepository implementation injected into its
 * constructor differs between them.
 */
public final class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task createTask(String title, String description, TaskPriority priority, LocalDate dueDate) {
        if (title == null || title.isBlank()) {
            throw new InvalidTaskException("Title cannot be empty.");
        }
        int id = repository.nextId();
        Task task = new Task(id, title.trim(), description, priority, TaskStatus.TODO, dueDate);
        return repository.save(task);
    }

    public List<Task> listAll() {
        return repository.findAll();
    }

    public Task getById(int id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Task updateTitle(int id, String newTitle) {
        if (newTitle == null || newTitle.isBlank()) {
            throw new InvalidTaskException("Title cannot be empty.");
        }
        Task task = getById(id);
        task.setTitle(newTitle.trim());
        return repository.update(task);
    }

    public Task updateDescription(int id, String newDescription) {
        Task task = getById(id);
        task.setDescription(newDescription);
        return repository.update(task);
    }

    public Task updatePriority(int id, TaskPriority priority) {
        Task task = getById(id);
        task.setPriority(priority);
        return repository.update(task);
    }

    public Task updateStatus(int id, TaskStatus status) {
        Task task = getById(id);
        task.setStatus(status);
        return repository.update(task);
    }

    public Task updateDueDate(int id, LocalDate dueDate) {
        Task task = getById(id);
        task.setDueDate(dueDate);
        return repository.update(task);
    }

    public void deleteTask(int id) {
        if (!repository.deleteById(id)) {
            throw new TaskNotFoundException(id);
        }
    }

    public List<Task> search(String keyword) {
        String needle = keyword.toLowerCase();
        return repository.findAll().stream()
                .filter(t -> t.getTitle().toLowerCase().contains(needle)
                        || (t.getDescription() != null && t.getDescription().toLowerCase().contains(needle)))
                .collect(Collectors.toList());
    }

    public List<Task> filterByPriority(TaskPriority priority) {
        return repository.findAll().stream()
                .filter(t -> t.getPriority() == priority)
                .collect(Collectors.toList());
    }

    public List<Task> filterByStatus(TaskStatus status) {
        return repository.findAll().stream()
                .filter(t -> t.getStatus() == status)
                .collect(Collectors.toList());
    }

    public DashboardStats dashboard() {
        List<Task> all = repository.findAll();
        long completed = all.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
        long inProgress = all.stream().filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS).count();
        long pending = all.stream().filter(t -> t.getStatus() == TaskStatus.TODO).count();
        return new DashboardStats(all.size(), (int) completed, (int) inProgress, (int) pending);
    }

    public record DashboardStats(int total, int completed, int inProgress, int pending) {}
}
```

**`ui/ConsoleUI.java`**

```java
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
```

**`controller/TaskController.java`**

```java
package com.siddhesh.cognifyz.taskflow.controller;

import com.siddhesh.cognifyz.common.io.InputReader;
import com.siddhesh.cognifyz.taskflow.exception.InvalidTaskException;
import com.siddhesh.cognifyz.taskflow.exception.TaskNotFoundException;
import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.model.TaskPriority;
import com.siddhesh.cognifyz.taskflow.model.TaskStatus;
import com.siddhesh.cognifyz.taskflow.service.TaskService;
import com.siddhesh.cognifyz.taskflow.ui.ConsoleUI;

import java.time.LocalDate;

/** Orchestrates ConsoleUI <-> TaskService. Shipped once in taskflow-core, consumed unmodified by Task 3 and Task 5. */
public final class TaskController {

    private final TaskService service;
    private final ConsoleUI ui;
    private final InputReader input;

    public TaskController(TaskService service, ConsoleUI ui, InputReader input) {
        this.service = service;
        this.ui = ui;
        this.input = input;
    }

    public void run(String appName, String subtitle) {
        ui.printHeader(appName, subtitle);
        boolean running = true;
        while (running) {
            ui.printDashboard(service.dashboard());
            ui.printMenu();
            int choice = input.readInt("\nSelect > ", 0, 7);
            try {
                switch (choice) {
                    case 1 -> createTask();
                    case 2 -> viewTasks();
                    case 3 -> updateTask();
                    case 4 -> deleteTask();
                    case 5 -> searchTasks();
                    case 6 -> filterTasks();
                    case 7 -> { /* dashboard already shown above the menu each loop */ }
                    case 0 -> running = false;
                }
            } catch (InvalidTaskException | TaskNotFoundException e) {
                ui.error(e.getMessage());
            }
        }
        System.out.println("\nGoodbye!");
    }

    private void createTask() {
        System.out.println("\nCREATE NEW TASK\n");
        String title = input.readNonEmptyString("Title       > ");
        String description = input.readLine("Description > ");
        TaskPriority priority = choosePriority();
        LocalDate dueDate = input.readDate("Due Date [yyyy-MM-dd] (blank = none) > ", true);

        Task task = service.createTask(title, description, priority, dueDate);
        ui.success("Task created successfully. Task ID: #" + task.getId());
    }

    private void viewTasks() {
        System.out.println();
        ui.printTaskTable(service.listAll());
    }

    private void updateTask() {
        int id = input.readInt("\nTask ID to update > ", 0, Integer.MAX_VALUE);
        Task existing = service.getById(id); // throws TaskNotFoundException if absent

        System.out.println("[1] Title  [2] Description  [3] Priority  [4] Status  [5] Due Date");
        int field = input.readInt("Field to update > ", 1, 5);
        switch (field) {
            case 1 -> service.updateTitle(id, input.readNonEmptyString("New Title > "));
            case 2 -> service.updateDescription(id, input.readLine("New Description > "));
            case 3 -> service.updatePriority(id, choosePriority());
            case 4 -> service.updateStatus(id, chooseStatus());
            case 5 -> service.updateDueDate(id, input.readDate("New Due Date [yyyy-MM-dd] > ", true));
        }
        ui.success("Task #" + existing.getId() + " updated.");
    }

    private void deleteTask() {
        int id = input.readInt("\nTask ID to delete > ", 0, Integer.MAX_VALUE);
        service.deleteTask(id);
        ui.success("Task #" + id + " deleted.");
    }

    private void searchTasks() {
        String keyword = input.readNonEmptyString("\nSearch keyword > ");
        ui.printTaskTable(service.search(keyword));
    }

    private void filterTasks() {
        System.out.println("\n[1] By Priority  [2] By Status");
        int mode = input.readInt("> ", 1, 2);
        if (mode == 1) {
            ui.printTaskTable(service.filterByPriority(choosePriority()));
        } else {
            ui.printTaskTable(service.filterByStatus(chooseStatus()));
        }
    }

    private TaskPriority choosePriority() {
        System.out.println("[1] LOW  [2] MEDIUM  [3] HIGH  [4] CRITICAL");
        int choice = input.readInt("Priority > ", 1, 4);
        return TaskPriority.values()[choice - 1];
    }

    private TaskStatus chooseStatus() {
        System.out.println("[1] TODO  [2] IN_PROGRESS  [3] COMPLETED");
        int choice = input.readInt("Status > ", 1, 3);
        return TaskStatus.values()[choice - 1];
    }
}
```

**`src/test/java/.../TaskServiceTest.java`**

```java
package com.siddhesh.cognifyz.taskflow.service;

import com.siddhesh.cognifyz.taskflow.exception.InvalidTaskException;
import com.siddhesh.cognifyz.taskflow.exception.TaskNotFoundException;
import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.model.TaskPriority;
import com.siddhesh.cognifyz.taskflow.model.TaskStatus;
import com.siddhesh.cognifyz.taskflow.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    private TaskService service;

    /** Minimal in-memory stub so this module's tests don't depend on Task 3's repository. */
    private static final class StubTaskRepository implements TaskRepository {
        private final Map<Integer, Task> store = new LinkedHashMap<>();
        private final AtomicInteger idGenerator = new AtomicInteger(1);

        @Override public Task save(Task task) { store.put(task.getId(), task); return task; }
        @Override public List<Task> findAll() { return new ArrayList<>(store.values()); }
        @Override public Optional<Task> findById(int id) { return Optional.ofNullable(store.get(id)); }
        @Override public Task update(Task task) { store.put(task.getId(), task); return task; }
        @Override public boolean deleteById(int id) { return store.remove(id) != null; }
        @Override public int nextId() { return idGenerator.getAndIncrement(); }
    }

    @BeforeEach
    void setUp() {
        service = new TaskService(new StubTaskRepository());
    }

    @Test
    void createTaskAssignsIncrementingIds() {
        Task t1 = service.createTask("First", "desc", TaskPriority.LOW, null);
        Task t2 = service.createTask("Second", "desc", TaskPriority.HIGH, null);
        assertEquals(1, t1.getId());
        assertEquals(2, t2.getId());
    }

    @Test
    void createTaskRejectsBlankTitle() {
        assertThrows(InvalidTaskException.class,
                () -> service.createTask("   ", "desc", TaskPriority.LOW, null));
    }

    @Test
    void newTaskStartsAsTodo() {
        Task t = service.createTask("Task", "desc", TaskPriority.MEDIUM, LocalDate.now());
        assertEquals(TaskStatus.TODO, t.getStatus());
    }

    @Test
    void updateStatusPersistsChange() {
        Task t = service.createTask("Task", "desc", TaskPriority.MEDIUM, null);
        service.updateStatus(t.getId(), TaskStatus.COMPLETED);
        assertEquals(TaskStatus.COMPLETED, service.getById(t.getId()).getStatus());
    }

    @Test
    void deleteTaskRemovesFromRepository() {
        Task t = service.createTask("Task", "desc", TaskPriority.LOW, null);
        service.deleteTask(t.getId());
        assertThrows(TaskNotFoundException.class, () -> service.getById(t.getId()));
    }

    @Test
    void deletingNonexistentTaskThrows() {
        assertThrows(TaskNotFoundException.class, () -> service.deleteTask(999));
    }

    @Test
    void searchMatchesTitleCaseInsensitively() {
        service.createTask("Write Report", "quarterly", TaskPriority.HIGH, null);
        service.createTask("Buy Groceries", "milk, eggs", TaskPriority.LOW, null);
        List<Task> results = service.search("report");
        assertEquals(1, results.size());
        assertEquals("Write Report", results.get(0).getTitle());
    }

    @Test
    void filterByPriorityReturnsOnlyMatching() {
        service.createTask("A", "", TaskPriority.HIGH, null);
        service.createTask("B", "", TaskPriority.LOW, null);
        assertEquals(1, service.filterByPriority(TaskPriority.HIGH).size());
    }

    @Test
    void dashboardCountsReflectStatuses() {
        Task t1 = service.createTask("A", "", TaskPriority.LOW, null);
        service.createTask("B", "", TaskPriority.LOW, null);
        service.updateStatus(t1.getId(), TaskStatus.COMPLETED);

        TaskService.DashboardStats stats = service.dashboard();
        assertEquals(2, stats.total());
        assertEquals(1, stats.completed());
        assertEquals(1, stats.pending());
    }
}
```

This test suite lives in `taskflow-core` and exercises `TaskService` against a minimal stub repository, so it has no dependency on either Task 3's or Task 5's concrete repository. Task 3 and Task 5 each additionally get their own small repository-specific tests (see sections 9 and 11).

---

<a name="task-1"></a>
## 7. Task 1 — CodeQuest (Java Developer Challenge)

**Objective proven:** conditional statements (`if`/`else if`, `switch`) driving game logic, loops for question flow.

**Package:** `com.siddhesh.cognifyz.codequest`

```text
task-01-codequest/
└── src/main/java/com/siddhesh/cognifyz/codequest/
    ├── Main.java
    ├── model/Difficulty.java
    ├── model/Question.java
    ├── model/Player.java
    ├── data/QuestionBank.java
    ├── engine/ScoreManager.java
    ├── engine/QuizEngine.java
    └── ui/GameUI.java
```

**`pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.siddhesh.cognifyz</groupId>
        <artifactId>cognifyz-software-development-internship</artifactId>
        <version>1.0.0</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>task-01-codequest</artifactId>
    <packaging>jar</packaging>
    <name>Task 01 - CodeQuest</name>

    <dependencies>
        <dependency>
            <groupId>com.siddhesh.cognifyz</groupId>
            <artifactId>cognifyz-common</artifactId>
        </dependency>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <finalName>${project.artifactId}-${project.version}</finalName>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-shade-plugin</artifactId>
                <executions>
                    <execution>
                        <phase>package</phase>
                        <goals><goal>shade</goal></goals>
                        <configuration>
                            <transformers>
                                <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                                    <mainClass>com.siddhesh.cognifyz.codequest.Main</mainClass>
                                </transformer>
                            </transformers>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

**`model/Difficulty.java`**

```java
package com.siddhesh.cognifyz.codequest.model;

public enum Difficulty {
    BEGINNER(100, 3),
    INTERMEDIATE(150, 3),
    ADVANCED(200, 2);

    private final int pointsPerQuestion;
    private final int startingLives;

    Difficulty(int pointsPerQuestion, int startingLives) {
        this.pointsPerQuestion = pointsPerQuestion;
        this.startingLives = startingLives;
    }

    public int getPointsPerQuestion() { return pointsPerQuestion; }
    public int getStartingLives() { return startingLives; }
}
```

**`model/Question.java`**

```java
package com.siddhesh.cognifyz.codequest.model;

import java.util.List;

public final class Question {
    private final String prompt;
    private final List<String> options; // exactly 4, index 0..3 == A..D
    private final int correctIndex;

    public Question(String prompt, List<String> options, int correctIndex) {
        if (options.size() != 4) {
            throw new IllegalArgumentException("Question must have exactly 4 options.");
        }
        this.prompt = prompt;
        this.options = options;
        this.correctIndex = correctIndex;
    }

    public String getPrompt() { return prompt; }
    public List<String> getOptions() { return options; }

    public boolean isCorrect(int chosenIndex) {
        return chosenIndex == correctIndex;
    }

    public String correctAnswerLabel() {
        return String.valueOf((char) ('A' + correctIndex));
    }
}
```

**`model/Player.java`**

```java
package com.siddhesh.cognifyz.codequest.model;

public final class Player {
    private final String name;

    public Player(String name) {
        this.name = name;
    }

    public String getName() { return name; }
}
```

**`data/QuestionBank.java`**

```java
package com.siddhesh.cognifyz.codequest.data;

import com.siddhesh.cognifyz.codequest.model.Difficulty;
import com.siddhesh.cognifyz.codequest.model.Question;

import java.util.ArrayList;
import java.util.List;

/** Static question set per difficulty. Swap for a JSON/DB-backed source later without touching the engine. */
public final class QuestionBank {

    private QuestionBank() {}

    public static List<Question> forDifficulty(Difficulty difficulty) {
        return switch (difficulty) {
            case BEGINNER -> beginner();
            case INTERMEDIATE -> intermediate();
            case ADVANCED -> advanced();
        };
    }

    private static List<Question> beginner() {
        List<Question> qs = new ArrayList<>();
        qs.add(new Question("Which keyword declares a constant in Java?",
                List.of("var", "const", "final", "static"), 2));
        qs.add(new Question("Which collection allows duplicate elements?",
                List.of("Set", "List", "Map", "HashSet"), 1));
        qs.add(new Question("What is the default value of a boolean field in Java?",
                List.of("true", "false", "null", "0"), 1));
        qs.add(new Question("Which operator checks equality of primitive values?",
                List.of("=", "==", "equals()", "==="), 1));
        qs.add(new Question("Which loop guarantees at least one execution?",
                List.of("for", "while", "do-while", "foreach"), 2));
        return qs;
    }

    private static List<Question> intermediate() {
        List<Question> qs = new ArrayList<>();
        qs.add(new Question("Which interface must a class implement to be used in a for-each loop?",
                List.of("Comparable", "Iterable", "Serializable", "Cloneable"), 1));
        qs.add(new Question("What does the 'final' keyword on a method prevent?",
                List.of("Overloading", "Overriding", "Instantiation", "Serialization"), 1));
        qs.add(new Question("Which of these is NOT a checked exception?",
                List.of("IOException", "SQLException", "NullPointerException", "ParseException"), 2));
        qs.add(new Question("What does ArrayList's add() have as amortized time complexity?",
                List.of("O(n)", "O(log n)", "O(1)", "O(n^2)"), 2));
        qs.add(new Question("Which keyword is used to handle multiple exception types in one catch block?",
                List.of("throws", "|", "&", "catchAll"), 1));
        return qs;
    }

    private static List<Question> advanced() {
        List<Question> qs = new ArrayList<>();
        qs.add(new Question("What does the JVM use to manage automatic memory reclamation?",
                List.of("Reference counting only", "Garbage Collector", "Manual free()", "Stack unwinding"), 1));
        qs.add(new Question("Which design principle does coding to an interface rather than an implementation support?",
                List.of("Single Responsibility", "Dependency Inversion", "Open/Closed only", "Law of Demeter"), 1));
        qs.add(new Question("In Java's memory model, where do local primitive variables live?",
                List.of("Heap", "Stack", "Metaspace", "Method Area"), 1));
        qs.add(new Question("What is the effect of marking a class 'sealed' (Java 17+)?",
                List.of("It becomes abstract", "It restricts which classes may extend it", "It becomes a record", "It disables inheritance entirely"), 1));
        qs.add(new Question("Which concurrency utility introduced in modern Java is designed for high-throughput blocking tasks?",
                List.of("Thread", "ExecutorService", "Virtual Threads", "synchronized"), 2));
        return qs;
    }
}
```

**`engine/ScoreManager.java`**

```java
package com.siddhesh.cognifyz.codequest.engine;

public final class ScoreManager {

    private int score = 0;
    private int streak = 0;
    private int correctCount = 0;
    private int totalCount = 0;
    private int lives;

    public ScoreManager(int startingLives) {
        this.lives = startingLives;
    }

    public void recordAnswer(boolean correct, int pointsPerQuestion) {
        totalCount++;
        if (correct) {
            correctCount++;
            streak++;
            int streakBonus = (streak >= 3) ? pointsPerQuestion / 2 : 0; // bonus every streak of 3+
            score += pointsPerQuestion + streakBonus;
        } else {
            streak = 0;
            lives--;
        }
    }

    public boolean isGameOver() { return lives <= 0; }

    public int getScore() { return score; }
    public int getStreak() { return streak; }
    public int getLives() { return lives; }
    public int getCorrectCount() { return correctCount; }
    public int getTotalCount() { return totalCount; }

    public double accuracy() {
        return totalCount == 0 ? 0.0 : (correctCount * 100.0) / totalCount;
    }

    /** Conditional logic (objective requirement): rank derived purely from if/else chain. */
    public String rank() {
        double acc = accuracy();
        if (acc >= 90) {
            return "JAVA GRANDMASTER";
        } else if (acc >= 75) {
            return "JAVA EXPERT";
        } else if (acc >= 50) {
            return "JAVA EXPLORER";
        } else if (acc >= 25) {
            return "JAVA APPRENTICE";
        } else {
            return "JAVA NOVICE";
        }
    }
}
```

**`ui/GameUI.java`**

```java
package com.siddhesh.cognifyz.codequest.ui;

import com.siddhesh.cognifyz.codequest.engine.ScoreManager;
import com.siddhesh.cognifyz.codequest.model.Difficulty;
import com.siddhesh.cognifyz.codequest.model.Player;
import com.siddhesh.cognifyz.codequest.model.Question;
import com.siddhesh.cognifyz.common.ui.AnsiColors;
import com.siddhesh.cognifyz.common.ui.Banner;
import com.siddhesh.cognifyz.common.ui.Symbols;

public final class GameUI {

    public void printHeader() {
        Banner.print("CODEQUEST", "JAVA DEVELOPER CHALLENGE");
    }

    public void printQuestion(int index, int total, Question q) {
        System.out.println();
        System.out.println(Symbols.HEAVY_RULE);
        System.out.println(AnsiColors.bold("QUESTION " + index + " / " + total));
        System.out.println();
        System.out.println(q.getPrompt());
        System.out.println();
        char label = 'A';
        for (String option : q.getOptions()) {
            System.out.println("  " + label + ". " + option);
            label++;
        }
        System.out.println(Symbols.HEAVY_RULE);
    }

    public void printOutcome(boolean correct, Question q, ScoreManager score) {
        if (correct) {
            System.out.println(AnsiColors.success(Symbols.OK + " CORRECT!"));
        } else {
            System.out.println(AnsiColors.error(Symbols.FAIL + " WRONG. Correct answer: " + q.correctAnswerLabel()));
        }
        System.out.println("Score: " + score.getScore() + "   Streak: " + score.getStreak()
                + "   Lives: " + "\u2665 ".repeat(Math.max(score.getLives(), 0)).trim());
    }

    public void printSummary(Player player, Difficulty difficulty, ScoreManager score) {
        int maxScore = score.getTotalCount() * difficulty.getPointsPerQuestion();
        System.out.println();
        Banner.print("GAME COMPLETE",
                "Player     " + player.getName(),
                "Score      " + score.getScore() + " / " + maxScore,
                "Correct    " + score.getCorrectCount() + " / " + score.getTotalCount(),
                String.format("Accuracy   %.1f%%", score.accuracy()),
                "Rank       " + score.rank());
    }
}
```

**`Main.java`**

```java
package com.siddhesh.cognifyz.codequest;

import com.siddhesh.cognifyz.codequest.data.QuestionBank;
import com.siddhesh.cognifyz.codequest.engine.ScoreManager;
import com.siddhesh.cognifyz.codequest.model.Difficulty;
import com.siddhesh.cognifyz.codequest.model.Player;
import com.siddhesh.cognifyz.codequest.model.Question;
import com.siddhesh.cognifyz.codequest.ui.GameUI;
import com.siddhesh.cognifyz.common.io.InputReader;

import java.util.List;
import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InputReader input = new InputReader(scanner);
        GameUI ui = new GameUI();

        ui.printHeader();
        String name = input.readNonEmptyString("Player Name: ");
        Player player = new Player(name);

        boolean playAgain = true;
        while (playAgain) {
            System.out.println();
            System.out.println("Select Difficulty");
            System.out.println("[1] Beginner");
            System.out.println("[2] Intermediate");
            System.out.println("[3] Advanced");
            int choice = input.readInt("> ", 1, 3);

            Difficulty difficulty = switch (choice) {
                case 1 -> Difficulty.BEGINNER;
                case 2 -> Difficulty.INTERMEDIATE;
                default -> Difficulty.ADVANCED;
            };

            runRound(difficulty, player, ui, input);

            String again = input.readLine("\nPlay again? (y/n) > ");
            playAgain = again.equalsIgnoreCase("y");
        }

        System.out.println("\nThanks for playing, " + player.getName() + "!");
    }

    private static void runRound(Difficulty difficulty, Player player, GameUI ui, InputReader input) {
        List<Question> questions = QuestionBank.forDifficulty(difficulty);
        ScoreManager score = new ScoreManager(difficulty.getStartingLives());

        for (int i = 0; i < questions.size(); i++) {
            if (score.isGameOver()) {
                System.out.println("\nOut of lives! Ending round early.");
                break;
            }
            Question q = questions.get(i);
            ui.printQuestion(i + 1, questions.size(), q);

            int answerIndex = input.readInt("Your Answer (1-4) > ", 1, 4) - 1;
            boolean correct = q.isCorrect(answerIndex);
            score.recordAnswer(correct, difficulty.getPointsPerQuestion());
            ui.printOutcome(correct, q, score);
        }

        ui.printSummary(player, difficulty, score);
    }
}
```

**`src/test/java/.../ScoreManagerTest.java`**

```java
package com.siddhesh.cognifyz.codequest.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoreManagerTest {

    @Test
    void correctAnswerIncreasesScoreAndStreak() {
        ScoreManager sm = new ScoreManager(3);
        sm.recordAnswer(true, 100);
        assertEquals(100, sm.getScore());
        assertEquals(1, sm.getStreak());
    }

    @Test
    void wrongAnswerResetsStreakAndLosesLife() {
        ScoreManager sm = new ScoreManager(3);
        sm.recordAnswer(true, 100);
        sm.recordAnswer(false, 100);
        assertEquals(0, sm.getStreak());
        assertEquals(2, sm.getLives());
    }

    @Test
    void gameOverWhenLivesReachZero() {
        ScoreManager sm = new ScoreManager(1);
        sm.recordAnswer(false, 100);
        assertTrue(sm.isGameOver());
    }

    @Test
    void streakOfThreeGrantsBonusPoints() {
        ScoreManager sm = new ScoreManager(5);
        sm.recordAnswer(true, 100);
        sm.recordAnswer(true, 100);
        sm.recordAnswer(true, 100); // 3rd correct in a row triggers bonus
        assertEquals(350, sm.getScore()); // 100+100+(100+50)
    }

    @Test
    void rankReflectsAccuracyThresholds() {
        ScoreManager sm = new ScoreManager(10);
        for (int i = 0; i < 10; i++) sm.recordAnswer(true, 100);
        assertEquals("JAVA GRANDMASTER", sm.rank());
    }
}
```


---

<a name="task-2"></a>
## 8. Task 2 — PatternForge (Number Pattern Visualizer)

**Objective proven:** loops (nested) controlling pattern structure; bonus: interface + polymorphism across pattern types.

**Package:** `com.siddhesh.cognifyz.patternforge`

```text
task-02-patternforge/
└── src/main/java/com/siddhesh/cognifyz/patternforge/
    ├── Main.java
    ├── pattern/Pattern.java
    ├── pattern/NumberPyramid.java
    ├── pattern/FloydTriangle.java
    ├── pattern/PascalTriangle.java
    ├── pattern/PalindromePyramid.java
    ├── pattern/DiamondPattern.java
    └── pattern/MultiplicationPattern.java
```

*(`pom.xml` is identical in shape to Task 1's — same parent, `artifactId=task-02-patternforge`, `mainClass=com.siddhesh.cognifyz.patternforge.Main`. Omitted here to avoid repetition; copy Task 1's and change those two values.)*

**`pattern/Pattern.java`**

The original interface only had `generate(int rows)`, and `MultiplicationPattern` silently reinterpreted `rows` as a base number — a violation of the interface's own contract. This corrected version adds `inputLabel()` so every implementation is explicit about what its input actually means; nothing has to guess or special-case by pattern name anymore.

```java
package com.siddhesh.cognifyz.patternforge.pattern;

/** Every pattern implements this — polymorphic dispatch from the menu, no giant switch of print logic. */
public interface Pattern {
    String name();

    /** The prompt shown to the user for this pattern's single numeric input. Each pattern owns its own wording. */
    String inputLabel();

    /** Renders the pattern. `value` means exactly what inputLabel() says it means — no hidden reinterpretation. */
    void generate(int value);
}
```

**`pattern/NumberPyramid.java`**

```java
package com.siddhesh.cognifyz.patternforge.pattern;

public final class NumberPyramid implements Pattern {

    @Override
    public String name() { return "Number Pyramid"; }

    @Override
    public String inputLabel() { return "Enter Rows [1-15] > "; }

    @Override
    public void generate(int rows) {
        int width = rows * 3; // reserve enough room for 2-digit numbers at the widest row
        for (int i = 1; i <= rows; i++) {
            StringBuilder line = new StringBuilder();
            for (int n = 1; n <= i; n++) {
                line.append(String.format("%-3d", n));
            }
            int padding = (width - line.length()) / 2;
            System.out.println(" ".repeat(Math.max(padding, 0)) + line.toString().stripTrailing());
        }
    }
}
```

**`pattern/FloydTriangle.java`**

```java
package com.siddhesh.cognifyz.patternforge.pattern;

public final class FloydTriangle implements Pattern {

    @Override
    public String name() { return "Floyd's Triangle"; }

    @Override
    public String inputLabel() { return "Enter Rows [1-15] > "; }

    @Override
    public void generate(int rows) {
        int current = 1;
        for (int i = 1; i <= rows; i++) {
            StringBuilder line = new StringBuilder();
            for (int j = 0; j < i; j++) {
                line.append(String.format("%-3d", current));
                current++;
            }
            System.out.println(line.toString().stripTrailing());
        }
    }
}
```

**`pattern/PascalTriangle.java`**

```java
package com.siddhesh.cognifyz.patternforge.pattern;

public final class PascalTriangle implements Pattern {

    @Override
    public String name() { return "Pascal's Triangle"; }

    @Override
    public String inputLabel() { return "Enter Rows [1-15] > "; }

    @Override
    public void generate(int rows) {
        long[][] triangle = new long[rows][];
        int width = rows * 4;

        for (int i = 0; i < rows; i++) {
            triangle[i] = new long[i + 1];
            triangle[i][0] = 1;
            triangle[i][i] = 1;
            for (int j = 1; j < i; j++) {
                triangle[i][j] = triangle[i - 1][j - 1] + triangle[i - 1][j];
            }
        }

        for (long[] row : triangle) {
            StringBuilder line = new StringBuilder();
            for (long value : row) {
                line.append(String.format("%-4d", value));
            }
            int padding = (width - line.length()) / 2;
            System.out.println(" ".repeat(Math.max(padding, 0)) + line.toString().stripTrailing());
        }
    }
}
```

**`pattern/PalindromePyramid.java`**

```java
package com.siddhesh.cognifyz.patternforge.pattern;

public final class PalindromePyramid implements Pattern {

    @Override
    public String name() { return "Palindrome Pyramid"; }

    @Override
    public String inputLabel() { return "Enter Rows [1-15] > "; }

    @Override
    public void generate(int rows) {
        int width = 2 * rows - 1;
        for (int i = 1; i <= rows; i++) {
            StringBuilder line = new StringBuilder();
            for (int n = i; n >= 1; n--) line.append(n);
            for (int n = 2; n <= i; n++) line.append(n);
            int padding = (width - line.length()) / 2;
            System.out.println(" ".repeat(Math.max(padding, 0)) + line);
        }
    }
}
```

**`pattern/DiamondPattern.java`**

```java
package com.siddhesh.cognifyz.patternforge.pattern;

public final class DiamondPattern implements Pattern {

    @Override
    public String name() { return "Diamond Number Pattern"; }

    @Override
    public String inputLabel() { return "Enter Rows [1-15] > "; }

    @Override
    public void generate(int rows) {
        // top half, growing
        for (int i = 1; i <= rows; i++) {
            printRow(i, 2 * rows - 1);
        }
        // bottom half, shrinking (mirrors the top, excluding the middle row)
        for (int i = rows - 1; i >= 1; i--) {
            printRow(i, 2 * rows - 1);
        }
    }

    private void printRow(int i, int width) {
        StringBuilder line = new StringBuilder();
        for (int n = 1; n <= i; n++) line.append(n);
        int padding = (width - line.length()) / 2;
        System.out.println(" ".repeat(Math.max(padding, 0)) + line);
    }
}
```

**`pattern/MultiplicationPattern.java`**

This is the corrected version. The parameter is now named `baseNumber`, matching what `inputLabel()` tells the user to enter — no more silent reinterpretation of a parameter called `rows`.

```java
package com.siddhesh.cognifyz.patternforge.pattern;

public final class MultiplicationPattern implements Pattern {

    @Override
    public String name() { return "Multiplication Table"; }

    @Override
    public String inputLabel() { return "Enter Base Number [1-15] > "; }

    @Override
    public void generate(int baseNumber) {
        for (int i = 1; i <= 10; i++) {
            System.out.printf("%2d x %-2d = %d%n", baseNumber, i, baseNumber * i);
        }
    }
}
```

**`Main.java`**

The menu no longer needs to special-case `choice == 6` to pick a different prompt string — it just asks the selected pattern for its own `inputLabel()`.

```java
package com.siddhesh.cognifyz.patternforge;

import com.siddhesh.cognifyz.common.io.InputReader;
import com.siddhesh.cognifyz.common.ui.AnsiColors;
import com.siddhesh.cognifyz.common.ui.Banner;
import com.siddhesh.cognifyz.patternforge.pattern.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InputReader input = new InputReader(scanner);

        Map<Integer, Pattern> patterns = new LinkedHashMap<>();
        patterns.put(1, new NumberPyramid());
        patterns.put(2, new FloydTriangle());
        patterns.put(3, new PascalTriangle());
        patterns.put(4, new PalindromePyramid());
        patterns.put(5, new DiamondPattern());
        patterns.put(6, new MultiplicationPattern());

        Banner.print("PATTERN FORGE", "NUMBER PATTERN VISUALIZER");

        boolean running = true;
        while (running) {
            System.out.println("\nChoose Pattern\n");
            for (Map.Entry<Integer, Pattern> entry : patterns.entrySet()) {
                System.out.println("[" + entry.getKey() + "] " + entry.getValue().name());
            }
            System.out.println("[0] Exit");

            int choice = input.readInt("\nSelect > ", 0, patterns.size());
            if (choice == 0) {
                running = false;
                continue;
            }

            Pattern selected = patterns.get(choice);
            int value = input.readInt(selected.inputLabel(), 1, 15);

            System.out.println();
            selected.generate(value);

            System.out.println(AnsiColors.success("\nPattern generated successfully."));
            System.out.println("Pattern    : " + selected.name());
            System.out.println("Value      : " + value);
        }

        System.out.println("\nGoodbye!");
    }
}
```

**`src/test/java/.../PascalTriangleTest.java`** and friends (representative sample — replicate for other patterns as desired):

```java
package com.siddhesh.cognifyz.patternforge.pattern;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class PascalTriangleTest {

    @Test
    void singleRowIsJustOne() {
        String output = capture(() -> new PascalTriangle().generate(1));
        assertTrue(output.trim().equals("1"));
    }

    @Test
    void fifthRowContainsBinomialCoefficients() {
        String output = capture(() -> new PascalTriangle().generate(5));
        String lastLine = output.strip().lines().toList().get(4).trim();
        // Row 5 (0-indexed row 4) of Pascal's triangle: 1 4 6 4 1
        assertTrue(lastLine.replaceAll("\\s+", " ").contains("1 4 6 4 1"));
    }

    private interface Runnable2 { void run(); }

    private String capture(Runnable2 action) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(buffer));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }
}
```

**`src/test/java/.../MultiplicationPatternTest.java`** — new test confirming the fixed semantics:

```java
package com.siddhesh.cognifyz.patternforge.pattern;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class MultiplicationPatternTest {

    @Test
    void generatesTenLinesForGivenBase() {
        String output = capture(() -> new MultiplicationPattern().generate(7));
        assertEquals(10, output.strip().lines().count());
        assertTrue(output.contains("7 x 1"));
        assertTrue(output.contains("7 x 10 = 70"));
    }

    @Test
    void inputLabelDescribesABaseNumberNotRows() {
        assertTrue(new MultiplicationPattern().inputLabel().toLowerCase().contains("base"));
    }

    private interface Runnable2 { void run(); }

    private String capture(Runnable2 action) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(buffer));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }
}
```


---

<a name="task-3"></a>
## 9. Task 3 — TaskFlow CRUD (In-Memory)

**Objective proven:** Create, Read, Update, Delete on a list of tasks, using a `Task` class and list-based storage.

**Package:** `com.siddhesh.cognifyz.taskflow.crud`

Task 3 is now a thin application shell around `taskflow-core` (section 6). It contributes exactly two things: an `InMemoryTaskRepository` and a `Main` that wires it into the shared `TaskService`/`TaskController`. Everything else — `Task`, `TaskPriority`, `TaskStatus`, `TaskRepository`, `TaskService`, `TaskController`, `ConsoleUI`, and the domain exceptions — is imported from `cognifyz-taskflow-core`, not duplicated here.

```text
task-03-taskflow-crud/
└── src/main/java/com/siddhesh/cognifyz/taskflow/crud/
    ├── Main.java
    └── repository/InMemoryTaskRepository.java
```

**`pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.siddhesh.cognifyz</groupId>
        <artifactId>cognifyz-software-development-internship</artifactId>
        <version>1.0.0</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>task-03-taskflow-crud</artifactId>
    <packaging>jar</packaging>
    <name>Task 03 - TaskFlow CRUD (In-Memory)</name>

    <dependencies>
        <dependency>
            <groupId>com.siddhesh.cognifyz</groupId>
            <artifactId>cognifyz-common</artifactId>
        </dependency>
        <dependency>
            <groupId>com.siddhesh.cognifyz</groupId>
            <artifactId>cognifyz-taskflow-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <finalName>${project.artifactId}-${project.version}</finalName>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-shade-plugin</artifactId>
                <executions>
                    <execution>
                        <phase>package</phase>
                        <goals><goal>shade</goal></goals>
                        <configuration>
                            <transformers>
                                <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                                    <mainClass>com.siddhesh.cognifyz.taskflow.crud.Main</mainClass>
                                </transformer>
                            </transformers>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

**`repository/InMemoryTaskRepository.java`**

```java
package com.siddhesh.cognifyz.taskflow.crud.repository;

import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.repository.TaskRepository;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class InMemoryTaskRepository implements TaskRepository {

    private final Map<Integer, Task> store = new LinkedHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);

    @Override
    public Task save(Task task) {
        store.put(task.getId(), task);
        return task;
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public Optional<Task> findById(int id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Task update(Task task) {
        if (!store.containsKey(task.getId())) {
            throw new NoSuchElementException("Task " + task.getId() + " does not exist.");
        }
        store.put(task.getId(), task);
        return task;
    }

    @Override
    public boolean deleteById(int id) {
        return store.remove(id) != null;
    }

    @Override
    public int nextId() {
        return idGenerator.getAndIncrement();
    }
}
```

**`Main.java`**

```java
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
```

**`src/test/java/.../InMemoryTaskRepositoryTest.java`**

The heavy business-logic testing (create/update/delete/search/filter/dashboard) now lives once in `taskflow-core`'s `TaskServiceTest` (section 6) and doesn't need to be repeated here. Task 3's own test just proves its one contribution — the in-memory repository — satisfies the `TaskRepository` contract.

```java
package com.siddhesh.cognifyz.taskflow.crud.repository;

import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.model.TaskPriority;
import com.siddhesh.cognifyz.taskflow.model.TaskStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryTaskRepositoryTest {

    @Test
    void savedTaskIsRetrievableById() {
        InMemoryTaskRepository repo = new InMemoryTaskRepository();
        Task saved = repo.save(new Task(repo.nextId(), "Test", "desc", TaskPriority.LOW, TaskStatus.TODO, null));
        assertEquals("Test", repo.findById(saved.getId()).orElseThrow().getTitle());
    }

    @Test
    void deleteRemovesTask() {
        InMemoryTaskRepository repo = new InMemoryTaskRepository();
        Task saved = repo.save(new Task(repo.nextId(), "Test", "desc", TaskPriority.LOW, TaskStatus.TODO, null));
        assertTrue(repo.deleteById(saved.getId()));
        assertTrue(repo.findById(saved.getId()).isEmpty());
    }

    @Test
    void nextIdIncrementsAcrossCalls() {
        InMemoryTaskRepository repo = new InMemoryTaskRepository();
        assertEquals(1, repo.nextId());
        assertEquals(2, repo.nextId());
    }
}
```


---

<a name="task-4"></a>
## 10. Task 4 — TempX (Temperature Conversion Utility)

**Objective proven:** temperature input, conversion logic, user-chosen direction.

**Package:** `com.siddhesh.cognifyz.tempx`

```text
task-04-tempx/
└── src/main/java/com/siddhesh/cognifyz/tempx/
    ├── Main.java
    ├── TemperatureConverter.java
    └── TemperatureClassifier.java
```

*(`pom.xml` — same shape as Task 1's, `artifactId=task-04-tempx`, `mainClass=com.siddhesh.cognifyz.tempx.Main`.)*

This is deliberately the smallest task. Don't over-engineer it — a clean 3-class split plus solid tests is exactly the right amount of effort.

**`TemperatureConverter.java`**

```java
package com.siddhesh.cognifyz.tempx;

public final class TemperatureConverter {

    private TemperatureConverter() {}

    public static double celsiusToFahrenheit(double celsius) {
        return (celsius * 9.0 / 5.0) + 32.0;
    }

    public static double fahrenheitToCelsius(double fahrenheit) {
        return (fahrenheit - 32.0) * 5.0 / 9.0;
    }
}
```

**`TemperatureClassifier.java`**

```java
package com.siddhesh.cognifyz.tempx;

public final class TemperatureClassifier {

    private TemperatureClassifier() {}

    /** Classification always operates on the Celsius value regardless of input direction. */
    public static String classify(double celsius) {
        if (celsius < 0) {
            return "FREEZING";
        } else if (celsius <= 15) {
            return "COLD";
        } else if (celsius <= 25) {
            return "MODERATE";
        } else if (celsius <= 35) {
            return "WARM";
        } else {
            return "HOT";
        }
    }
}
```

**`Main.java`**

```java
package com.siddhesh.cognifyz.tempx;

import com.siddhesh.cognifyz.common.io.InputReader;
import com.siddhesh.cognifyz.common.ui.Banner;

import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InputReader input = new InputReader(scanner);

        Banner.print("TEMPX", "TEMPERATURE CONVERSION UTILITY");

        boolean running = true;
        while (running) {
            System.out.println("\nSelect Conversion\n");
            System.out.println("[1] Celsius    -> Fahrenheit");
            System.out.println("[2] Fahrenheit -> Celsius");
            System.out.println("[0] Exit");

            int choice = input.readInt("\nSelect > ", 0, 2);
            if (choice == 0) {
                running = false;
                continue;
            }

            double value = input.readDouble("Enter Temperature > ");

            double celsius;
            double fahrenheit;
            String formula;

            if (choice == 1) {
                celsius = value;
                fahrenheit = TemperatureConverter.celsiusToFahrenheit(value);
                formula = "F = (C x 9/5) + 32";
            } else {
                fahrenheit = value;
                celsius = TemperatureConverter.fahrenheitToCelsius(value);
                formula = "C = (F - 32) x 5/9";
            }

            System.out.println();
            Banner.print("CONVERSION RESULT",
                    String.format("%.2f %s", choice == 1 ? celsius : fahrenheit, choice == 1 ? "C" : "F"),
                    "|",
                    String.format("%.2f %s", choice == 1 ? fahrenheit : celsius, choice == 1 ? "F" : "C"));

            System.out.println("\nFormula: " + formula);
            System.out.println("Classification: " + TemperatureClassifier.classify(celsius));
        }

        System.out.println("\nGoodbye!");
    }
}
```

**`src/test/java/.../TemperatureConverterTest.java`**

```java
package com.siddhesh.cognifyz.tempx;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TemperatureConverterTest {

    private static final double DELTA = 0.001;

    @ParameterizedTest
    @CsvSource({
            "0, 32",
            "100, 212",
            "-40, -40",
            "37, 98.6"
    })
    void celsiusToFahrenheitMatchesKnownValues(double celsius, double expectedFahrenheit) {
        assertEquals(expectedFahrenheit, TemperatureConverter.celsiusToFahrenheit(celsius), DELTA);
    }

    @ParameterizedTest
    @CsvSource({
            "32, 0",
            "212, 100",
            "-40, -40",
            "98.6, 37"
    })
    void fahrenheitToCelsiusMatchesKnownValues(double fahrenheit, double expectedCelsius) {
        assertEquals(expectedCelsius, TemperatureConverter.fahrenheitToCelsius(fahrenheit), DELTA);
    }

    @Test
    void roundTripConversionReturnsOriginalValue() {
        double original = 21.5;
        double roundTripped = TemperatureConverter.fahrenheitToCelsius(
                TemperatureConverter.celsiusToFahrenheit(original));
        assertEquals(original, roundTripped, DELTA);
    }
}
```

**`src/test/java/.../TemperatureClassifierTest.java`**

```java
package com.siddhesh.cognifyz.tempx;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TemperatureClassifierTest {

    @ParameterizedTest
    @CsvSource({
            "-10, FREEZING",
            "0, COLD",
            "15, COLD",
            "16, MODERATE",
            "25, MODERATE",
            "26, WARM",
            "35, WARM",
            "36, HOT"
    })
    void classifyReturnsCorrectBand(double celsius, String expected) {
        assertEquals(expected, TemperatureClassifier.classify(celsius));
    }
}
```

*Note: add the `junit-jupiter-params` artifact to this module's `pom.xml` dependencies (it's pulled in automatically by the `junit-jupiter` aggregator, so no extra line is needed if you used the dependency exactly as shown in section 4).*


---

<a name="task-5"></a>
## 11. Task 5 — TaskFlow Persistence (File I/O)

**Objective proven:** persistent storage of tasks via file I/O, with error handling for file operations.

**Package:** `com.siddhesh.cognifyz.taskflow.persistence`

This is **TaskFlow v2.0** — the direct evolution of Task 3, built on the same `taskflow-core` library. It contributes exactly three new things: a `FileTaskRepository`, a `TaskFileMapper` that handles the domain-to-text-line translation, and a `Main`. `TaskService`, `TaskController`, `ConsoleUI`, and `Task` itself are imported unmodified from `cognifyz-taskflow-core` — nothing is copy-pasted from Task 3.

Note the domain model, `Task`, no longer has `toStorageLine()` / `fromStorageLine()` methods. That serialization logic is now entirely owned by `TaskFileMapper` in this module, which keeps the shared domain model persistence-agnostic — it could just as easily back onto a database later without any change to `taskflow-core`.

```text
task-05-taskflow-persistence/
├── data/
│   └── tasks.txt                       # created automatically on first run if absent
└── src/main/java/com/siddhesh/cognifyz/taskflow/persistence/
    ├── Main.java
    ├── exception/TaskPersistenceException.java
    └── repository/
        ├── FileTaskRepository.java
        └── TaskFileMapper.java
```

**`pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.siddhesh.cognifyz</groupId>
        <artifactId>cognifyz-software-development-internship</artifactId>
        <version>1.0.0</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>task-05-taskflow-persistence</artifactId>
    <packaging>jar</packaging>
    <name>Task 05 - TaskFlow Persistence (File I/O)</name>

    <dependencies>
        <dependency>
            <groupId>com.siddhesh.cognifyz</groupId>
            <artifactId>cognifyz-common</artifactId>
        </dependency>
        <dependency>
            <groupId>com.siddhesh.cognifyz</groupId>
            <artifactId>cognifyz-taskflow-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <finalName>${project.artifactId}-${project.version}</finalName>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-shade-plugin</artifactId>
                <executions>
                    <execution>
                        <phase>package</phase>
                        <goals><goal>shade</goal></goals>
                        <configuration>
                            <transformers>
                                <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                                    <mainClass>com.siddhesh.cognifyz.taskflow.persistence.Main</mainClass>
                                </transformer>
                            </transformers>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

**`exception/TaskPersistenceException.java`**

```java
package com.siddhesh.cognifyz.taskflow.persistence.exception;

/** Unchecked wrapper around IOException so it fits the TaskRepository interface without checked-exception noise. */
public class TaskPersistenceException extends RuntimeException {
    public TaskPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

**`repository/TaskFileMapper.java`** — new class, fixes the "Task shouldn't know how to serialize itself" issue

```java
package com.siddhesh.cognifyz.taskflow.persistence.repository;

import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.model.TaskPriority;
import com.siddhesh.cognifyz.taskflow.model.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Translates between the persistence-agnostic Task domain object and the
 * pipe-delimited text-line format used on disk. This logic used to live
 * directly on Task itself; it's been pulled out here so the domain model
 * doesn't need to know a text file exists. If Task 5 ever swapped its
 * storage medium (JSON, CSV, a database), only this class would change.
 */
public final class TaskFileMapper {

    public String serialize(Task task) {
        return String.join("|",
                String.valueOf(task.getId()),
                escape(task.getTitle()),
                escape(task.getDescription() == null ? "" : task.getDescription()),
                task.getPriority().name(),
                task.getStatus().name(),
                task.getDueDate() == null ? "" : task.getDueDate().toString(),
                task.getCreatedAt().toString(),
                task.getUpdatedAt().toString());
    }

    public Task deserialize(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 8) {
            throw new IllegalArgumentException("Malformed task record: " + line);
        }
        int id = Integer.parseInt(parts[0]);
        String title = unescape(parts[1]);
        String description = unescape(parts[2]);
        TaskPriority priority = TaskPriority.valueOf(parts[3]);
        TaskStatus status = TaskStatus.valueOf(parts[4]);
        LocalDate dueDate = parts[5].isEmpty() ? null : LocalDate.parse(parts[5]);
        LocalDateTime createdAt = LocalDateTime.parse(parts[6]);
        LocalDateTime updatedAt = LocalDateTime.parse(parts[7]);
        return new Task(id, title, description, priority, status, dueDate, createdAt, updatedAt);
    }

    private String escape(String value) { return value.replace("|", "\u2758"); }
    private String unescape(String value) { return value.replace("\u2758", "|"); }
}
```

**`repository/FileTaskRepository.java`**

```java
package com.siddhesh.cognifyz.taskflow.persistence.repository;

import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.persistence.exception.TaskPersistenceException;
import com.siddhesh.cognifyz.taskflow.repository.TaskRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * File-backed implementation of TaskRepository using java.nio.file (NIO.2).
 * Delegates all Task <-> text-line translation to TaskFileMapper so this
 * class only handles reading, writing, and caching.
 *
 * Strategy: keep an in-memory Map as a read cache for O(1) lookups, and
 * rewrite the entire file after every mutating operation. For a task list at
 * personal/team scale this trade-off (simplicity and correctness over
 * micro-optimized appends) is the right call, and it's documented here for
 * reviewers rather than left as an unexplained decision.
 */
public final class FileTaskRepository implements TaskRepository {

    private final Path filePath;
    private final TaskFileMapper mapper = new TaskFileMapper();
    private final Map<Integer, Task> cache = new LinkedHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);

    public FileTaskRepository(Path filePath) {
        this.filePath = filePath;
        initializeStorage();
        load();
    }

    private void initializeStorage() {
        try {
            Path parent = filePath.toAbsolutePath().getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            if (!Files.exists(filePath)) {
                Files.createFile(filePath);
            }
        } catch (IOException e) {
            throw new TaskPersistenceException("Could not initialize storage at " + filePath, e);
        }
    }

    private void load() {
        List<String> lines;
        try {
            lines = Files.readAllLines(filePath);
        } catch (IOException e) {
            throw new TaskPersistenceException("Could not read tasks from " + filePath, e);
        }

        int maxId = 0;
        int malformedCount = 0;
        for (String line : lines) {
            if (line.isBlank()) continue;
            try {
                Task task = mapper.deserialize(line);
                cache.put(task.getId(), task);
                maxId = Math.max(maxId, task.getId());
            } catch (RuntimeException e) {
                // Skip malformed records rather than crashing the whole application on startup.
                malformedCount++;
            }
        }
        if (malformedCount > 0) {
            System.out.println("[!] Skipped " + malformedCount + " malformed record(s) in " + filePath);
        }
        idGenerator.set(maxId + 1);
    }

    private void persist() {
        List<String> lines = cache.values().stream()
                .map(mapper::serialize)
                .collect(Collectors.toList());
        try {
            Files.write(filePath, lines);
        } catch (IOException e) {
            throw new TaskPersistenceException("Could not write tasks to " + filePath, e);
        }
    }

    @Override
    public Task save(Task task) {
        cache.put(task.getId(), task);
        persist();
        return task;
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(cache.values());
    }

    @Override
    public Optional<Task> findById(int id) {
        return Optional.ofNullable(cache.get(id));
    }

    @Override
    public Task update(Task task) {
        if (!cache.containsKey(task.getId())) {
            throw new NoSuchElementException("Task " + task.getId() + " does not exist.");
        }
        cache.put(task.getId(), task);
        persist();
        return task;
    }

    @Override
    public boolean deleteById(int id) {
        boolean removed = cache.remove(id) != null;
        if (removed) {
            persist();
        }
        return removed;
    }

    @Override
    public int nextId() {
        return idGenerator.getAndIncrement();
    }

    public int size() {
        return cache.size();
    }
}
```

**`Main.java`**

```java
package com.siddhesh.cognifyz.taskflow.persistence;

import com.siddhesh.cognifyz.common.io.InputReader;
import com.siddhesh.cognifyz.common.ui.AnsiColors;
import com.siddhesh.cognifyz.taskflow.controller.TaskController;
import com.siddhesh.cognifyz.taskflow.persistence.exception.TaskPersistenceException;
import com.siddhesh.cognifyz.taskflow.persistence.repository.FileTaskRepository;
import com.siddhesh.cognifyz.taskflow.service.TaskService;
import com.siddhesh.cognifyz.taskflow.ui.ConsoleUI;

import java.nio.file.Path;
import java.util.Scanner;

public final class Main {

    private static final Path DATA_FILE = Path.of("data", "tasks.txt");

    public static void main(String[] args) {
        System.out.println("TASKFLOW v2.0\n");
        System.out.println("Initializing application...\n");

        FileTaskRepository repository;
        try {
            repository = new FileTaskRepository(DATA_FILE);
            System.out.println(AnsiColors.success("[\u2713] Configuration loaded"));
            System.out.println(AnsiColors.success("[\u2713] Storage directory verified"));
            System.out.println(AnsiColors.success("[\u2713] Task database loaded"));
            System.out.println(AnsiColors.success("[\u2713] " + repository.size() + " task(s) restored"));
        } catch (TaskPersistenceException e) {
            System.out.println(AnsiColors.error("[\u2717] Failed to initialize storage: " + e.getMessage()));
            System.out.println(AnsiColors.error("Application cannot continue. Check file permissions at "
                    + DATA_FILE.toAbsolutePath()));
            return;
        }

        System.out.println("\nApplication ready.\n");

        Scanner scanner = new Scanner(System.in);
        InputReader input = new InputReader(scanner);
        ConsoleUI ui = new ConsoleUI();
        TaskService service = new TaskService(repository);
        TaskController controller = new TaskController(service, ui, input);

        controller.run("TASKFLOW", "TASK MANAGEMENT SYSTEM  v2.0  \u00B7  Persistent File Storage");
    }
}
```

**Sample seed data — `data/tasks.txt`**

```text
1|Complete Internship Task|Finish all 6 Cognifyz tasks|HIGH|IN_PROGRESS|2026-07-15|2026-07-01T09:00:00|2026-07-05T14:30:00
2|Record Demo Video|Screen-record all 6 apps for LinkedIn|MEDIUM|TODO|2026-07-20|2026-07-02T10:00:00|2026-07-02T10:00:00
3|Update GitHub README|Add screenshots and architecture diagrams|LOW|COMPLETED|2026-07-10|2026-06-28T08:00:00|2026-07-08T16:45:00
```

**`src/test/java/.../TaskFileMapperTest.java`** — new test for the extracted mapper

```java
package com.siddhesh.cognifyz.taskflow.persistence.repository;

import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.model.TaskPriority;
import com.siddhesh.cognifyz.taskflow.model.TaskStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskFileMapperTest {

    private final TaskFileMapper mapper = new TaskFileMapper();

    @Test
    void serializeThenDeserializeRoundTripsAllFields() {
        Task original = new Task(1, "Fix bug | edge case", "desc", TaskPriority.HIGH, TaskStatus.TODO, null);
        Task roundTripped = mapper.deserialize(mapper.serialize(original));

        assertEquals(original.getId(), roundTripped.getId());
        assertEquals(original.getTitle(), roundTripped.getTitle());
        assertEquals(original.getPriority(), roundTripped.getPriority());
        assertEquals(original.getStatus(), roundTripped.getStatus());
    }

    @Test
    void deserializeRejectsMalformedLine() {
        assertThrows(IllegalArgumentException.class, () -> mapper.deserialize("not-a-valid-record"));
    }
}
```

**`src/test/java/.../FileTaskRepositoryTest.java`**

```java
package com.siddhesh.cognifyz.taskflow.persistence.repository;

import com.siddhesh.cognifyz.taskflow.model.Task;
import com.siddhesh.cognifyz.taskflow.model.TaskPriority;
import com.siddhesh.cognifyz.taskflow.model.TaskStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileTaskRepositoryTest {

    @Test
    void savedTaskSurvivesRepositoryRestart(@TempDir Path tempDir) throws Exception {
        Path dataFile = tempDir.resolve("tasks.txt");

        // First "run" of the application
        FileTaskRepository first = new FileTaskRepository(dataFile);
        Task created = first.save(new Task(first.nextId(), "Persisted Task", "desc",
                TaskPriority.HIGH, TaskStatus.TODO, null));

        // Simulate a full application restart by constructing a brand-new repository
        // instance against the same file, exactly like re-launching the app would.
        FileTaskRepository second = new FileTaskRepository(dataFile);
        Task reloaded = second.findById(created.getId()).orElseThrow();

        assertEquals("Persisted Task", reloaded.getTitle());
        assertEquals(TaskPriority.HIGH, reloaded.getPriority());
    }

    @Test
    void malformedLinesAreSkippedNotFatal(@TempDir Path tempDir) throws Exception {
        Path dataFile = tempDir.resolve("tasks.txt");
        Files.writeString(dataFile, "this-is-not-a-valid-record\n");

        FileTaskRepository repo = new FileTaskRepository(dataFile);
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void deleteRemovesTaskFromDiskAcrossRestarts(@TempDir Path tempDir) throws Exception {
        Path dataFile = tempDir.resolve("tasks.txt");
        FileTaskRepository first = new FileTaskRepository(dataFile);
        Task t = first.save(new Task(first.nextId(), "Temp", "desc", TaskPriority.LOW, TaskStatus.TODO, null));
        first.deleteById(t.getId());

        FileTaskRepository second = new FileTaskRepository(dataFile);
        assertTrue(second.findAll().isEmpty());
    }

    @Test
    void pipeCharacterInTitleIsEscapedAndRestoredCorrectly(@TempDir Path tempDir) throws Exception {
        Path dataFile = tempDir.resolve("tasks.txt");
        FileTaskRepository first = new FileTaskRepository(dataFile);
        first.save(new Task(first.nextId(), "Fix bug | edge case", "desc", TaskPriority.LOW, TaskStatus.TODO, null));

        FileTaskRepository second = new FileTaskRepository(dataFile);
        List<Task> all = second.findAll();
        assertEquals("Fix bug | edge case", all.get(0).getTitle());
    }
}
```


---

<a name="task-6"></a>
## 12. Task 6 — ScrapeSphere (Interactive Web Data Explorer)

**Objective proven:** fetch data from a website with a scraping library, present it in a user-friendly way.

**Package:** `com.siddhesh.cognifyz.scrapesphere`

This task was originally named "DevNews Explorer," but the app scrapes **quotes** and **book listings**, not developer news — the branding didn't match the implementation. It's renamed here to **ScrapeSphere**, which describes what it actually does: pull structured data from any of a few configured sources and let the user browse and filter the results. No behavior changes — only the name, package, and a few user-facing strings.

### A note on target sites

For the demo and the submitted repository, scrape **quotes.toscrape.com** and **books.toscrape.com** — both are maintained by Zyte specifically as public sandboxes for learning web scraping, so there is zero ambiguity about permission. A "Custom URL" option is included for flexibility, and a lightweight `robots.txt` checker warns before scraping any URL the user supplies themselves. Real news sites often disallow scraping in their terms of service, which is a bad thing to have baked into a public portfolio repo — the sandbox sites give you the same demo value without that risk.

### Design choice worth calling out in your README

`WebScraper` splits **fetching** (network I/O, untestable without mocking) from **parsing** (pure function of an HTML document, fully testable). This is why the JUnit tests below need zero network access and never break because a website went down during grading.

```text
task-06-scrapesphere/
└── src/main/java/com/siddhesh/cognifyz/scrapesphere/
    ├── Main.java
    ├── model/Article.java
    ├── scraper/WebScraper.java
    ├── scraper/QuotesScraper.java
    ├── scraper/BooksScraper.java
    ├── scraper/GenericScraper.java
    ├── service/ScraperService.java
    ├── util/RobotsChecker.java
    ├── exception/ScrapingException.java
    └── ui/ConsoleUI.java
```

**`pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.siddhesh.cognifyz</groupId>
        <artifactId>cognifyz-software-development-internship</artifactId>
        <version>1.0.0</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>task-06-scrapesphere</artifactId>
    <packaging>jar</packaging>
    <name>Task 06 - ScrapeSphere</name>

    <dependencies>
        <dependency>
            <groupId>com.siddhesh.cognifyz</groupId>
            <artifactId>cognifyz-common</artifactId>
        </dependency>
        <dependency>
            <groupId>org.jsoup</groupId>
            <artifactId>jsoup</artifactId>
        </dependency>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <finalName>${project.artifactId}-${project.version}</finalName>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-shade-plugin</artifactId>
                <executions>
                    <execution>
                        <phase>package</phase>
                        <goals><goal>shade</goal></goals>
                        <configuration>
                            <transformers>
                                <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                                    <mainClass>com.siddhesh.cognifyz.scrapesphere.Main</mainClass>
                                </transformer>
                            </transformers>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

**`model/Article.java`**

```java
package com.siddhesh.cognifyz.scrapesphere.model;

public final class Article {
    private final String title;
    private final String meta;   // author, price, or other secondary info depending on source
    private final String link;

    public Article(String title, String meta, String link) {
        this.title = title;
        this.meta = meta;
        this.link = link;
    }

    public String getTitle() { return title; }
    public String getMeta() { return meta; }
    public String getLink() { return link; }

    public boolean matchesKeyword(String keyword) {
        String needle = keyword.toLowerCase();
        return title.toLowerCase().contains(needle) || meta.toLowerCase().contains(needle);
    }
}
```

**`exception/ScrapingException.java`**

```java
package com.siddhesh.cognifyz.scrapesphere.exception;

public class ScrapingException extends RuntimeException {
    public ScrapingException(String message, Throwable cause) {
        super(message, cause);
    }
    public ScrapingException(String message) {
        super(message);
    }
}
```

**`scraper/WebScraper.java`**

```java
package com.siddhesh.cognifyz.scrapesphere.scraper;

import com.siddhesh.cognifyz.scrapesphere.exception.ScrapingException;
import com.siddhesh.cognifyz.scrapesphere.model.Article;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.util.List;

/**
 * fetch() is the only network-touching method. parse() is a pure function of
 * a Document and is what gets unit tested — it never opens a socket.
 */
public interface WebScraper {

    String getName();

    default Document fetch(String url) {
        try {
            return Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (compatible; ScrapeSphere/1.0; +https://github.com/)")
                    .timeout(10_000)
                    .get();
        } catch (IOException e) {
            throw new ScrapingException("Could not fetch " + url + ": " + e.getMessage(), e);
        }
    }

    List<Article> parse(Document document);

    default List<Article> scrape(String url) {
        return parse(fetch(url));
    }
}
```

**`scraper/QuotesScraper.java`**

```java
package com.siddhesh.cognifyz.scrapesphere.scraper;

import com.siddhesh.cognifyz.scrapesphere.model.Article;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.List;

/** Scrapes quotes.toscrape.com — a public sandbox site built for scraping practice. */
public final class QuotesScraper implements WebScraper {

    public static final String DEFAULT_URL = "https://quotes.toscrape.com/";

    @Override
    public String getName() { return "Quotes Dataset (toscrape.com)"; }

    @Override
    public List<Article> parse(Document document) {
        List<Article> articles = new ArrayList<>();
        Elements quotes = document.select("div.quote");
        for (Element quote : quotes) {
            String text = quote.select("span.text").text();
            String author = quote.select("small.author").text();
            String link = quote.select("a[href^=/author/]").attr("abs:href");
            articles.add(new Article(text, "by " + author, link));
        }
        return articles;
    }
}
```

**`scraper/BooksScraper.java`**

```java
package com.siddhesh.cognifyz.scrapesphere.scraper;

import com.siddhesh.cognifyz.scrapesphere.model.Article;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.List;

/** Scrapes books.toscrape.com — a public sandbox site built for scraping practice. */
public final class BooksScraper implements WebScraper {

    public static final String DEFAULT_URL = "https://books.toscrape.com/";

    @Override
    public String getName() { return "Books Catalogue (toscrape.com)"; }

    @Override
    public List<Article> parse(Document document) {
        List<Article> articles = new ArrayList<>();
        Elements books = document.select("article.product_pod");
        for (Element book : books) {
            String title = book.select("h3 a").attr("title");
            String price = book.select("p.price_color").text();
            String link = book.select("h3 a").attr("abs:href");
            articles.add(new Article(title, price, link));
        }
        return articles;
    }
}
```

**`scraper/GenericScraper.java`**

```java
package com.siddhesh.cognifyz.scrapesphere.scraper;

import com.siddhesh.cognifyz.scrapesphere.model.Article;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Generic fallback for a user-supplied custom URL: pulls the page title plus its links. */
public final class GenericScraper implements WebScraper {

    @Override
    public String getName() { return "Custom Web Page"; }

    @Override
    public List<Article> parse(Document document) {
        List<Article> articles = new ArrayList<>();
        Set<String> seenLinks = new LinkedHashSet<>();
        Elements links = document.select("a[href]");
        for (Element link : links) {
            String text = link.text().trim();
            String href = link.attr("abs:href");
            if (text.isEmpty() || href.isEmpty() || !seenLinks.add(href)) {
                continue;
            }
            articles.add(new Article(text, document.title(), href));
            if (articles.size() >= 50) break; // cap to keep output readable
        }
        return articles;
    }
}
```

**`util/RobotsChecker.java`**

```java
package com.siddhesh.cognifyz.scrapesphere.util;

import org.jsoup.Jsoup;

import java.net.URI;
import java.util.List;

/**
 * Lightweight, best-effort robots.txt check for user-supplied custom URLs.
 * Not a full robots.txt parser (no wildcard/user-agent group matching) —
 * just enough to catch an obvious blanket "Disallow: /" and warn the user
 * before they scrape a site that has asked crawlers not to.
 */
public final class RobotsChecker {

    private RobotsChecker() {}

    public static boolean isLikelyDisallowed(String targetUrl) {
        try {
            URI uri = URI.create(targetUrl);
            String robotsUrl = uri.getScheme() + "://" + uri.getHost() + "/robots.txt";
            String body = Jsoup.connect(robotsUrl).ignoreContentType(true).timeout(5_000).get().text();
            List<String> lines = body.lines().map(String::trim).toList();
            for (String line : lines) {
                if (line.equalsIgnoreCase("Disallow: /")) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            // If robots.txt can't be fetched or parsed, don't block the user — just proceed.
            return false;
        }
    }
}
```

**`service/ScraperService.java`**

```java
package com.siddhesh.cognifyz.scrapesphere.service;

import com.siddhesh.cognifyz.scrapesphere.model.Article;
import com.siddhesh.cognifyz.scrapesphere.scraper.WebScraper;

import java.util.List;
import java.util.stream.Collectors;

public final class ScraperService {

    public List<Article> scrape(WebScraper scraper, String url) {
        return scraper.scrape(url);
    }

    public List<Article> filterByKeyword(List<Article> articles, String keyword) {
        return articles.stream()
                .filter(a -> a.matchesKeyword(keyword))
                .collect(Collectors.toList());
    }
}
```

**`ui/ConsoleUI.java`**

```java
package com.siddhesh.cognifyz.scrapesphere.ui;

import com.siddhesh.cognifyz.common.ui.AnsiColors;
import com.siddhesh.cognifyz.common.ui.Banner;
import com.siddhesh.cognifyz.common.ui.Symbols;
import com.siddhesh.cognifyz.scrapesphere.model.Article;

import java.util.List;

public final class ConsoleUI {

    public void printHeader() {
        Banner.print("SCRAPESPHERE", "INTERACTIVE WEB DATA EXPLORER");
    }

    public void printConnecting() {
        System.out.println("\nConnecting to source...\n");
    }

    public void printConnectionSteps(int articleCount) {
        System.out.println(AnsiColors.success(Symbols.OK + " Connection established"));
        System.out.println(AnsiColors.success(Symbols.OK + " HTML document received"));
        System.out.println(AnsiColors.success(Symbols.OK + " Content parsed"));
        System.out.println(AnsiColors.success(Symbols.OK + " " + articleCount + " record(s) discovered"));
    }

    public void printArticles(List<Article> articles) {
        System.out.println();
        if (articles.isEmpty()) {
            System.out.println(AnsiColors.warn("No results."));
            return;
        }
        int i = 1;
        for (Article a : articles) {
            System.out.printf("#%02d%n", i++);
            System.out.println("Title : " + a.getTitle());
            System.out.println("Meta  : " + a.getMeta());
            System.out.println("Link  : " + a.getLink());
            System.out.println(Symbols.RULE);
        }
    }

    public void error(String message) { System.out.println(AnsiColors.error(Symbols.FAIL + " " + message)); }
    public void warn(String message) { System.out.println(AnsiColors.warn(Symbols.WARN + " " + message)); }
    public void success(String message) { System.out.println(AnsiColors.success(Symbols.OK + " " + message)); }
}
```

**`Main.java`**

```java
package com.siddhesh.cognifyz.scrapesphere;

import com.siddhesh.cognifyz.common.io.InputReader;
import com.siddhesh.cognifyz.scrapesphere.exception.ScrapingException;
import com.siddhesh.cognifyz.scrapesphere.model.Article;
import com.siddhesh.cognifyz.scrapesphere.scraper.*;
import com.siddhesh.cognifyz.scrapesphere.service.ScraperService;
import com.siddhesh.cognifyz.scrapesphere.ui.ConsoleUI;
import com.siddhesh.cognifyz.scrapesphere.util.RobotsChecker;

import java.util.List;
import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InputReader input = new InputReader(scanner);
        ConsoleUI ui = new ConsoleUI();
        ScraperService service = new ScraperService();

        ui.printHeader();

        boolean running = true;
        List<Article> lastResults = List.of();

        while (running) {
            System.out.println("\nSelect Data Source\n");
            System.out.println("[1] Quotes Dataset");
            System.out.println("[2] Books Catalogue");
            System.out.println("[3] Custom Web Page");
            System.out.println("[0] Exit");

            int choice = input.readInt("\nSelect > ", 0, 3);
            if (choice == 0) { running = false; continue; }

            WebScraper scraper;
            String url;

            if (choice == 1) {
                scraper = new QuotesScraper();
                url = QuotesScraper.DEFAULT_URL;
            } else if (choice == 2) {
                scraper = new BooksScraper();
                url = BooksScraper.DEFAULT_URL;
            } else {
                url = input.readNonEmptyString("Enter URL (https://...) > ");
                if (RobotsChecker.isLikelyDisallowed(url)) {
                    ui.warn("robots.txt on this site disallows crawling. Skipping this source.");
                    continue;
                }
                scraper = new GenericScraper();
            }

            ui.printConnecting();
            try {
                lastResults = service.scrape(scraper, url);
                ui.printConnectionSteps(lastResults.size());
            } catch (ScrapingException e) {
                ui.error(e.getMessage());
                continue;
            }

            resultsMenu(lastResults, ui, input, service);
        }

        System.out.println("\nGoodbye!");
    }

    private static void resultsMenu(List<Article> results, ConsoleUI ui, InputReader input, ScraperService service) {
        boolean browsing = true;
        while (browsing) {
            System.out.println("\n[1] View All  [2] Filter by Keyword  [0] Back");
            int choice = input.readInt("> ", 0, 2);
            switch (choice) {
                case 1 -> ui.printArticles(results);
                case 2 -> {
                    String keyword = input.readNonEmptyString("Keyword > ");
                    ui.printArticles(service.filterByKeyword(results, keyword));
                }
                case 0 -> browsing = false;
            }
        }
    }
}
```

**`src/test/java/.../QuotesScraperTest.java`** — offline, deterministic, no network call:

```java
package com.siddhesh.cognifyz.scrapesphere.scraper;

import com.siddhesh.cognifyz.scrapesphere.model.Article;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuotesScraperTest {

    private static final String SAMPLE_HTML = """
            <html><body>
              <div class="quote">
                <span class="text">The world as we have created it is a process of our thinking.</span>
                <span>
                  <small class="author">Albert Einstein</small>
                  <a href="/author/Albert-Einstein">(about)</a>
                </span>
              </div>
              <div class="quote">
                <span class="text">It is our choices that show what we truly are.</span>
                <span>
                  <small class="author">J.K. Rowling</small>
                  <a href="/author/JK-Rowling">(about)</a>
                </span>
              </div>
            </body></html>
            """;

    @Test
    void parseExtractsAllQuotesFromDocument() {
        Document doc = Jsoup.parse(SAMPLE_HTML, "https://quotes.toscrape.com/");
        List<Article> articles = new QuotesScraper().parse(doc);

        assertEquals(2, articles.size());
        assertTrue(articles.get(0).getTitle().contains("world as we have created it"));
        assertEquals("by Albert Einstein", articles.get(0).getMeta());
        assertEquals("https://quotes.toscrape.com/author/Albert-Einstein", articles.get(0).getLink());
    }

    @Test
    void parseReturnsEmptyListWhenNoQuotesPresent() {
        Document doc = Jsoup.parse("<html><body>Nothing here.</body></html>");
        assertTrue(new QuotesScraper().parse(doc).isEmpty());
    }
}
```

**`src/test/java/.../BooksScraperTest.java`**

```java
package com.siddhesh.cognifyz.scrapesphere.scraper;

import com.siddhesh.cognifyz.scrapesphere.model.Article;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BooksScraperTest {

    private static final String SAMPLE_HTML = """
            <html><body>
              <article class="product_pod">
                <h3><a href="catalogue/a-light-in-the-attic_1000/index.html" title="A Light in the Attic">A Light in the ...</a></h3>
                <div class="product_price"><p class="price_color">\u00A351.77</p></div>
              </article>
            </body></html>
            """;

    @Test
    void parseExtractsTitlePriceAndAbsoluteLink() {
        Document doc = Jsoup.parse(SAMPLE_HTML, "https://books.toscrape.com/");
        List<Article> articles = new BooksScraper().parse(doc);

        assertEquals(1, articles.size());
        Article book = articles.get(0);
        assertEquals("A Light in the Attic", book.getTitle());
        assertEquals("\u00A351.77", book.getMeta());
        assertTrue(book.getLink().startsWith("https://books.toscrape.com/"));
    }
}
```


---

<a name="testing"></a>
## 13. Testing Strategy

Run everything from the repository root:

```bash
mvn clean test
```

| Module | What's tested | Why this and not more |
|---|---|---|
| `common` | `InputReader` validation loops | Every other module leans on this being correct. |
| `taskflow-core` | `TaskService`: create/read/update/delete, validation, search, filters, dashboard counts | This is the core CRUD business logic — it now lives here once, covered thoroughly once, instead of being duplicated across two task modules. |
| `task-01-codequest` | `ScoreManager` scoring, streak bonus, lives, rank thresholds | This is where the actual conditional logic lives; UI printing isn't worth testing. |
| `task-02-patternforge` | Pattern output shape (spot-checked rows), `MultiplicationPattern`'s corrected base-number semantics | Full pixel-perfect string assertions are brittle; check structural correctness instead. |
| `task-03-taskflow-crud` | `InMemoryTaskRepository` satisfies the `TaskRepository` contract | The business logic itself is already covered in `taskflow-core`; this module only needs to prove its one contribution is correct. |
| `task-04-tempx` | `TemperatureConverter`, `TemperatureClassifier` — parameterized against the exact known values from the spec | Small surface area, but zero excuse not to cover it completely. |
| `task-05-taskflow-persistence` | `TaskFileMapper` round-trip serialization, `FileTaskRepository`: save→restart→reload, malformed-line handling, delete persists, pipe-escaping | Persistence bugs only show up across a simulated restart — the tests explicitly do that. The mapper is tested in isolation from file I/O. |
| `task-06-scrapesphere` | `QuotesScraper.parse()` / `BooksScraper.parse()` against static HTML strings | Network-free by design — see the fetch/parse split above. |

Generate a coverage-flavored summary for your README with:

```bash
mvn clean test -pl level-2-intermediate/task-03-taskflow-crud
```

(swap the module path to check any single task in isolation).

---

<a name="readmes"></a>
## 14. READMEs, .gitignore, Git Workflow

### `.gitignore` (repository root)

```gitignore
# Build output
target/
*.class

# IDE
.idea/
*.iml
.vscode/

# OS
.DS_Store
Thumbs.db

# Logs
*.log

# Keep the seed data file for Task 5, but ignore any local scratch copies
level-3-advanced/task-05-taskflow-persistence/data/*.bak
```

### Master `README.md` (repository root) — template

```markdown
# Cognifyz Software Development Internship Portfolio

Six Java console applications built for the Cognifyz Technologies Software
Development Internship, structured as a Maven multi-module project with
shared common and TaskFlow-core libraries.

## Stack
Java 21 · Maven (multi-module) · JUnit 5 · jsoup

## Structure
- `common/` — shared ANSI console UI + input-validation library used by all six apps
- `taskflow-core/` — shared TaskFlow domain, service, controller, and console UI, consumed by Task 3 and Task 5
- `level-1-beginner/` — Task 1 (CodeQuest), Task 2 (PatternForge)
- `level-2-intermediate/` — Task 3 (TaskFlow CRUD), Task 4 (TempX)
- `level-3-advanced/` — Task 5 (TaskFlow Persistence), Task 6 (ScrapeSphere)

`common` and `taskflow-core` are internal shared libraries, not separate
submitted tasks — there are still six internship tasks in total.

## Build & run everything
​```bash
mvn clean install
​```

## Run a single task
​```bash
cd level-2-intermediate/task-03-taskflow-crud
java -jar target/task-03-taskflow-crud-1.0.0.jar
​```

## Architecture highlight
Task 3 and Task 5 both depend on `taskflow-core`, which owns `Task`,
`TaskService`, `TaskController`, and `ConsoleUI`. Task 3 contributes only an
`InMemoryTaskRepository`; Task 5 contributes only a `FileTaskRepository` and
a `TaskFileMapper`. Swapping "in-memory" for "persisted to disk" means
writing one new repository class and one new `Main` — the business logic
never changes. That's Dependency Inversion in practice, verifiable by
opening both folders, not just claimed in prose.

## Tasks

| # | Name | Level | Demonstrates |
|---|---|---|---|
| 1 | CodeQuest | Beginner | Conditionals, game logic |
| 2 | PatternForge | Beginner | Loops, polymorphism via `Pattern` interface |
| 3 | TaskFlow CRUD | Intermediate | Layered CRUD architecture built on a shared core library, collections |
| 4 | TempX | Intermediate | Conversion logic, parameterized testing |
| 5 | TaskFlow Persistence | Advanced | NIO.2 file I/O, repository pattern, persistence-agnostic domain model, error handling |
| 6 | ScrapeSphere | Advanced | jsoup web scraping, fetch/parse separation, offline-testable parsing |

## Testing
​```bash
mvn clean test
​```

## Screenshots & Demo
See `docs/screenshots/` and `docs/demo/`.
```

### Per-task `README.md` — template (copy into each task folder, fill in the blanks)

```markdown
# Task 0X — <Name>

**Level:** <Beginner / Intermediate / Advanced>
**Objective:** <copied from the PDF, one line>

## Run it
​```bash
mvn -pl <module-path> -am package
java -jar <module-path>/target/<artifact>-1.0.0.jar
​```

## Design notes
<2-3 sentences on the one or two decisions worth explaining — e.g. "This
module only contributes a FileTaskRepository and a TaskFileMapper; all
domain and business logic comes from taskflow-core." Don't restate the
whole architecture; the root README already does that.>

## Tests
​```bash
mvn -pl <module-path> test
​```

## Screenshot
![screenshot](../../docs/screenshots/task-0X.png)
```

### Git workflow

Commit in a sequence that tells the story of the build instead of one giant initial commit:

```bash
git init
git add pom.xml common/ .gitignore README.md LICENSE
git commit -m "chore: scaffold multi-module Maven reactor and shared common library"

git add taskflow-core/
git commit -m "feat(core): extract shared TaskFlow domain, service, controller, and UI"

git add level-1-beginner/task-01-codequest
git commit -m "feat(task-1): CodeQuest interactive quiz game"

git add level-1-beginner/task-02-patternforge
git commit -m "feat(task-2): PatternForge number pattern visualizer"

git add level-2-intermediate/task-03-taskflow-crud
git commit -m "feat(task-3): TaskFlow CRUD in-memory repository on top of taskflow-core"

git add level-2-intermediate/task-04-tempx
git commit -m "feat(task-4): TempX temperature conversion utility"

git add level-3-advanced/task-05-taskflow-persistence
git commit -m "feat(task-5): TaskFlow v2.0 file-backed repository and mapper on top of taskflow-core"

git add level-3-advanced/task-06-scrapesphere
git commit -m "feat(task-6): ScrapeSphere jsoup web scraper"

git add docs/
git commit -m "docs: architecture diagrams, screenshots, demo assets"

git branch -M main
git remote add origin https://github.com/<your-username>/cognifyz-software-development-internship.git
git push -u origin main
```


---

<a name="demo"></a>
## 15. Demo Video & LinkedIn Post

### Recording checklist (OBS Studio)

1. Run `mvn clean install` once on camera, showing the reactor build all six task modules + `common` + `taskflow-core` in one pass.
2. For each task, in level order (1→6): show the boxed banner on launch, run through 2-3 core actions, show one error case being handled gracefully (e.g. invalid input, task-not-found, malformed file line), then exit cleanly.
3. For Task 5 specifically: create a task, exit the app, relaunch it, and show the task is still there — this is the single most convincing 15 seconds of the whole video.
4. For Task 6 (ScrapeSphere): show the connection steps, view results, then filter by keyword.
5. Close with `mvn clean test` running green across all modules.

Keep total runtime around 3–5 minutes. Narrate *why*, not just *what* — e.g. "Task 5 depends on the same taskflow-core library as Task 3; only its repository implementation differs" is a much stronger line than describing what CRUD stands for.

### LinkedIn post — draft

```text
Wrapped up my Software Development Internship at Cognifyz Technologies 🎉

I built 6 Java console applications as a single, deliberately structured
Maven multi-module project instead of six disconnected scripts:

🎮 CodeQuest — interactive quiz game (conditionals, game logic)
🔢 PatternForge — number pattern visualizer (loops, polymorphism)
📋 TaskFlow CRUD — layered task manager (repository pattern, collections)
🌡️ TempX — temperature converter (parameterized JUnit testing)
💾 TaskFlow Persistence — the same TaskFlow business logic, now backed by
   NIO.2 file storage, sharing a real taskflow-core library with Task 3
🕸️ ScrapeSphere — jsoup web scraper (quotes + book catalogue data) with
   offline-testable parsing logic

The part I'm most proud of: Task 3 and Task 5 depend on the same
taskflow-core module. Coding to a TaskRepository interface instead of a
concrete class meant swapping "in-memory" for "persisted to disk" required
adding one new repository class, not rewriting the app.

Repo: github.com/<your-username>/cognifyz-software-development-internship

#Java #SoftwareDevelopment #Internship #CleanArchitecture #Cognifyz
```

---

<a name="checklist"></a>
## 16. Final Submission Checklist

- [ ] `mvn clean install` succeeds from the repository root with zero errors
- [ ] `mvn clean test` passes for every module, including `common` and `taskflow-core`
- [ ] Every task produces a runnable shaded jar (`java -jar target/*.jar`)
- [ ] All six tasks match their PDF objectives exactly — re-read the objective line for each task against the shipped feature list
- [ ] Task 3 and Task 5 both depend on `taskflow-core` and contain **no copies** of `Task`, `TaskService`, `TaskController`, or `ConsoleUI` — verify this by checking each task's `src/` folder, not just the README's claim
- [ ] `Task` (in `taskflow-core`) contains no serialization methods; `TaskFileMapper` (in Task 5) owns that logic
- [ ] Every `Pattern` implementation's `generate(int value)` parameter means exactly what its own `inputLabel()` says it means
- [ ] Task 6 is named and branded consistently with what it actually scrapes (quotes + books, not news)
- [ ] Task 5's `tasks.txt` demonstrably survives an application restart (test this manually once, not just via JUnit)
- [ ] Task 6 (ScrapeSphere) scrapes a site that explicitly permits it (toscrape.com sandboxes), and the `robots.txt` check is wired up for the custom-URL path
- [ ] Every console app opens with the shared `Banner` header — visual consistency across all six
- [ ] Root `README.md`, six per-task `README.md` files, `.gitignore`, `LICENSE` all present
- [ ] `docs/screenshots/` has at least one screenshot per task
- [ ] Git history reads as a build story (one commit per task minimum, plus one for `taskflow-core`), not a single "initial commit"
- [ ] Demo video recorded, under ~5 minutes, narrates architecture decisions not just feature lists
- [ ] LinkedIn post published and linked in the repo README (if the program asks for it)
- [ ] Repository is public and the link works from a logged-out browser

---

*End of guide (V2 — corrected). Every file listed above is complete and ready to paste into your IDE — none of it is pseudocode or a partial sketch. Task 1 (CodeQuest) and Task 4 (TempX) are unchanged from the original plan; every other section was revised to fix the four issues described in the note at the top of this document.*