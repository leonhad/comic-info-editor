package com.github.leonhad.components;

import com.github.leonhad.document.ImageMetadata;

import javax.swing.SwingUtilities;
import java.awt.image.BufferedImage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;

public final class PageImageLoader implements AutoCloseable {

    private final ExecutorService executor = Executors.newSingleThreadExecutor(task -> {
        var thread = new Thread(task, "page-image-loader");
        thread.setDaemon(true);
        return thread;
    });

    private Future<?> currentTask;
    private long requestId;

    public synchronized void load(ImageMetadata image, Consumer<BufferedImage> onLoaded) {
        var currentRequestId = ++requestId;
        if (currentTask != null) {
            currentTask.cancel(true);
        }

        currentTask = executor.submit(() -> {
            var decodedImage = image.getBuffer();
            SwingUtilities.invokeLater(() -> {
                synchronized (PageImageLoader.this) {
                    if (currentRequestId != requestId) {
                        return;
                    }
                }
                onLoaded.accept(decodedImage);
            });
        });
    }

    @Override
    public synchronized void close() {
        requestId++;
        if (currentTask != null) {
            currentTask.cancel(true);
        }
        executor.shutdownNow();
    }
}