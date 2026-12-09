package com.ayush.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility for capturing browser screenshots for passed and failed tests.
 */
public final class ScreenshotUtils {

    private static final Path SCREENSHOT_ROOT = Paths.get("target", "screenshots");
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
    }

    public static Path captureScreenshot(WebDriver driver, String testName, String outcomeFolder) {
        if (driver == null) {
            return null;
        }
        try {
            Path targetDir = (outcomeFolder == null || outcomeFolder.isBlank())
                    ? SCREENSHOT_ROOT
                    : SCREENSHOT_ROOT.resolve(outcomeFolder);
            Files.createDirectories(targetDir);

            String safeName = testName.replaceAll("[^a-zA-Z0-9._-]", "_");
            String fileName = safeName + "_" + LocalDateTime.now().format(TS_FORMAT) + ".png";
            Path destination = targetDir.resolve(fileName);

            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(source.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
            return destination;
        } catch (IOException | RuntimeException e) {
            System.err.println("Failed to capture screenshot for " + testName + ": " + e.getMessage());
            return null;
        }
    }
}
