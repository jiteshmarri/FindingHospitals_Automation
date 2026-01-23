package Listners;

import io.qameta.allure.Allure;
import org.testng.*;
import org.testng.xml.XmlSuite;
import org.openqa.selenium.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.*;

public class HeuristicAiReportListener implements ITestListener, ISuiteListener {

    private static class TestRecord {
        String name;
        String className;
        String status; // PASSED / FAILED / SKIPPED
        String url;
        String error;
        String screenshotPath;
        String lastLogs;
        String diagnosis;      // AI-style root cause
        String howToFix;       // concrete steps
        String suggestion;     // locator/wait snippet
        String sanity;         // extra validations to add
        String copilotPrompt;  // prompt text you can paste into Copilot Chat
    }

    private final List<TestRecord> records = Collections.synchronizedList(new ArrayList<>());
    private String logFilePath;
    private int logTailLines;

    @Override
    public void onStart(ISuite suite) {
        // Defaults; keep it config-driven if you want later via config.properties
        logFilePath = System.getProperty("user.dir") + "/Logs/automation.log";
        logTailLines = 300;

        try {
            Files.createDirectories(Path.of(System.getProperty("user.dir"), "AIReports", "screenshots"));
        } catch (Exception ignored) {}
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        records.add(baseRecord(result, "PASSED"));
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        TestRecord r = baseRecord(result, "SKIPPED");
        r.error = throwableToString(result.getThrowable());
        records.add(r);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        TestRecord r = baseRecord(result, "FAILED");

        // Try to get WebDriver from context (make sure BaseTest stores it; see note below)
        Object drv = result.getTestContext().getAttribute("driver");
        if (drv instanceof WebDriver driver) {
            try { r.url = driver.getCurrentUrl(); } catch (Exception ignored) {}
            // Screenshot
            try {
                byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                String ssPath = System.getProperty("user.dir")
                        + "/AIReports/screenshots/" + r.name + ".png";
                Files.write(Path.of(ssPath), png);
                r.screenshotPath = ssPath;

                // Allure attach (optional)
                Allure.addAttachment("Failure Screenshot", "image/png",
                        new ByteArrayInputStream(png), ".png");
            } catch (Exception ignored) {}
        }

        r.error = throwableToString(result.getThrowable());
        r.lastLogs = tail(logFilePath, logTailLines);

        // Heuristic analysis (no external AI)
        HeuristicOutput ho = HeuristicEngine.analyze(r.error, r.lastLogs);
        r.diagnosis  = ho.diagnosis;
        r.howToFix   = ho.howToFix;
        r.suggestion = ho.suggestion;
        r.sanity     = ho.sanity;

        // Build a Copilot-ready prompt for you to paste in IDE
        r.copilotPrompt = buildCopilotPrompt(r);

        // Allure attach prompt + analysis (optional)
        Allure.addAttachment("AI-style Diagnosis (Heuristic)", "text/plain",
                new ByteArrayInputStream(
                        (r.diagnosis + "\n\nHOW TO FIX:\n" + r.howToFix + "\n\nSUGGESTION:\n" + r.suggestion).getBytes(StandardCharsets.UTF_8)
                ),
                ".txt");

        records.add(r);
    }

    @Override
    public void onFinish(ISuite suite) {
        String html = buildHtmlReport(suite.getXmlSuite());
        Path out = Path.of(System.getProperty("user.dir"), "AIReports", "ai-report.html");
        try {
            Files.writeString(out, html, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            System.out.println("AI Report generated at: " + out);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ---- Helpers ----

    private TestRecord baseRecord(ITestResult result, String status) {
        TestRecord r = new TestRecord();
        r.name = result.getMethod().getMethodName();
        r.className = result.getTestClass().getName();
        r.status = status;
        return r;
    }

    private String throwableToString(Throwable t) {
        if (t == null) return "";
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    private String tail(String path, int lines) {
        try {
            Path p = Path.of(path);
            if (!Files.exists(p)) return "(log file not found: " + path + ")";
            List<String> all = Files.readAllLines(p, StandardCharsets.UTF_8);
            int from = Math.max(0, all.size() - lines);
            return String.join("\n", all.subList(from, all.size()));
        } catch (Exception e) {
            return "(failed to read logs: " + e.getMessage() + ")";
        }
    }

    private String buildCopilotPrompt(TestRecord r) {
        String errShort = r.error == null ? "" : r.error.substring(0, Math.min(r.error.length(), 1500));
        String logsShort = r.lastLogs == null ? "" : r.lastLogs.substring(0, Math.min(r.lastLogs.length(), 1500));
        return """
        You are my coding assistant inside IntelliJ. Help me fix this failing Selenium+TestNG test.

        Test: %s.%s
        URL: %s

        Stack trace (trimmed):
        %s

        Recent Logs (trimmed):
        %s

        Provide:
        1) Likely root cause in 1-2 sentences.
        2) Concrete code changes with Java snippets (locators/waits).
        3) A safer locator based on typical practo.com markup (prefer id, name, data-*; avoid brittle class).
        4) A sanity check I should add after the action.

        Keep it short and specific.
        """.formatted(r.className, r.name, r.url == null ? "(unknown)" : r.url, errShort, logsShort);
    }

    private String buildHtmlReport(XmlSuite suite) {
        long passed = records.stream().filter(r -> "PASSED".equals(r.status)).count();
        long failed = records.stream().filter(r -> "FAILED".equals(r.status)).count();
        long skipped = records.stream().filter(r -> "SKIPPED".equals(r.status)).count();

        StringBuilder sb = new StringBuilder();
        sb.append("""
        <!doctype html>
        <html><head><meta charset="utf-8">
        <title>AI-style Test Report (Heuristic)</title>
        <style>
          body{font-family:Segoe UI,Arial,sans-serif;margin:20px;}
          .sec{margin-bottom:28px;}
          .failed{background:#ffecec;border-left:4px solid #ff4d4f;padding:12px;}
          .passed{background:#ecfff0;border-left:4px solid #52c41a;padding:12px;}
          .skipped{background:#fffbe6;border-left:4px solid #faad14;padding:12px;}
          pre{background:#f7f7f7;padding:10px;overflow:auto;}
          code{white-space:pre-wrap;}
          .prompt{background:#f0f7ff;border-left:4px solid #1890ff;padding:12px;}
          img{max-width:900px;border:1px solid #ddd;}
          summary{cursor:pointer;}
        </style>
        </head><body>
        <h1>AI-style Test Report (Heuristic)</h1>
        <div class="sec">
          <b>Suite:</b> %s<br/>
          <b>Generated:</b> %s
        </div>
        <div class="sec">
          <h2>Summary</h2>
          <ul>
            <li>Passed: %d</li>
            <li>Failed: %d</li>
            <li>Skipped: %d</li>
          </ul>
        </div>
        """.formatted(
                esc(suite.getName()),
                LocalDateTime.now(),
                passed, failed, skipped
        ));

        if (passed > 0) {
            sb.append("<div class='sec'><h2>Passed</h2>");
            records.stream().filter(r -> "PASSED".equals(r.status))
                    .forEach(r -> sb.append("<div class='passed'><b>")
                            .append(esc(r.className)).append(".").append(esc(r.name))
                            .append("</b></div>"));
            sb.append("</div>");
        }
        if (skipped > 0) {
            sb.append("<div class='sec'><h2>Skipped</h2>");
            records.stream().filter(r -> "SKIPPED".equals(r.status))
                    .forEach(r -> sb.append("<div class='skipped'><b>")
                            .append(esc(r.className)).append(".").append(esc(r.name))
                            .append("</b></div>"));
            sb.append("</div>");
        }

        if (failed > 0) {
            sb.append("<div class='sec'><h2>Failures (with Heuristic Analysis)</h2>");
            records.stream().filter(r -> "FAILED".equals(r.status)).forEach(r -> {
                sb.append("<div class='failed'>")
                  .append("<h3>").append(esc(r.className)).append(".").append(esc(r.name)).append("</h3>");
                if (r.url != null) sb.append("<div><b>URL:</b> ").append(esc(r.url)).append("</div>");
                if (r.screenshotPath != null) {
                    String rel = relPath(r.screenshotPath);
                    sb.append("<div><b>Screenshot:</b><br/><img src='").append(rel).append("'/></div>");
                }
                if (r.error != null) {
                    sb.append("<details><summary><b>Stack Trace</b></summary><pre><code>")
                      .append(esc(r.error)).append("</code></pre></details>");
                }
                if (r.lastLogs != null) {
                    sb.append("<details><summary><b>Recent Logs</b></summary><pre><code>")
                      .append(esc(r.lastLogs)).append("</code></pre></details>");
                }
                // AI-style sections
                if (r.diagnosis != null) {
                    sb.append("<h4>Likely Root Cause</h4><pre><code>").append(esc(r.diagnosis)).append("</code></pre>");
                }
                if (r.howToFix != null) {
                    sb.append("<h4>How to Fix</h4><pre><code>").append(esc(r.howToFix)).append("</code></pre>");
                }
                if (r.suggestion != null) {
                    sb.append("<h4>Suggested Locator/Wait</h4><pre><code>").append(esc(r.suggestion)).append("</code></pre>");
                }
                if (r.sanity != null) {
                    sb.append("<h4>Sanity Check to Add</h4><pre><code>").append(esc(r.sanity)).append("</code></pre>");
                }
                if (r.copilotPrompt != null) {
                    sb.append("<details><summary><b>Copilot Prompt (paste in IDE)</b></summary><div class='prompt'><pre><code>")
                      .append(esc(r.copilotPrompt)).append("</code></pre></div></details>");
                }
                sb.append("</div>");
            });
            sb.append("</div>");
        }

        // Suggestions block
        sb.append("""
        <div class='sec'>
          <h2>Suggested Additions</h2>
          <ul>
            <li><b>Flakiness tracking</b>: persist a small JSON with pass/fail history per test to flag flaky tests.</li>
            <li><b>Top failing locators</b>: parse stack traces for By locators and rank the most failure-prone ones.</li>
            <li><b>Timing insights</b>: capture time to first meaningful element using timestamps around waits.</li>
            <li><b>Environment fingerprint</b>: OS, browser version, base URL, build number at the top.</li>
            <li><b>Auto-fix snippets</b>: embed ready-to-copy code based on the suggestion block.</li>
          </ul>
        </div>
        """);

        sb.append("</body></html>");
        return sb.toString();
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }

    private String relPath(String abs) {
        try {
            Path base = Path.of(System.getProperty("user.dir"), "AIReports");
            return base.toUri().relativize(Path.of(abs).toUri()).getPath();
        } catch (Exception e) {
            return abs;
        }
    }

    // --- Heuristic Engine (no network) ---

    static class HeuristicOutput {
        String diagnosis;
        String howToFix;
        String suggestion;
        String sanity;
    }

    static class HeuristicEngine {

        static HeuristicOutput analyze(String error, String logs) {
            String e = (error == null ? "" : error);
            HeuristicOutput out = new HeuristicOutput();

            if (e.contains("NoSuchElementException")) {
                out.diagnosis = "Element not found. Locator may be brittle or the element hasn't appeared yet.";
                out.howToFix = """
                • Prefer stable locators (id, name, data-testid) over dynamic class combos.
                • Add an explicit wait for visibility or presence before interacting.
                • Re-check the page flow; ensure you navigated to the correct state.
                """;
                out.suggestion = codeWaitSnippet("By.id(\"username\")");
                out.sanity = "After clicking the action, assert that the expected container/header becomes visible.";
                return out;
            }

            if (e.contains("TimeoutException")) {
                out.diagnosis = "Wait condition timed out. The element or state didn't become ready in time.";
                out.howToFix = """
                • Increase explicit wait or use a more appropriate ExpectedCondition (visibility/clickable/urlContains).
                • Ensure network or animations complete; add wait for document.readyState or specific container.
                """;
                out.suggestion = codeWaitSnippet("By.cssSelector(\"button[type='submit']\")");
                out.sanity = "Assert the URL or key header text to confirm page readiness.";
                return out;
            }

            if (e.contains("StaleElementReferenceException")) {
                out.diagnosis = "Element went stale after a DOM refresh (navigation/AJAX).";
                out.howToFix = """
                • Re-find the element just before use.
                • Wrap interaction in a retry with wait for presence/visibility.
                """;
                out.suggestion = """
                WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(ExpectedConditions.elementToBeClickable(By.id("login")));
                btn.click();""";
                out.sanity = "After click, verify the next page's unique element is visible.";
                return out;
            }

            if (e.contains("ElementClickInterceptedException")) {
                out.diagnosis = "Click blocked by overlay or element not in viewport.";
                out.howToFix = """
                • Scroll element into view and wait for overlay to disappear.
                • Use ExpectedConditions.elementToBeClickable on the target.
                """;
                out.suggestion = """
                WebElement el = driver.findElement(By.xpath("//button[normalize-space()='Login']"));
                ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
                new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(ExpectedConditions.elementToBeClickable(el)).click();""";
                out.sanity = "Assert that the overlay or spinner is gone before clicking.";
                return out;
            }

            if (e.contains("AssertionError")) {
                out.diagnosis = "Assertion failed. The expected state wasn't met (data, visibility or URL).";
                out.howToFix = """
                • Print actual value in logs to compare with expected.
                • Add prerequisite waits to ensure the state is ready before asserting.
                • Re-check the test data or environment config (base.url, credentials).
                """;
                out.suggestion = """
                boolean visible = new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("img.img-responsive"))).isDisplayed();
                Assert.assertTrue(visible, "Login image should be visible after clicking Login.");""";
                out.sanity = "Add an assertion for URL contains '/login' or specific heading text.";
                return out;
            }

            // Default fallback
            out.diagnosis = "Generic failure. Review stack trace and logs.";
            out.howToFix = """
            • Add targeted waits around the failing step.
            • Inspect locator stability; replace brittle class-based selectors.
            • Capture and review a screenshot and the last 300 log lines (attached).""";
            out.suggestion = codeWaitSnippet("By.xpath(\"//input[@id='username']\")");
            out.sanity = "Add a post-action check (URL/title/heading) to confirm correct page state.";
            return out;
        }

        private static String codeWaitSnippet(String byExpr) {
            return """
            WebElement el = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(%s));
            el.click();""".formatted(byExpr);
        }
    }
}
