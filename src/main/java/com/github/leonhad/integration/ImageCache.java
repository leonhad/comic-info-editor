package com.github.leonhad.integration;

import lombok.experimental.UtilityClass;

import javax.swing.*;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

@UtilityClass
public class ImageCache {

    private static final int MAX_CACHE_ENTRIES = 100;

    private static final Map<String, ImageIcon> CACHE = new LinkedHashMap<>(MAX_CACHE_ENTRIES, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, ImageIcon> eldest) {
            return size() > MAX_CACHE_ENTRIES;
        }
    };

    public static ImageIcon get(URL url) {
        return CACHE.computeIfAbsent(url.toString(), x -> new ImageIcon(url));
    }

    public static void clear() {
        CACHE.clear();
    }
}
