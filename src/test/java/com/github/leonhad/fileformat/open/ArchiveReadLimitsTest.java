package com.github.leonhad.fileformat.open;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ArchiveReadLimitsTest {

    @Test
    void rejectsArchivesWithTooManyEntries() throws IOException {
        var limits = new ArchiveReadLimits(1, 10);
        limits.beginEntry();

        assertThrows(IOException.class, limits::beginEntry);
    }

    @Test
    void enforcesPerEntryAndTotalExpandedSizeLimits() throws IOException {
        var limits = new ArchiveReadLimits(2, 3);
        limits.beginEntry();
        limits.read(new ByteArrayInputStream(new byte[]{1, 2}), 2);

        limits.beginEntry();
        assertThrows(IOException.class,
                () -> limits.read(new ByteArrayInputStream(new byte[]{3, 4}), 2));

        var perEntryLimit = new ArchiveReadLimits(2, 10);
        perEntryLimit.beginEntry();
        assertThrows(IOException.class,
                () -> perEntryLimit.read(new ByteArrayInputStream(new byte[]{1, 2, 3}), 2));
    }
}