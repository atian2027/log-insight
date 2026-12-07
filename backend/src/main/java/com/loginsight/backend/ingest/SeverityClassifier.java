package com.loginsight.backend.ingest;

import java.util.List;
import java.util.Locale;

public final class SeverityClassifier {

    private static final List<String> CRITICAL =
            List.of("panic", "fatal", "emergency", "out of memory");
    private static final List<String> ERROR =
            List.of("error", "failed", "failure", "denied", "refused", "exited abnormally", "segfault");
    private static final List<String> WARN =
            List.of("warn", "timeout", "timed out", "invalid", "illegal", "unable", "retry");
    private static final List<String> DEBUG = List.of("debug");

    private SeverityClassifier() {
    }

    public static Severity classify(String message) {
        String m = message.toLowerCase(Locale.ROOT);
        if (containsAny(m, CRITICAL)) return Severity.CRITICAL;
        if (containsAny(m, ERROR)) return Severity.ERROR;
        if (containsAny(m, WARN)) return Severity.WARN;
        if (containsAny(m, DEBUG)) return Severity.DEBUG;
        return Severity.INFO;
    }

    private static boolean containsAny(String text, List<String> keywords) {
        return keywords.stream().anyMatch(text::contains);
    }
}
