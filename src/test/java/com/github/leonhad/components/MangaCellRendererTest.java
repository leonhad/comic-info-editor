package com.github.leonhad.components;

import org.junit.jupiter.api.Test;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MangaCellRendererTest {

    @Test
    void onlyAllowsHttpsAniListHostsForCoverImages() throws Exception {
        assertTrue(MangaCellRenderer.isTrustedCoverImage(
                URI.create("https://s4.anilist.co/file/cover.jpg").toURL()));
        assertFalse(MangaCellRenderer.isTrustedCoverImage(
                URI.create("https://localhost/cover.jpg").toURL()));
        assertFalse(MangaCellRenderer.isTrustedCoverImage(
                URI.create("http://s4.anilist.co/file/cover.jpg").toURL()));
    }

    @Test
    void escapesApiDescriptionMarkup() {
        assertTrue(MangaCellRenderer.escapeHtml("<img src='file:/secret'>").contains("&lt;img"));
    }
}