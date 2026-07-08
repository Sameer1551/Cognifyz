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
