package com.github.leonhad.fileformat.open;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

final class ArchiveReadLimits {

    static final int MAX_ENTRIES = 10_000;
    static final long MAX_ENTRY_SIZE = 64L * 1024 * 1024;
    static final long MAX_COMIC_INFO_SIZE = 10L * 1024 * 1024;
    static final long MAX_TOTAL_SIZE = 128L * 1024 * 1024;

    private final int maxEntries;
    private final long maxTotalSize;
    private int entryCount;
    private long totalSize;

    ArchiveReadLimits() {
        this(MAX_ENTRIES, MAX_TOTAL_SIZE);
    }

    ArchiveReadLimits(int maxEntries, long maxTotalSize) {
        this.maxEntries = maxEntries;
        this.maxTotalSize = maxTotalSize;
    }

    void beginEntry() throws IOException {
        if (++entryCount > maxEntries) {
            throw new IOException("Archive contains too many entries");
        }
    }

    byte[] read(InputStream input, long maxEntrySize) throws IOException {
        var output = new ByteArrayOutputStream();
        input.transferTo(newLimitedOutputStream(output, maxEntrySize));
        return output.toByteArray();
    }

    void discard(InputStream input) throws IOException {
        input.transferTo(newLimitedOutputStream(OutputStream.nullOutputStream(), ArchiveReadLimits.MAX_ENTRY_SIZE));
    }

    OutputStream newLimitedOutputStream(OutputStream output, long maxEntrySize) {
        return new OutputStream() {
            private long entrySize;

            @Override
            public void write(int value) throws IOException {
                checkSize(1);
                output.write(value);
                entrySize++;
                totalSize++;
            }

            @Override
            public void write(byte[] bytes, int offset, int length) throws IOException {
                if (length == 0) {
                    return;
                }
                checkSize(length);
                output.write(bytes, offset, length);
                entrySize += length;
                totalSize += length;
            }

            private void checkSize(long size) throws IOException {
                if (size > maxEntrySize - entrySize) {
                    throw new IOException("Archive entry exceeds the size limit");
                }
                if (size > maxTotalSize - totalSize) {
                    throw new IOException("Archive exceeds the total extracted size limit");
                }
            }
        };
    }
}