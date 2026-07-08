# Task 06 — ScrapeSphere

**Level:** Advanced
**Objective:** Fetch data from a website and present it in a user-friendly way using a simple web scraping library.

## Run it
```bash
mvn -pl level-3-advanced/task-06-scrapesphere -am package
java -jar level-3-advanced/task-06-scrapesphere/target/task-06-scrapesphere-1.0.0.jar
```

## Design notes
ScrapeSphere separates the network fetching logic from the HTML parsing logic. This allows the parsers (e.g., `QuotesScraper`, `BooksScraper`) to be rigorously unit-tested offline without relying on real network calls, ensuring the tests remain fast, deterministic, and resilient to network dropouts.

## Tests
```bash
mvn -pl level-3-advanced/task-06-scrapesphere test
```

## Screenshot
![screenshot](../../docs/screenshots/task-06.png)
