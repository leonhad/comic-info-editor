package com.github.leonhad.document;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImageMetadataTest {

    @Test
    void readsImageDimensionsAndDecodesOnDemand() throws IOException {
        byte[] image;
        try (var input = ImageMetadataTest.class.getResourceAsStream("/images/icon.png")) {
            assertNotNull(input);
            image = input.readAllBytes();
        }

        var metadata = new ImageMetadata("icon.png", image);
        assertTrue(metadata.getWidth() > 0);
        assertTrue(metadata.getHeight() > 0);
        assertNotNull(metadata.getBuffer());
    }
}