
package com.p09.framework.utilities;

import com.p09.framework.driver.DriverManager;
import com.p09.framework.reporting.ReportConstants;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public final class ScreenshotUtil {

    private static final String SCREENSHOT_FOLDER =
            "target/screenshots/";

    private ScreenshotUtil() {
    }

    // Existing screenshot method - retained for backward compatibility.
    public static String capture(String screenshotName) {

        File folder = new File(SCREENSHOT_FOLDER);

        if (!folder.exists()) {
            folder.mkdirs();
        }

        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));

        String filePath =
                SCREENSHOT_FOLDER
                        + screenshotName
                        + "_"
                        + timestamp
                        + ".png";

        try {

            File source =
                    ((TakesScreenshot) DriverManager.getDriver())
                            .getScreenshotAs(OutputType.FILE);

            File destination = new File(filePath);

            FileUtils.copyFile(source, destination);

            return destination.getAbsolutePath();

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to capture screenshot.",
                    e);
        }
    }

    // Captures screenshots directly into the portable report bundle.
    public static String captureForReport() {
        return captureForReport("Report_Screenshot");
    }

    public static String captureForReport(String screenshotName) {

        try {

            Path folder = Paths.get(
                    ReportConstants.REPORT_SCREENSHOT_FOLDER);

            Files.createDirectories(folder);

            String timestamp = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));

            String safeName = screenshotName.replaceAll(
                    "[^a-zA-Z0-9_-]", "_");

            String fileName =
                    safeName
                            + "_"
                            + timestamp
                            + "_"
                            + UUID.randomUUID().toString().substring(0, 8)
                            + ".png";

            Path destination = folder.resolve(fileName);

            File source =
                    ((TakesScreenshot) DriverManager.getDriver())
                            .getScreenshotAs(OutputType.FILE);

            Files.copy(
                    source.toPath(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING);

            // Always use forward slashes in HTML-relative paths.
            return "screenshots/" + fileName;

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to capture report screenshot.",
                    e);
        }
    }

    // Copies an existing screenshot into the portable report folder.
    public static String copyToReport(String screenshotPath) {

        try {

            if (screenshotPath == null
                    || screenshotPath.trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Screenshot path cannot be empty.");
            }

            Path source = Paths.get(screenshotPath)
                    .toAbsolutePath()
                    .normalize();

            if (!Files.exists(source)) {
                throw new IOException(
                        "Screenshot not found: " + source);
            }

            Path folder = Paths.get(
                    ReportConstants.REPORT_SCREENSHOT_FOLDER);

            Files.createDirectories(folder);

            String originalName = source.getFileName().toString();

            String extension = ".png";

            int extensionIndex = originalName.lastIndexOf('.');

            if (extensionIndex >= 0) {
                extension = originalName.substring(extensionIndex);
            }

            String fileName =
                    "Attached_"
                            + LocalDateTime.now().format(
                            DateTimeFormatter.ofPattern(
                                    "yyyyMMdd_HHmmss_SSS"))
                            + "_"
                            + UUID.randomUUID().toString().substring(0, 8)
                            + extension;

            Path destination = folder.resolve(fileName);

            Files.copy(
                    source,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING);

            return "screenshots/" + fileName;

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to copy screenshot into report bundle.",
                    e);
        }
    }
}
