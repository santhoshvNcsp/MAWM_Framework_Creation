package com.p09.framework.reporting;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.p09.framework.config.ConfigManager;
import com.p09.framework.utilities.ScreenshotUtil;

public final class ReportManager {

    private static final ReportManager INSTANCE =
            new ReportManager();

    private ReportManager() {
    }

    public static ReportManager getInstance() {
        return INSTANCE;
    }

    public void initialize() {

        ReportEngine.initialize();
    }

    public void createScenario(String scenarioName) {

        ReportEngine.createScenario(scenarioName);
    }

    public void createStep(String stepName) {

        ReportEngine.createStep(stepName);
    }

    public void pass(String message) {

        log(
                StepStatus.PASS,
                message
        );
    }

    public void fail(String message) {

        try {

            String screenshotPath =
                    ScreenshotUtil.capture(
                            message.replaceAll(
                                    "[^a-zA-Z0-9_-]",
                                    "_"
                            )
                    );

            // NEW: keep the screenshot for the PDF detail pages
            ReportEngine.recordStepScreenshot(screenshotPath);

            if (ReportEngine.getCurrentStep() != null) {

                // NEW: keep the failure message for the PDF detail pages + error summary
                record(StepStatus.FAIL, message);

                ReportEngine.getCurrentStep()
                        .fail(
                                message,
                                MediaEntityBuilder
                                        .createScreenCaptureFromPath(
                                                screenshotPath
                                        )
                                        .build()
                        );

            } else {

                log(
                        StepStatus.FAIL,
                        message
                );
            }

            // IMPORTANT:
            // Report failure must make the whole scenario fail.
            ReportEngine.markFailureReported();
            ReportEngine.markScenarioFailure();

        } catch (Exception e) {

            // Even if screenshot/report attachment fails,
            // the actual operation must remain a failure.
            log(
                    StepStatus.FAIL,
                    message
            );

            ReportEngine.markScenarioFailure();
        }
        if (!ConfigManager.getBoolean("continue.on.failure")) {

            throw new RuntimeException(message);
        }
    }

    public void failWithScreenshot(
            String message,
            String screenshotPath) {
        ReportEngine.markScenarioFailure();

        try {

            // NEW
            ReportEngine.recordStepScreenshot(screenshotPath);

            if (ReportEngine.getCurrentStep() != null) {

                // NEW
                record(StepStatus.FAIL, message);

                ReportEngine.getCurrentStep()
                        .fail(
                                message,
                                MediaEntityBuilder
                                        .createScreenCaptureFromPath(
                                                screenshotPath
                                        )
                                        .build()
                        );

            } else {

                log(
                        StepStatus.FAIL,
                        message
                );
            }

            ReportEngine.markFailureReported();

        } catch (Exception e) {

            log(
                    StepStatus.FAIL,
                    message
            );
        }
    }

    public void info(String message) {

        log(
                StepStatus.INFO,
                message
        );
    }

    public void warning(String message) {

        log(
                StepStatus.WARNING,
                message
        );
    }

    public void attachScreenshot(String screenshotPath) {

        try {

            // NEW
            ReportEngine.recordStepScreenshot(screenshotPath);

            if (ReportEngine.getCurrentStep() != null) {

                ReportEngine.getCurrentStep()
                        .info(
                                MediaEntityBuilder
                                        .createScreenCaptureFromPath(
                                                screenshotPath
                                        )
                                        .build()
                        );
            }

        } catch (Exception ignored) {

            // Screenshot attachment must not break
            // the actual automation flow.
        }
    }

    public void flush() {

        ReportEngine.flush();
    }

    /**
     * NEW: copies a log line into the PDF data (and, for failures, the
     * Error Summary). Extent output is unchanged.
     */
    private void record(
            StepStatus status,
            String message) {

        ReportEngine.recordStepLog(status.name(), message);

        if (status == StepStatus.FAIL) {

            ReportEngine.recordError(message);
        }
    }

    private void log(
            StepStatus status,
            String message) {

        if (ReportEngine.getCurrentStep() == null) {
            return;
        }

        // NEW
        record(status, message);

        switch (status) {

            case PASS -> {

                ReportEngine.getCurrentStep()
                        .pass(message);
            }

            case FAIL -> {

                // IMPORTANT:
                // A report FAIL is a scenario FAIL.
                ReportEngine.markScenarioFailure();

                ReportEngine.getCurrentStep()
                        .fail(message);
            }

            case INFO -> {

                ReportEngine.getCurrentStep()
                        .info(message);
            }

            case WARNING -> {

                ReportEngine.getCurrentStep()
                        .warning(message);
            }

            case SKIP -> {

                ReportEngine.markScenarioFailure();

                ReportEngine.getCurrentStep()
                        .skip(message);
            }
        }
    }

    public void addReportStepWithScreenshot(
            StepStatus status,
            String message) {
        if (status == StepStatus.FAIL) {

            ReportEngine.markScenarioFailure();
        }

        try {

            String screenshotPath =
                    ScreenshotUtil.capture(
                            message.replaceAll(
                                    "[^a-zA-Z0-9_-]",
                                    "_"
                            )
                    );

            // NEW
            ReportEngine.recordStepScreenshot(screenshotPath);

            if (ReportEngine.getCurrentStep() != null) {

                // NEW
                record(status, message);

                ReportEngine.getCurrentStep()
                        .log(
                                statusToExtentStatus(status),
                                message,
                                MediaEntityBuilder
                                        .createScreenCaptureFromPath(
                                                screenshotPath
                                        )
                                        .build()
                        );
            }

            if (status == StepStatus.FAIL) {

                ReportEngine.markFailureReported();
            }

        } catch (Exception e) {

            log(
                    status,
                    message
            );

            if (status == StepStatus.FAIL) {

                ReportEngine.markScenarioFailure();
                ReportEngine.markFailureReported();
            }

            try {

                warning(
                        "Unable to capture screenshot: "
                                + e.getMessage()
                );

            } catch (Exception ignored) {
                // Never mask the actual automation/report failure.
            }
        }
    }

    private com.aventstack.extentreports.Status
    statusToExtentStatus(StepStatus status) {

        return switch (status) {

            case PASS ->
                    com.aventstack.extentreports.Status.PASS;

            case FAIL ->
                    com.aventstack.extentreports.Status.FAIL;

            case INFO ->
                    com.aventstack.extentreports.Status.INFO;

            case WARNING ->
                    com.aventstack.extentreports.Status.WARNING;

            case SKIP ->
                    com.aventstack.extentreports.Status.SKIP;
        };
    }

    public void addReportStepWithoutScreenshot(
            StepStatus status,
            String message) {

        log(
                status,
                message
        );
    }

    public String getReportPath() {

        return ReportEngine.getReportPath();
    }
}
