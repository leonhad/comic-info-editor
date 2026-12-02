package com.github.leonhad.components;

import com.github.leonhad.document.ImageMetadata;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageImageLoaderTest {

    @Test
    void onlyDisplaysTheMostRecentlyRequestedPage() throws Exception {
        var oldPageStarted = new CountDownLatch(1);
        var releaseOldPage = new CountDownLatch(1);
        var latestPageLoaded = new CountDownLatch(1);
        var displayedImages = Collections.synchronizedList(new ArrayList<BufferedImage>());
        var callbackRanOnEventDispatchThread = new AtomicBoolean();
        var oldImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        var latestImage = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        var oldPage = new ImageMetadata("old.png", new byte[0]) {
            @Override
            public synchronized BufferedImage getBuffer() {
                oldPageStarted.countDown();
                while (true) {
                    try {
                        releaseOldPage.await();
                        return oldImage;
                    } catch (InterruptedException ignored) {
                        // Keep the simulated decode running after cancellation.
                    }
                }
            }
        };
        var latestPage = new ImageMetadata("latest.png", new byte[0]) {
            @Override
            public BufferedImage getBuffer() {
                return latestImage;
            }
        };

        try (var loader = new PageImageLoader()) {
            loader.load(oldPage, displayedImages::add);
            assertTrue(oldPageStarted.await(5, TimeUnit.SECONDS));

            loader.load(latestPage, image -> {
                displayedImages.add(image);
                callbackRanOnEventDispatchThread.set(javax.swing.SwingUtilities.isEventDispatchThread());
                latestPageLoaded.countDown();
            });
            releaseOldPage.countDown();

            assertTrue(latestPageLoaded.await(5, TimeUnit.SECONDS));
            assertEquals(1, displayedImages.size());
            assertSame(latestImage, displayedImages.get(0));
            assertTrue(callbackRanOnEventDispatchThread.get());
        } finally {
            releaseOldPage.countDown();
        }
    }
}