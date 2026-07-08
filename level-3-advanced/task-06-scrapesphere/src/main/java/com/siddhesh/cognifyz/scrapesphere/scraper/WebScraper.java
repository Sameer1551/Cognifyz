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
