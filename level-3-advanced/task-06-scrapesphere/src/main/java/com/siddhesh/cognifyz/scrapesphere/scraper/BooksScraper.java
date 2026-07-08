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
