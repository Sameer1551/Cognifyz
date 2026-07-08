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
