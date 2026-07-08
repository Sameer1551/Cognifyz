package com.siddhesh.cognifyz.scrapesphere.util;

import org.jsoup.Jsoup;

import java.net.URI;
import java.util.List;

/**
 * Lightweight, best-effort robots.txt check for user-supplied custom URLs.
 * Not a full robots.txt parser (no wildcard/user-agent group matching) —
 * just enough to catch an obvious blanket "Disallow: /" and warn the user
 * before they scrape a site that has asked crawlers not to.
 */
public final class RobotsChecker {

    private RobotsChecker() {}

    public static boolean isLikelyDisallowed(String targetUrl) {
        try {
            URI uri = URI.create(targetUrl);
            String robotsUrl = uri.getScheme() + "://" + uri.getHost() + "/robots.txt";
            String body = Jsoup.connect(robotsUrl).ignoreContentType(true).timeout(5_000).get().text();
            List<String> lines = body.lines().map(String::trim).toList();
            for (String line : lines) {
                if (line.equalsIgnoreCase("Disallow: /")) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            // If robots.txt can't be fetched or parsed, don't block the user — just proceed.
            return false;
        }
    }
}
