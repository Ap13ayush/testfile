package com.ayush.utils;

import com.ayush.base.BaseTest;
import org.openqa.selenium.WebDriver;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * TestNG listener that captures screenshots on pass/failure and writes a standalone HTML report.
 */
public class TestListener implements ITestListener, ISuiteListener {

    private static final Path REPORT_PATH = Paths.get("target", "reports", "test-report.html");
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final List<TestRecord> records = Collections.synchronizedList(new ArrayList<>());
    private long suiteStartMillis;

    @Override
    public void onStart(ISuite suite) {
        suiteStartMillis = System.currentTimeMillis();
        records.clear();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        Path screenshotPath = captureForResult(result, "passed");
        record(result, "PASS", screenshotPath, "passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Path screenshotPath = captureForResult(result, "failed");
        record(result, "FAIL", screenshotPath, "failed");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        record(result, "SKIP", null, "");
    }

    @Override
    public void onFinish(ISuite suite) {
        writeHtmlReport(suite.getName());
    }

    private Path captureForResult(ITestResult result, String outcomeFolder) {
        Object instance = result.getInstance();
        if (!(instance instanceof BaseTest baseTest)) {
            return null;
        }
        WebDriver driver = baseTest.getDriver();
        Path screenshotPath = ScreenshotUtils.captureScreenshot(driver, result.getMethod().getMethodName(), outcomeFolder);
        if (screenshotPath != null) {
            Reporter.log(outcomeFolder + " screenshot saved to: " + screenshotPath.toAbsolutePath());
        }
        return screenshotPath;
    }

    private void record(ITestResult result, String status, Path screenshotPath, String outcomeFolder) {
        long durationMs = Math.max(0, result.getEndMillis() - result.getStartMillis());
        String description = result.getMethod().getDescription();
        String errorMessage = result.getThrowable() != null ? result.getThrowable().toString() : "";
        String relativeScreenshot = "";
        if (screenshotPath != null) {
            relativeScreenshot = "../screenshots/" + outcomeFolder + "/" + screenshotPath.getFileName();
        }
        records.add(new TestRecord(
                result.getTestClass().getName(),
                result.getMethod().getMethodName(),
                description != null ? description : "",
                status,
                durationMs,
                errorMessage,
                relativeScreenshot
        ));
    }

    private void writeHtmlReport(String suiteName) {
        long passed = records.stream().filter(r -> "PASS".equals(r.status)).count();
        long failed = records.stream().filter(r -> "FAIL".equals(r.status)).count();
        long skipped = records.stream().filter(r -> "SKIP".equals(r.status)).count();
        long totalDurationMs = Math.max(0, System.currentTimeMillis() - suiteStartMillis);

        StringBuilder rows = new StringBuilder();
        for (TestRecord r : records) {
            String badgeClass = switch (r.status) {
                case "PASS" -> "badge-pass";
                case "FAIL" -> "badge-fail";
                default -> "badge-skip";
            };
            String screenshotCell = r.screenshotHref.isEmpty()
                    ? "-"
                    : "<a href=\"" + escapeHtml(r.screenshotHref) + "\" target=\"_blank\">View Screenshot</a>";
            String errorCell = r.errorMessage.isEmpty() ? "-" : "<pre>" + escapeHtml(r.errorMessage) + "</pre>";

            rows.append("<tr>")
                    .append("<td>").append(escapeHtml(r.methodName)).append("</td>")
                    .append("<td>").append(escapeHtml(r.description)).append("</td>")
                    .append("<td><span class=\"badge ").append(badgeClass).append("\">").append(r.status).append("</span></td>")
                    .append("<td>").append(r.durationMs).append(" ms</td>")
                    .append("<td>").append(errorCell).append("</td>")
                    .append("<td>").append(screenshotCell).append("</td>")
                    .append("</tr>\n");
        }

        String html = """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <title>%s - Execution Report</title>
                    <style>
                        body { font-family: Arial, sans-serif; margin: 24px; background: #f8fafc; color: #0f172a; }
                        h1 { margin-bottom: 4px; }
                        .meta { color: #475569; margin-bottom: 20px; font-size: 14px; }
                        .summary { display: flex; gap: 16px; margin-bottom: 24px; }
                        .card { background: #fff; border: 1px solid #e2e8f0; border-radius: 8px; padding: 12px 20px; min-width: 110px; }
                        .card .label { font-size: 12px; color: #64748b; text-transform: uppercase; }
                        .card .value { font-size: 24px; font-weight: bold; margin-top: 4px; }
                        table { width: 100%%; border-collapse: collapse; background: #fff; border: 1px solid #e2e8f0; }
                        th, td { padding: 10px 12px; border-bottom: 1px solid #e2e8f0; text-align: left; vertical-align: top; font-size: 14px; }
                        th { background: #f1f5f9; }
                        .badge { padding: 3px 8px; border-radius: 4px; font-weight: bold; font-size: 12px; }
                        .badge-pass { background: #dcfce7; color: #166534; }
                        .badge-fail { background: #fee2e2; color: #991b1b; }
                        .badge-skip { background: #fef9c3; color: #854d0e; }
                        pre { margin: 0; white-space: pre-wrap; font-size: 12px; color: #991b1b; max-width: 420px; }
                    </style>
                </head>
                <body>
                    <h1>%s</h1>
                    <div class="meta">Generated: %s | Total Duration: %d ms</div>
                    <div class="summary">
                        <div class="card"><div class="label">Total</div><div class="value">%d</div></div>
                        <div class="card"><div class="label">Passed</div><div class="value">%d</div></div>
                        <div class="card"><div class="label">Failed</div><div class="value">%d</div></div>
                        <div class="card"><div class="label">Skipped</div><div class="value">%d</div></div>
                    </div>
                    <table>
                        <thead>
                            <tr>
                                <th>Test Method</th>
                                <th>Description</th>
                                <th>Status</th>
                                <th>Duration</th>
                                <th>Error</th>
                                <th>Screenshot</th>
                            </tr>
                        </thead>
                        <tbody>
                            %s
                        </tbody>
                    </table>
                </body>
                </html>
                """.formatted(
                escapeHtml(suiteName),
                escapeHtml(suiteName),
                LocalDateTime.now().format(DISPLAY_FORMAT),
                totalDurationMs,
                records.size(),
                passed,
                failed,
                skipped,
                rows.toString()
        );

        try {
            Files.createDirectories(REPORT_PATH.getParent());
            Files.writeString(REPORT_PATH, html, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Failed to write HTML test report: " + e.getMessage());
        }
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private record TestRecord(
            String className,
            String methodName,
            String description,
            String status,
            long durationMs,
            String errorMessage,
            String screenshotHref) {
    }
}
