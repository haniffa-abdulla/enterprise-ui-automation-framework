package com.automation.core.utils;

import com.automation.core.config.ConfigManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

/**
 * Utility for capturing browser screenshots as byte arrays (for Cucumber/Extent attachment)
 * and saving uniquely named PNG files to disk.
 */
public final class ScreenshotUtils {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
    }

    /**
     * Captures the current viewport as a PNG byte array.
     *
     * @param driver active {@link WebDriver}
     * @return PNG bytes, or an empty byte array if capture fails or driver is unavailable
     */
    public static byte[] captureAsBytes(WebDriver driver) {
        if (driver == null) {
            LOGGER.warn("Cannot capture screenshot: WebDriver is null.");
            return new byte[0];
        }
        if (!(driver instanceof TakesScreenshot)) {
            LOGGER.warn("WebDriver implementation {} does not support TakesScreenshot.", driver.getClass().getName());
            return new byte[0];
        }
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            LOGGER.error("Failed to capture screenshot as bytes: {}", e.getMessage(), e);
            return new byte[0];
        }
    }

    /**
     * Captures and saves a screenshot to the configured screenshot directory.
     *
     * @param driver     active {@link WebDriver}
     * @param namePrefix scenario or step label prefix
     * @return {@link Optional} containing the saved file path, or empty if capture/save fails
     */
    public static Optional<Path> saveScreenshot(WebDriver driver, String namePrefix) {
        Path outputDir = Paths.get(ConfigManager.getInstance().getScreenshotDir());
        return saveScreenshot(driver, outputDir, namePrefix);
    }

    /**
     * Captures and saves a screenshot to a specific target directory.
     *
     * @param driver     active {@link WebDriver}
     * @param directory  destination folder
     * @param namePrefix scenario or step label prefix
     * @return {@link Optional} containing the saved file path, or empty if capture/save fails
     */
    public static Optional<Path> saveScreenshot(WebDriver driver, Path directory, String namePrefix) {
        byte[] bytes = captureAsBytes(driver);
        if (bytes.length == 0) {
            return Optional.empty();
        }
        try {
            Files.createDirectories(directory);
            Path targetFile = directory.resolve(generateUniqueFileName(namePrefix));
            Files.write(targetFile, bytes);
            LOGGER.info("Saved screenshot to {}", targetFile.toAbsolutePath());
            return Optional.of(targetFile);
        } catch (IOException e) {
            LOGGER.error("Failed to save screenshot to {}: {}", directory, e.getMessage(), e);
            return Optional.empty();
        }
    }

    /**
     * Generates a filesystem-safe, unique PNG filename using a timestamp and short random token.
     *
     * @param prefix descriptive prefix (e.g., scenario name)
     * @return sanitized unique filename ending in {@code .png}
     */
    public static String generateUniqueFileName(String prefix) {
        String safePrefix = (prefix == null || prefix.trim().isEmpty())
                ? "screenshot"
                : prefix.trim().replaceAll("[^a-zA-Z0-9._-]+", "_");
        if (safePrefix.length() > 80) {
            safePrefix = safePrefix.substring(0, 80);
        }
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String suffix = UUID.randomUUID().toString().substring(0, 6);
        return safePrefix + "_" + timestamp + "_" + suffix + ".png";
    }
}
