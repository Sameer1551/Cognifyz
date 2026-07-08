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
