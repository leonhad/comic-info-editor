package com.github.leonhad.fileformat.open;

import com.github.leonhad.document.ImageMetadata;
import com.github.leonhad.filefilters.CbzFilter;
import com.github.leonhad.filefilters.ZipFilter;
import com.github.leonhad.fileformat.FileFactory;
import com.github.leonhad.fileformat.FileOpener;
import lombok.Getter;

import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.zip.ZipFile;

public class ZipFileOpener extends FileOpener {

    @Getter
    private byte[] comicInfo;

    @Getter
    private List<ImageMetadata> imageList;

    @Override
    protected FileFilter[] getFilters() {
        return new FileFilter[]{
                new ZipFilter(),
                new CbzFilter()
        };
    }

    @Override
    public void open(File file) throws IOException {
        imageList = new ArrayList<>();
        comicInfo = null;

        try (var zipFile = new ZipFile(file)) {
            var limits = new ArchiveReadLimits();
            var entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                var entry = entries.nextElement();
                limits.beginEntry();

                if (entry.isDirectory()) {
                    continue;
                }

                var name = entry.getName();
                if (FileFactory.isValidImage(name)) {
                    try (var input = zipFile.getInputStream(entry)) {
                        imageList.add(new ImageMetadata(name, limits.read(input, ArchiveReadLimits.MAX_ENTRY_SIZE)));
                    }
                } else if ("ComicInfo.xml".equals(name)) {
                    try (var input = zipFile.getInputStream(entry)) {
                        comicInfo = limits.read(input, ArchiveReadLimits.MAX_COMIC_INFO_SIZE);
                    }
                }
            }

            imageList.sort(Comparator.comparing(ImageMetadata::getFileName, String.CASE_INSENSITIVE_ORDER));

            if (imageList.isEmpty()) {
                throw new IOException("No image found");
            }
        }
    }
}
