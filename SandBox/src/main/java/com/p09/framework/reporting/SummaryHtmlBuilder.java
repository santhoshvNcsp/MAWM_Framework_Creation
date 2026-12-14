package com.p09.framework.reporting;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

/**
 * Builds the print-friendly "Results Overview" page (overview table, horizontal
 * stacked bar chart, execution time, error summary) as a single self-contained
 * HTML string. No external CSS/JS/fonts, so it renders identically in any browser
 * and converts cleanly to PDF.
 */
public final class SummaryHtmlBuilder {

    // ── theme (same tokens as nutanTheme.js) ─────────────────────────────
    private static final String PRIMARY = "#0b3d3d";
    private static final String PRIMARY_DARK = "#072c2c";
    private static final String ACCENT = "#2fb344";
    private static final String MINT = "#b9fbe8";
    private static final String ROW_ALT = "#e9f5f5";
    private static final String BORDER = "#c7d8d8";
    private static final String TEXT = "#1b2b2b";
    private static final String MUTED = "#5b6b6b";
    private static final String PASS = "#6df04a";
    private static final String FAIL = "#c8102e";
    private static final String SKIP = "#dde5e7";

    public record Category(String label, int passed, int failed, int skipped) {
        public int total() { return passed + failed + skipped; }
    }

    public record ErrorRow(String category, String subCategory, int count) { }

    public record Summary(String title,
                          String line1,          // e.g. customer / project
                          String line2,          // e.g. environment | browser
                          String dateText,
                          String logoDataUri,    // "" if none (see toDataUri)
                          List<Category> categories,
                          List<ErrorRow> errors,
                          long durationMillis) { }

    private SummaryHtmlBuilder() { }

    // ── public API ───────────────────────────────────────────────────────
    public static String build(Summary s) {
        return build(s, List.of());
    }

    /** Summary page followed by one detail section per scenario (steps + screenshots). */
    public static String build(Summary s, List<ReportData.ScenarioRecord> scenarios) {
        StringBuilder rows = new StringBuilder();
        for (Category c : s.categories()) {
            rows.append("<tr><td>").append(esc(c.label())).append("</td>")
                    .append(num(c.passed())).append(num(c.failed())).append(num(c.skipped()))
                    .append(num(c.total())).append(num(pct(c.passed(), c.total()) + "%")).append("</tr>");
        }

        StringBuilder errs = new StringBuilder();
        if (s.errors().isEmpty()) {
            errs.append("<tr><td colspan=\"3\" style=\"text-align:center;color:").append(MUTED)
                    .append("\">No errors</td></tr>");
        } else {
            for (ErrorRow e : s.errors()) {
                errs.append("<tr><td>").append(esc(e.category())).append("</td><td>")
                        .append(esc(e.subCategory())).append("</td>").append(num(e.count())).append("</tr>");
            }
        }

        String logo = s.logoDataUri() == null || s.logoDataUri().isEmpty()
                ? "<b style=\"color:" + ACCENT + ";font-size:22px\">Automation</b>"
                : "<img src=\"" + s.logoDataUri() + "\">";

        return "<!DOCTYPE html><html><head><meta charset=\"utf-8\"><title>" + esc(s.title()) + "</title><style>"
                + CSS + "</style></head><body><div class=\"page\">"
                + "<div class=\"brand\">" + logo + "</div>"
                + "<h1>" + esc(s.title()) + "</h1>"
                + "<div class=\"meta\">" + esc(s.line1()) + "<br>" + esc(s.line2()) + "<br>" + esc(s.dateText()) + "</div>"
                + "<h2>Results Overview</h2>"
                + "<table class=\"overview\"><thead><tr><th>Category</th><th>Passed</th><th>Failed</th>"
                + "<th>Skipped</th><th>Total</th><th>Pass Percentage</th></tr></thead><tbody>" + rows + "</tbody></table>"
                + "<h2>Results by Category</h2><div class=\"bars\">" + barChartSvg(s.categories()) + "</div>"
                + "<div class=\"bottom\">"
                + "<div class=\"exec\">" + STOPWATCH + "<h3>Execution Time:</h3><div class=\"time\">"
                + formatDuration(s.durationMillis()) + "</div></div>"
                + "<div class=\"errors\"><h2>Error Summary</h2><table><thead><tr><th>Category</th>"
                + "<th>Sub-Category</th><th>Count</th></tr></thead><tbody>" + errs + "</tbody></table></div>"
                + "</div>" + CORNER + "</div>" + detailPages(scenarios) + "</body></html>";
    }

    /** Reads an image file and returns a data: URI (empty string if it can't be read). */
    public static String toDataUri(Path image) {
        try {
            String name = image.getFileName().toString().toLowerCase(Locale.ROOT);
            String mime = name.endsWith(".png") ? "image/png" : name.endsWith(".svg") ? "image/svg+xml" : "image/jpeg";
            return "data:" + mime + ";base64," + Base64.getEncoder().encodeToString(Files.readAllBytes(image));
        } catch (IOException | RuntimeException e) {
            return "";
        }
    }

    // ── horizontal 100 % stacked bar chart (inline SVG) ──────────────────
    static String barChartSvg(List<Category> cats) {
        final int w = 760, x0 = 96, barW = 450, rowH = 38, barH = 22, top = 24;
        final int h = top + cats.size() * rowH + 36;
        StringBuilder s = new StringBuilder();

        for (int t = 0; t <= 100; t += 25) {
            double x = x0 + barW * t / 100.0;
            s.append(String.format(Locale.ROOT,
                    "<line x1=\"%.1f\" y1=\"%d\" x2=\"%.1f\" y2=\"%d\" stroke=\"#d9e3e3\" stroke-width=\".8\"/>"
                            + "<text x=\"%.1f\" y=\"%d\" font-size=\"9\" text-anchor=\"middle\" fill=\"%s\">%d%%</text>",
                    x, top - 6, x, top + cats.size() * rowH - 8, x, top - 11, MUTED, t));
        }

        String[] colors = {PASS, FAIL, SKIP};
        String[] textColors = {PRIMARY, "#ffffff", PRIMARY};

        for (int i = 0; i < cats.size(); i++) {
            Category c = cats.get(i);
            int y = top + i * rowH;
            int total = c.total();
            s.append(String.format(Locale.ROOT,
                    "<text x=\"0\" y=\"%.1f\" font-size=\"12\" font-weight=\"700\" fill=\"%s\">%s</text>",
                    y + barH / 2.0 + 4, PRIMARY, esc(c.label())));

            if (total == 0) {
                s.append(String.format(Locale.ROOT,
                        "<rect x=\"%d\" y=\"%d\" width=\"%d\" height=\"%d\" fill=\"none\" stroke=\"%s\"/>",
                        x0, y, barW, barH, BORDER));
            } else {
                int[] values = {c.passed(), c.failed(), c.skipped()};
                double x = x0;
                for (int k = 0; k < 3; k++) {
                    if (values[k] == 0) continue;
                    double segW = barW * values[k] / (double) total;
                    s.append(String.format(Locale.ROOT,
                            "<rect x=\"%.1f\" y=\"%d\" width=\"%.1f\" height=\"%d\" fill=\"%s\" stroke=\"#fff\" stroke-width=\".8\"/>",
                            x, y, segW, barH, colors[k]));
                    if (segW >= 34) {
                        s.append(String.format(Locale.ROOT,
                                "<text x=\"%.1f\" y=\"%.1f\" font-size=\"10\" font-weight=\"700\" text-anchor=\"middle\" fill=\"%s\">%d%%</text>",
                                x + segW / 2, y + barH / 2.0 + 3.5, textColors[k], pct(values[k], total)));
                    }
                    x += segW;
                }
            }
            s.append(String.format(Locale.ROOT,
                    "<text x=\"%d\" y=\"%.1f\" font-size=\"10\" fill=\"%s\">%d pass · %d fail · %d skip</text>",
                    x0 + barW + 12, y + barH / 2.0 + 3.5, TEXT, c.passed(), c.failed(), c.skipped()));
        }

        String[] names = {"Pass", "Fail", "Skip"};
        for (int i = 0; i < 3; i++) {
            int lx = x0 + i * 70, ly = h - 12;
            s.append(String.format(Locale.ROOT,
                    "<rect x=\"%d\" y=\"%d\" width=\"10\" height=\"10\" fill=\"%s\" stroke=\"#888\" stroke-width=\".4\"/>"
                            + "<text x=\"%d\" y=\"%d\" font-size=\"10\" fill=\"%s\">%s</text>",
                    lx, ly - 9, colors[i], lx + 15, ly, TEXT, names[i]));
        }

        return "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 " + w + " " + h
                + "\" width=\"100%\" style=\"font-family:'Segoe UI',Helvetica,Arial,sans-serif\">" + s + "</svg>";
    }

    // ── detail pages: one section per scenario, one card per step ────────
    private static String detailPages(List<ReportData.ScenarioRecord> scenarios) {
        StringBuilder out = new StringBuilder();
        int n = 0;
        for (ReportData.ScenarioRecord sc : scenarios) {
            out.append(scenarioSection(++n, sc));
        }
        return out.toString();
    }

    private static String scenarioSection(int n, ReportData.ScenarioRecord sc) {
        List<ReportData.StepRecord> steps = sc.steps();
        int passed = 0, failed = 0, skipped = 0;
        for (ReportData.StepRecord st : steps) {
            switch (st.effectiveState()) {
                case PASSED -> passed++;
                case FAILED -> failed++;
                case SKIPPED -> skipped++;
            }
        }
        boolean scenarioFailed = sc.failed() != null ? sc.failed() : failed > 0;
        String cls = scenarioFailed ? "fail" : "pass";

        StringBuilder cards = new StringBuilder();
        int i = 0;
        for (ReportData.StepRecord st : steps) {
            cards.append(stepCard(++i, st));
        }
        if (steps.isEmpty()) {
            cards.append("<p class=\"nos\">No steps were recorded for this scenario.</p>");
        }

        return "<section class=\"detail\">"
                + "<table class=\"desc\"><tbody><tr><td>Scenario " + n + ":&nbsp;&nbsp;" + esc(sc.name) + "</td></tr></tbody></table>"
                + "<table class=\"scn\"><thead><tr><th>Status</th><th>Total Steps</th><th>Passed</th><th>Failed</th>"
                + "<th>Skipped</th><th>Duration</th></tr></thead><tbody><tr>"
                + "<td><span class=\"st-" + cls + "\">" + (scenarioFailed ? "Failed" : "Passed") + "</span></td>"
                + num(steps.size()) + num(passed) + num(failed) + num(skipped) + num(shortDuration(sc.durationMs()))
                + "</tr></tbody></table>"
                + "<div class=\"steps\">" + cards + "</div></section>";
    }

    private static String stepCard(int idx, ReportData.StepRecord st) {
        ReportData.State state = st.effectiveState();
        String cls = state == ReportData.State.PASSED ? "pass" : state == ReportData.State.FAILED ? "fail" : "skip";
        String icon = state == ReportData.State.PASSED ? "&#10003;" : state == ReportData.State.FAILED ? "&#10007;" : "!";
        String label = state == ReportData.State.PASSED ? "Passed" : state == ReportData.State.FAILED ? "Failed" : "Skipped";

        StringBuilder logs = new StringBuilder();
        List<ReportData.LogEntry> entries = st.logs();
        for (int k = 0; k < Math.min(8, entries.size()); k++) {
            ReportData.LogEntry le = entries.get(k);
            logs.append("<p><b>").append(esc(le.level())).append(":</b> ")
                    .append(esc(trunc(le.message(), 300))).append("</p>");
        }
        if (entries.size() > 8) {
            logs.append("<p class=\"more\">+ ").append(entries.size() - 8).append(" more log entries</p>");
        }

        // Screenshots go in a row UNDER the details (2 per row), so the card stays compact
        // and the images sit next to each other instead of far apart.
        StringBuilder imgs = new StringBuilder();
        for (String shot : st.screenshots()) {
            String uri = toDataUri(Path.of(shot));
            if (!uri.isEmpty()) imgs.append("<div class=\"shot\"><img src=\"").append(uri).append("\"></div>");
        }
        String shots = imgs.length() == 0 ? "" : "<div class=\"shots\">" + imgs + "</div>";

        return "<div class=\"step\">"
                + "<div class=\"sh\"><span class=\"badge b-" + cls + "\">" + icon + "</span><b>" + idx + ".</b> <b>"
                + esc(trunc(st.name, 110)) + "</b></div>"
                + "<p><b>Status:</b> <span class=\"st-" + cls + "\">" + label + "</span> &nbsp;·&nbsp; <b>Duration:</b> "
                + shortDuration(st.durationMs()) + "</p>" + logs + shots + "</div>";
    }

    static String shortDuration(long ms) {
        if (ms < 1000) return ms + " ms";
        double sec = ms / 1000.0;
        if (sec < 60) return String.format(Locale.ROOT, "%.1f s", sec);
        long s = Math.round(sec);
        return String.format(Locale.ROOT, "%dm %02ds", s / 60, s % 60);
    }

    private static String trunc(String v, int max) {
        if (v == null) return "";
        return v.length() > max ? v.substring(0, max) + "…" : v;
    }

    // ── helpers ──────────────────────────────────────────────────────────
    static int pct(int part, int total) { return total == 0 ? 0 : (int) Math.round(part * 100.0 / total); }

    static String formatDuration(long ms) {
        long sec = Math.max(0, ms) / 1000;
        return String.format(Locale.ROOT, "%02dh : %02dm : %02ds", sec / 3600, (sec % 3600) / 60, sec % 60);
    }

    private static String num(Object v) { return "<td class=\"num\">" + esc(String.valueOf(v)) + "</td>"; }

    private static String esc(String v) {
        if (v == null) return "";
        return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    // ── static assets ────────────────────────────────────────────────────
    private static final String STOPWATCH =
            "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 100 110\" width=\"86\" height=\"94\">"
                    + "<rect x=\"38\" y=\"2\" width=\"24\" height=\"9\" rx=\"2\" fill=\"" + PRIMARY + "\"/>"
                    + "<rect x=\"46\" y=\"11\" width=\"8\" height=\"10\" fill=\"" + PRIMARY + "\"/>"
                    + "<circle cx=\"50\" cy=\"63\" r=\"38\" fill=\"none\" stroke=\"" + PRIMARY + "\" stroke-width=\"9\"/>"
                    + "<line x1=\"50\" y1=\"63\" x2=\"50\" y2=\"38\" stroke=\"" + PRIMARY + "\" stroke-width=\"9\"/>"
                    + "<line x1=\"78\" y1=\"30\" x2=\"88\" y2=\"20\" stroke=\"" + PRIMARY + "\" stroke-width=\"9\" stroke-linecap=\"round\"/></svg>";

    private static final String CORNER =
            "<svg class=\"corner\" xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 120 120\" width=\"150\" height=\"150\">"
                    + "<polygon points=\"120,0 120,120 0,120\" fill=\"" + MINT + "\"/>"
                    + "<polygon points=\"40,120 120,120 120,114 46,114\" fill=\"" + ACCENT + "\"/></svg>";

    private static final String CSS = """
            @page { size:A4; margin:0; }
            @page summary { size:A4; margin:0; }
            @page detail { size:A4; margin:14mm 14mm 18mm;
                @bottom-center { content:"Page " counter(page); font-size:9px; color:#5b6b6b; } }
            * { box-sizing:border-box; }
            html,body { margin:0; padding:0; -webkit-print-color-adjust:exact; print-color-adjust:exact; }
            body { font-family:'Segoe UI',Helvetica,Arial,sans-serif; color:#1b2b2b; }
            .page { page:summary; position:relative; width:210mm; height:296mm; padding:16mm 14mm; overflow:hidden; }
            .corner { position:absolute; right:0; bottom:0; }
            .brand { height:34px; display:flex; align-items:center; }
            .brand img { height:34px; object-fit:contain; }
            h1 { margin:6px 0 10px; font-size:26px; line-height:1.1; color:#0b3d3d; font-weight:700; }
            .meta { font-size:11px; line-height:1.55; }
            h2 { margin:26px 0 8px; font-size:17px; color:#0b3d3d; font-weight:700; }
            table { border-collapse:collapse; width:100%; }
            th { background:#0b3d3d; color:#fff; font-size:10.5px; font-weight:700; text-align:left; padding:8px; border:1px solid #072c2c; }
            td { font-size:10px; padding:8px; border:1px solid #c7d8d8; background:#fff; }
            td.num { text-align:right; }
            tbody tr:nth-child(even) td { background:#e9f5f5; }
            .overview { width:92%; }
            .bars { width:100%; margin-top:6px; }
            .bottom { display:flex; gap:34px; margin-top:30px; align-items:flex-start; }
            .exec { width:34%; text-align:center; padding-top:20px; }
            .exec h3 { font-size:16px; margin:18px 0 8px; color:#0b3d3d; }
            .exec .time { font-size:14px; letter-spacing:.5px; }
            .errors { width:58%; padding-top:6px; }
            .errors h2 { margin-top:0; }
            .detail { page:detail; break-before:page; }
            .desc { border:1px solid #c7d8d8; margin-bottom:10px; }
            .desc td { font-size:12px; font-weight:600; color:#0b3d3d; background:#e9f5f5 !important; padding:9px; }
            .scn { margin-bottom:14px; }
            .steps { margin-top:6px; }
            .step { margin:0 0 10px; padding:9px 10px; border:1px solid #c7d8d8; background:#fff;
                    font-size:10px; overflow-wrap:anywhere; break-inside:avoid; page-break-inside:avoid; }
            .step p { margin:3px 0; line-height:1.5; }
            .step .more { color:#5b6b6b; font-style:italic; }
            .shots { display:grid; grid-template-columns:repeat(2, minmax(0, 1fr)); gap:8px; margin-top:8px; }
            .shot { background:#f4fafa; border:1px solid #e3ecec; break-inside:avoid; page-break-inside:avoid; }
            .shot img { display:block; width:100%; max-height:180px; object-fit:contain; }
            .sh { display:flex; align-items:center; gap:6px; margin-bottom:6px; padding-bottom:5px; border-bottom:1px solid #e3ecec; font-size:10.5px; }
            .badge { display:inline-block; width:14px; height:14px; border-radius:50%; text-align:center; line-height:14px; color:#fff; font-size:9px; font-weight:700; flex-shrink:0; }
            .b-pass { background:#2fb344; } .b-fail { background:#c8102e; } .b-skip { background:#FFC300; }
            .st-pass { color:#2fb344; font-weight:700; } .st-fail { color:#c8102e; font-weight:700; } .st-skip { color:#b38600; font-weight:700; }
            .nos { color:#9aa8a8; font-size:10px; }
            """;
}
