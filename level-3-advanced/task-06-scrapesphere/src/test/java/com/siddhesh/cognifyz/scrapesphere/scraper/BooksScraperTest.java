package com.siddhesh.cognifyz.scrapesphere.scraper;

import com.siddhesh.cognifyz.scrapesphere.model.Article;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BooksScraperTest {

    private static final String SAMPLE_HTML = """
            <html><body>
              <article class="product_pod">
                <h3><a href="catalogue/a-light-in-the-attic_1000/index.html" title="A Light in the Attic">A Light in the ...</a></h3>
                <div class="product_price"><p class="price_color">\u00A351.77</p></div>
              </article>
            </body></html>
            """;

    @Test
    void parseExtractsTitlePriceAndAbsoluteLink() {
        Document doc = Jsoup.parse(SAMPLE_HTML, "https://books.toscrape.com/");
        List<Article> articles = new BooksScraper().parse(doc);

        assertEquals(1, articles.size());
        Article book = articles.get(0);
        assertEquals("A Light in the Attic", book.getTitle());
        assertEquals("\u00A351.77", book.getMeta());
        assertTrue(book.getLink().startsWith("https://books.toscrape.com/"));
    }
}
