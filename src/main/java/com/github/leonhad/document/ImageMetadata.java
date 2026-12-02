package com.github.leonhad.document;

import lombok.Getter;
import lombok.extern.java.Log;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.logging.Level;

@Log
@Getter
public class ImageMetadata {

    private static final long MAX_IMAGE_PIXELS = 25_000_000L;

    private final String fileName;

    private byte[] image;

    private int width = -1;

    private int height = -1;

    public ImageMetadata(String fileName, byte[] image) {
        this.fileName = fileName;
        this.image = image;
    }

    public synchronized void setImage(byte[] image) {
        this.image = image;
        width = -1;
        height = -1;
    }

    public synchronized int getWidth() {
        readDimensions();
        return width;
    }

    public synchronized int getHeight() {
        readDimensions();
        return height;
    }

    public synchronized BufferedImage getBuffer() {
        if (image == null) {
            return null;
        }

        readDimensions();
        if (width <= 0 || height <= 0 || (long) width * height > MAX_IMAGE_PIXELS) {
            log.warning("Image dimensions exceed the decoding limit: " + fileName);
            return null;
        }

        try (var bais = new ByteArrayInputStream(image)) {
            return ImageIO.read(bais);
        } catch (IOException e) {
            log.log(Level.SEVERE, "Unexpected error loading image.", e);
            return null;
        }
    }

    private void readDimensions() {
        if (width >= 0) {
            return;
        }

        width = 0;
        height = 0;
        if (image == null) {
            return;
        }

        try (var bais = new ByteArrayInputStream(image);
             var input = ImageIO.createImageInputStream(bais)) {
            if (input == null) {
                return;
            }

            var readers = ImageIO.getImageReaders(input);
            if (readers.hasNext()) {
                var reader = readers.next();
                try {
                    reader.setInput(input, true, true);
                    width = reader.getWidth(0);
                    height = reader.getHeight(0);
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException e) {
            log.log(Level.SEVERE, "Unexpected error loading image dimensions.", e);
        }
    }
}
