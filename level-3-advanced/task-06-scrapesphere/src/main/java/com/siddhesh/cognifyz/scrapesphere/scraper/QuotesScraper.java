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
