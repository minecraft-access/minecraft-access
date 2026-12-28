package org.mcaccess.minecraftaccess.features;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import lombok.extern.slf4j.Slf4j;
import net.minecraft.util.Util;
import org.apache.commons.io.FileUtils;

import org.mcaccess.minecraftaccess.utils.UnzipUtility;

@Slf4j
public class AutoLibrarySetup {
    public AutoLibrarySetup() {
    }

    public static boolean isAmd64() {
        String arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        return arch.equals("amd64") || arch.equals("x86_64");
    }

    public static boolean isX86() {
        String arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        return arch.equals("x86") || arch.equals("i386") || arch.equals("i686");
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

    private void downloadAndInstall() throws IOException {
        switch (Util.getPlatform()) {
            case WINDOWS -> {
                log.info("Downloading latest tolk build...");
                File tolkLatestBuildZip = new File(Paths.get("tolk-latest-build.zip").toAbsolutePath().toString());
                FileUtils.copyURLToFile(
                        URI.create("https://github.com/ndarilek/tolk/releases/download/refs%2Fheads%2Fmaster/tolk.zip").toURL(),
                        tolkLatestBuildZip
                );

                UnzipUtility unzipUtility = new UnzipUtility();
                File tempDirectoryPath = Paths.get("temp-tolk-latest").toAbsolutePath().toFile();
                unzipUtility.unzip(tolkLatestBuildZip.getAbsolutePath(), tempDirectoryPath.getAbsolutePath());

                log.info("Moving files...");
                String sourceDir = isX86() ? "x86" : "x64";
                FileUtils.copyDirectory(Paths.get(tempDirectoryPath.getAbsolutePath(), sourceDir).toFile(),
                        tempDirectoryPath.getParentFile());

                log.info("Deleting temp files...");
                FileUtils.delete(tolkLatestBuildZip);
                FileUtils.deleteDirectory(tempDirectoryPath);
                log.info("tolk library downloaded and installed.");
            }
            case LINUX -> {
                log.info("Downloading libspeechdwrapper.so ...");
                FileUtils.copyURLToFile(
                        URI.create("https://github.com/khanshoaib3/libspeechdwrapper/releases/download/v1.0.0/libspeechdwrapper.so").toURL(),
                        new File(Paths.get("libspeechdwrapper.so").toAbsolutePath().toString())
                );
                log.info("libspeechdwrapper.so downloaded and installed.");
            }
            default -> {
            }
        }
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
            case LINUX -> {
                requiredFiles.add("libspeechdwrapper.so");
            }
            default -> {
            }
        }

        return requiredFiles;
    }
}
