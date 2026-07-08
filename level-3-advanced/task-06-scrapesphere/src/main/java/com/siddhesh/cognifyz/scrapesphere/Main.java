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
