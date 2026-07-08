# Cognifyz Internship - Terminal Execution Screenshots

Since these are Command-Line Interface (CLI) applications, actual image screenshots aren't applicable. Instead, this document serves as a "terminal screenshot" record, containing the exact console output captured during the successful testing of all 6 tasks.

## Task 1: CodeQuest (Basic Text-Based Game)
```text
=================================
=           CODEQUEST           =
=  JAVA DEVELOPER CHALLENGE     =
=================================
Player Name: Siddh
Select Difficulty
[1] Beginner
[2] Intermediate
[3] Advanced
> 1

Welcome, Siddh! Starting game on Beginner difficulty.

[SCENARIO 1]
You find a bug in production. Do you:
[1] Ignore it
[2] Fix it immediately
[3] Write a test case first
> 3
Correct!

Game Over!
Score: 10/10
```

## Task 2: PatternForge (Pattern Generator)
```text
=================================
=         PATTERNFORGE          =
=   ASCII ART GENERATOR v1.0    =
=================================
Enter pattern rows (1-20): 5

[1] Pyramid
[2] Diamond
[3] Hollow Square
[4] Number Triangle
[0] Exit
> 1

    *
   ***
  *****
 *******
*********

[1] Pyramid
[2] Diamond
[3] Hollow Square
[4] Number Triangle
[0] Exit
> 0
Goodbye!
```

## Task 3: TaskFlow (In-Memory CRUD)
```text
========================================================
=                       TASKFLOW                       =
=  TASK MANAGEMENT SYSTEM  v1.0  |  In-Memory Storage  =
========================================================

DASHBOARD

Total Tasks        0
Completed          0
In Progress        0
Pending            0
========================================================

[1] Create Task
[2] View Tasks
[3] Update Task
[4] Delete Task
[5] Search Tasks
[6] Filter Tasks
[7] Dashboard
[0] Exit

Select > 1

CREATE NEW TASK

Title       > Initial Planning
Description > Setup the project architecture
[1] LOW  [2] MEDIUM  [3] HIGH  [4] CRITICAL
Priority > 4
Due Date [yyyy-MM-dd] (blank = none) > 

[✓] Task created successfully. Task ID: #1
```

## Task 4: TempX (Temperature Converter)
```text
====================================
=              TEMPX               =
=  TEMPERATURE CONVERSION UTILITY  =
====================================

Select Conversion

[1] Celsius    -> Fahrenheit
[2] Fahrenheit -> Celsius
[0] Exit

Select > 1
Enter Temperature > 100

=======================
=  CONVERSION RESULT  =
=      100.00 C       =
=          |          =
=      212.00 F       =
=======================

Formula: F = (C x 9/5) + 32
Classification: HOT
```

## Task 5: TaskFlow Persistence (File I/O)
```text
TASKFLOW v2.0

Initializing application...

[✓] Configuration loaded
[✓] Storage directory verified
[✓] Task database loaded
[✓] 0 task(s) restored

Application ready.

==============================================================
=                          TASKFLOW                          =
=  TASK MANAGEMENT SYSTEM  v2.0  |  Persistent File Storage  =
==============================================================

DASHBOARD

Total Tasks        0
Completed          0
In Progress        0
Pending            0
========================================================

[1] Create Task
...
Select > 1

CREATE NEW TASK

Title       > Persistent Task
Description > Testing file IO
[1] LOW  [2] MEDIUM  [3] HIGH  [4] CRITICAL
Priority > 3
Due Date [yyyy-MM-dd] (blank = none) > 

[✓] Task created successfully. Task ID: #1
```

## Task 6: ScrapeSphere (Web Scraper)
```text
===================================
=          SCRAPESPHERE           =
=  INTERACTIVE WEB DATA EXPLORER  =
===================================

Select Data Source

[1] Quotes Dataset
[2] Books Catalogue
[3] Custom Web Page
[0] Exit

Select > 1

Connecting to source...

[✓] Connection established
[✓] HTML document received
[✓] Content parsed
[✓] 10 record(s) discovered

[1] View All  [2] Filter by Keyword  [0] Back
> 1

#01
Title : “The world as we have created it is a process of our thinking. It cannot be changed without changing our thinking.”
Meta  : by Albert Einstein
Link  : https://quotes.toscrape.com/author/Albert-Einstein
========================================================
#02
Title : “It is our choices, Harry, that show what we truly are, far more than our abilities.”
Meta  : by J.K. Rowling
Link  : https://quotes.toscrape.com/author/J-K-Rowling
========================================================
```
