package org.mcaccess.minecraftaccess.features;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import lombok.extern.slf4j.Slf4j;
import net.minecraft.util.Util;

import org.mcaccess.minecraftaccess.utils.UnzipUtility;

@Slf4j
public class AutoLibrarySetup {
    private static final int HASH_BUFFER_SIZE = 8192;

    private static final URI TOLK_ZIP_URI = URI.create(
            "https://github.com/ndarilek/tolk/releases/download/refs%2Fheads%2Fmaster/tolk.zip"
    );
    private static final String TOLK_ZIP_SHA256 = "76879fe7fefdb553ae30891284903e4b569bba190e23dbf51e54b5876c254c19";

    private static final URI LIBSPEECHDWRAPPER_URI = URI.create(
            "https://github.com/khanshoaib3/libspeechdwrapper/releases/download/v1.0.0/libspeechdwrapper.so"
    );
    private static final String LIBSPEECHDWRAPPER_SHA256 = "b16c532c65347afaa2db71d903e65b81eb4ea3435110af4587c4204abc130591";

    public AutoLibrarySetup() {
    }

    public void initialize() {
        switch (Util.getPlatform()) {
            case WINDOWS -> {
                if (!isAmd64() && !isX86()) {
                    log.warn("Skipping native library setup on unsupported Windows architecture: {}", System.getProperty("os.arch"));
                    return;
                }
            }
            case LINUX -> {
                if (!isAmd64()) {
                    log.warn("Skipping native library setup on unsupported Linux architecture: {}", System.getProperty("os.arch"));
                    return;
                }
            }
            default -> {
                return;
            }
        }

        try {
            if (checkInstalled()) return;
            downloadAndInstall();
        } catch (IOException e) {
            log.error("An error occurred while downloading library.", e);
        }
    }

    public static boolean isAmd64() {
        String arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        return arch.equals("amd64") || arch.equals("x86_64");
    }

    public static boolean isX86() {
        String arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        return arch.equals("x86") || arch.equals("i386") || arch.equals("i686");
    }

    private void downloadAndInstall() throws IOException {
        switch (Util.getPlatform()) {
            case WINDOWS -> {
                log.info("Downloading latest tolk build...");
                Path tolkLatestBuildZip = Files.createTempFile("tolk", ".zip");
                Path tempDirectoryPath = null;
                try {
                    downloadFile(TOLK_ZIP_URI, tolkLatestBuildZip);
                    verifySha256(tolkLatestBuildZip, TOLK_ZIP_SHA256);

                    tempDirectoryPath = Files.createTempDirectory("temp-tolk-latest");
                    UnzipUtility unzipUtility = new UnzipUtility();
                    unzipUtility.unzip(tolkLatestBuildZip, tempDirectoryPath);

                    log.info("Moving files...");
                    String sourceDir = isX86() ? "x86" : "x64";
                    copyDirectory(tempDirectoryPath.resolve(sourceDir), Paths.get("").toAbsolutePath());

                    log.info("tolk library downloaded and installed.");
                } finally {
                    log.info("Deleting temp files...");
                    Files.deleteIfExists(tolkLatestBuildZip);
                    if (tempDirectoryPath != null) {
                        deleteDirectory(tempDirectoryPath);
                    }
                }
            }
            case LINUX -> {
                log.info("Downloading libspeechdwrapper.so ...");
                Path tempLibraryPath = Files.createTempFile("libspeechdwrapper", ".so");
                Path targetLibraryPath = Paths.get("libspeechdwrapper.so").toAbsolutePath();
                try {
                    downloadFile(LIBSPEECHDWRAPPER_URI, tempLibraryPath);
                    verifySha256(tempLibraryPath, LIBSPEECHDWRAPPER_SHA256);
                    Files.move(tempLibraryPath, targetLibraryPath, StandardCopyOption.REPLACE_EXISTING);
                    log.info("libspeechdwrapper.so downloaded and installed.");
                } finally {
                    Files.deleteIfExists(tempLibraryPath);
                }
            }
            default -> {
            }
        }
    }

    private static void downloadFile(URI uri, Path destination) throws IOException {
        try (InputStream inputStream = uri.toURL().openStream()) {
            Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void copyDirectory(Path source, Path target) throws IOException {
        try (Stream<Path> paths = Files.walk(source)) {
            for (Path path : paths.toList()) {
                Path destination = target.resolve(source.relativize(path));
                if (Files.isDirectory(path)) {
                    Files.createDirectories(destination);
                } else {
                    Files.copy(path, destination, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private static void deleteDirectory(Path directory) throws IOException {
        if (!Files.exists(directory)) {
            return;
        }
        List<Path> pathsToDelete;
        try (Stream<Path> paths = Files.walk(directory)) {
            pathsToDelete = paths.sorted(Comparator.reverseOrder()).toList();
        }
        for (Path path : pathsToDelete) {
            Files.deleteIfExists(path);
        }
    }

    private static void verifySha256(Path file, String expectedSha256) throws IOException {
        String actualSha256 = computeSha256(file);
        if (!expectedSha256.equalsIgnoreCase(actualSha256)) {
            throw new IOException(String.format("SHA-256 checksum mismatch for %s: expected %s, got %s",
                    file.getFileName(), expectedSha256, actualSha256));
        }
    }

    private static String computeSha256(Path file) throws IOException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }

        try (InputStream inputStream = Files.newInputStream(file)) {
            byte[] buffer = new byte[HASH_BUFFER_SIZE];
            int bytesRead = inputStream.read(buffer);
            while (bytesRead != -1) {
                digest.update(buffer, 0, bytesRead);
                bytesRead = inputStream.read(buffer);
            }
        }

        return HexFormat.of().formatHex(digest.digest());
    }

    private boolean checkInstalled() {
        log.info("Checking for installed files...");

        for (String libraryName : getRequiredLibraryNames()) {
            log.debug("Checking for {}", libraryName);
            if (!Files.exists(Paths.get(libraryName).toAbsolutePath())) {
                log.error("{} file not found.", libraryName);
                return false;
            }
        }

        log.info("All files are installed.");
        return true;
    }

    private List<String> getRequiredLibraryNames() {
        List<String> requiredFiles = new ArrayList<>();
        switch (Util.getPlatform()) {
            case WINDOWS -> {
                requiredFiles.add("Tolk.dll");
                if (isX86()) {
                    requiredFiles.add("nvdaControllerClient32.dll");
                    requiredFiles.add("SAAPI32.dll");
                    requiredFiles.add("dolapi32.dll");
                } else {
                    requiredFiles.add("nvdaControllerClient64.dll");
                    requiredFiles.add("SAAPI64.dll");
                }
            }
            case LINUX -> requiredFiles.add("libspeechdwrapper.so");
            default -> {
            }
        }

        return requiredFiles;
    }
}
