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
