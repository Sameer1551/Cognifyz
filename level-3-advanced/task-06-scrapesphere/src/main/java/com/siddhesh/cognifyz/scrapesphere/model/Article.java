package com.siddhesh.cognifyz.scrapesphere.model;

public final class Article {
    private final String title;
    private final String meta;   // author, price, or other secondary info depending on source
    private final String link;

    public Article(String title, String meta, String link) {
        this.title = title;
        this.meta = meta;
        this.link = link;
    }

    public String getTitle() { return title; }
    public String getMeta() { return meta; }
    public String getLink() { return link; }

    public boolean matchesKeyword(String keyword) {
        String needle = keyword.toLowerCase();
        return title.toLowerCase().contains(needle) || meta.toLowerCase().contains(needle);
    }
}
