package com.github.leonhad.integration;

import org.junit.jupiter.api.Test;

import java.net.URL;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNull;

class MangaQueryTest {

    private final TestMangaQuery query = new TestMangaQuery();

    @Test
    void rejectsNonHttpsUrls() {
        assertNull(query.getUrl(Map.of("url", "http://example.com/image.jpg")));
        assertNull(query.getUrl(Map.of("url", "file:/tmp/image.jpg")));
    }

    private static class TestMangaQuery extends MangaQuery {
        @Override
        public List<Manga> search(String query) {
            return List.of();
        }

        URL getUrl(Map<String, Object> values) {
            return getURL(values, "url");
        }
    }
}