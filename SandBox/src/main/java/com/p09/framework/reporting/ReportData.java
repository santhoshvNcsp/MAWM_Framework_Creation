package com.p09.framework.reporting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Thread-safe in-memory record of every scenario and step (status, duration, log
 * messages, screenshots). Feeds the detail pages of the PDF. ReportEngine /
 * ReportManager fill it as the run progresses.
 */
public final class ReportData {

    public enum State { PASSED, FAILED, SKIPPED }

    public record LogEntry(String level, String message) { }

    public static final class StepRecord {
        public final String name;
        final long startMs = System.currentTimeMillis();
        volatile long durationMs = -1;
        volatile State state;                       // result reported by Cucumber (may be null)
        final List<LogEntry> logs = Collections.synchronizedList(new ArrayList<>());
        final List<String> screenshots = Collections.synchronizedList(new ArrayList<>());

        StepRecord(String name) { this.name = name; }

        public State effectiveState() {
            synchronized (logs) {
                for (LogEntry l : logs) if ("FAIL".equals(l.level())) return State.FAILED;
            }
            if (state != null) return state;
            synchronized (logs) {
                for (LogEntry l : logs) if ("SKIP".equals(l.level())) return State.SKIPPED;
            }
            return State.PASSED;
        }

        public long durationMs() {
            return durationMs >= 0 ? durationMs : Math.max(0, System.currentTimeMillis() - startMs);
        }

        public List<LogEntry> logs() { synchronized (logs) { return new ArrayList<>(logs); } }
        public List<String> screenshots() { synchronized (screenshots) { return new ArrayList<>(screenshots); } }
    }

    public static final class ScenarioRecord {
        public final String name;
        final long startMs = System.currentTimeMillis();
        volatile long durationMs = -1;
        volatile Boolean failed;                    // null until the scenario ends
        final List<StepRecord> steps = Collections.synchronizedList(new ArrayList<>());

        ScenarioRecord(String name) { this.name = name; }

        public Boolean failed() { return failed; }
        public long durationMs() {
            return durationMs >= 0 ? durationMs : Math.max(0, System.currentTimeMillis() - startMs);
        }
        public List<StepRecord> steps() { synchronized (steps) { return new ArrayList<>(steps); } }
    }

    private static final List<ScenarioRecord> SCENARIOS = Collections.synchronizedList(new ArrayList<>());
    private static final ThreadLocal<ScenarioRecord> CURRENT_SCENARIO = new ThreadLocal<>();
    private static final ThreadLocal<StepRecord> CURRENT_STEP = new ThreadLocal<>();

    private ReportData() { }

    public static void reset() {
        SCENARIOS.clear();
    }

    public static void startScenario(String name) {
        ScenarioRecord sc = new ScenarioRecord(name);
        SCENARIOS.add(sc);
        CURRENT_SCENARIO.set(sc);
        CURRENT_STEP.remove();
    }

    public static void startStep(String name) {
        ScenarioRecord sc = CURRENT_SCENARIO.get();
        if (sc == null) return;
        StepRecord st = new StepRecord(name);
        sc.steps.add(st);
        CURRENT_STEP.set(st);
    }

    public static void log(String level, String message) {
        StepRecord st = CURRENT_STEP.get();
        if (st != null) st.logs.add(new LogEntry(level, message));
    }

    public static void screenshot(String path) {
        StepRecord st = CURRENT_STEP.get();
        if (st != null && path != null && !path.isBlank()) st.screenshots.add(path);
    }

    public static void endStep(State state) {
        StepRecord st = CURRENT_STEP.get();
        if (st == null) return;
        st.state = state;
        st.durationMs = Math.max(0, System.currentTimeMillis() - st.startMs);
    }

    public static void endScenario(boolean failed) {
        ScenarioRecord sc = CURRENT_SCENARIO.get();
        if (sc == null) return;
        sc.failed = failed;
        sc.durationMs = Math.max(0, System.currentTimeMillis() - sc.startMs);
    }

    public static void clearThread() {
        CURRENT_SCENARIO.remove();
        CURRENT_STEP.remove();
    }

    /** Snapshot of all scenarios in creation order. */
    public static List<ScenarioRecord> scenarios() {
        synchronized (SCENARIOS) { return new ArrayList<>(SCENARIOS); }
    }
}
