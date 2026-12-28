package org.mcaccess.minecraftaccess.utils;

import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * (Taken from
 * <a href="https://www.codejava.net/java-se/file-io/programmatically-extract-a-zip-file-using-java">here</a>)
 * This utility extracts files and directories of a standard zip file to a destination directory.
 *
 * @author www.codejava.net
 */
public class UnzipUtility {
    /**
     * Extracts a zip file to a destination directory (creating it if it does not exist).
     *
     * @param zipFilePath   path to the zip archive
     * @param destDirectory path to the destination directory
     */
    public void unzip(String zipFilePath, String destDirectory) throws IOException {
        Path destDir = Paths.get(destDirectory);
        Files.createDirectories(destDir);
        try (ZipInputStream zipIn = new ZipInputStream(new FileInputStream(zipFilePath))) {
            ZipEntry entry = zipIn.getNextEntry();
            // iterates over entries in the zip file
            while (entry != null) {
                Path filePath = destDir.resolve(entry.getName());
                if (!entry.isDirectory()) {
                    // if the entry is a file, extracts it
                    extractFile(zipIn, filePath);
                } else {
                    // if the entry is a directory, make the directory
                    Files.createDirectories(filePath);
                }
                zipIn.closeEntry();
                entry = zipIn.getNextEntry();
            }
        }
    }

    private void extractFile(ZipInputStream zipIn, Path filePath) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedOutputStream bos = new BufferedOutputStream(Files.newOutputStream(filePath))) {
            zipIn.transferTo(bos);
        }
    }
}
