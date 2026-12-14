
package com.p09.framework.reporting;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class ReportPackager {

    private ReportPackager() {
    }

    // Runs once when a new report execution is initialized.
    public static void prepareForExecution() {

        try {

            Path reportFolder =
                    Paths.get(ReportConstants.REPORT_FOLDER);

            Files.createDirectories(reportFolder);

            deleteIfExists(
                    Paths.get(
                            ReportConstants.REPORT_SCREENSHOT_FOLDER));

            deleteIfExists(
                    Paths.get(
                            ReportConstants.REPORT_ZIP_PATH));

            // Remove the previous HTML to prevent stale report sharing.
            deleteIfExists(
                    reportFolder.resolve(
                            ReportConstants.REPORT_NAME));

            Files.createDirectories(
                    Paths.get(
                            ReportConstants.REPORT_SCREENSHOT_FOLDER));

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to prepare report directory.",
                    e);
        }
    }

    public static Path createZip() {

        Path reportFile =
                Paths.get(ReportConstants.REPORT_FOLDER)
                        .resolve(ReportConstants.REPORT_NAME);

        Path screenshotsFolder =
                Paths.get(
                        ReportConstants.REPORT_SCREENSHOT_FOLDER);

        Path zipFile =
                Paths.get(ReportConstants.REPORT_ZIP_PATH);

        if (!Files.exists(reportFile)) {
            throw new IllegalStateException(
                    "Automation HTML report not found: "
                            + reportFile.toAbsolutePath());
        }

        try {

            Files.createDirectories(zipFile.getParent());

            try (OutputStream outputStream =
                         Files.newOutputStream(
                                 zipFile,
                                 StandardOpenOption.CREATE,
                                 StandardOpenOption.TRUNCATE_EXISTING);

                 ZipOutputStream zipOutputStream =
                         new ZipOutputStream(outputStream)) {

                // HTML report is placed at the ZIP root.
                addFile(
                        reportFile,
                        ReportConstants.REPORT_NAME,
                        zipOutputStream);

                // Include all screenshots recursively.
                if (Files.exists(screenshotsFolder)) {

                    try (var paths = Files.walk(screenshotsFolder)) {

                        paths.filter(Files::isRegularFile)
                                .sorted()
                                .forEach(path -> {

                                    String relativePath =
                                            "screenshots/"
                                                    + screenshotsFolder
                                                    .relativize(path)
                                                    .toString()
                                                    .replace("\\", "/");

                                    try {

                                        addFile(
                                                path,
                                                relativePath,
                                                zipOutputStream);

                                    } catch (IOException e) {

                                        throw new RuntimeException(e);
                                    }
                                });
                    }
                }
            }

            System.out.println(
                    "Portable report ZIP created: "
                            + zipFile.toAbsolutePath());

            return zipFile;

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to create portable report ZIP.",
                    e);
        }
    }

    private static void addFile(
            Path file,
            String entryName,
            ZipOutputStream zipOutputStream) throws IOException {

        zipOutputStream.putNextEntry(
                new ZipEntry(entryName));

        try (InputStream inputStream =
                     Files.newInputStream(file)) {

            inputStream.transferTo(zipOutputStream);
        }

        zipOutputStream.closeEntry();
    }

    private static void deleteIfExists(Path path)
            throws IOException {

        if (!Files.exists(path)) {
            return;
        }

        try (var paths = Files.walk(path)) {

            paths.sorted(Comparator.reverseOrder())
                    .forEach(item -> {

                        try {
                            Files.deleteIfExists(item);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
        }
    }
}
