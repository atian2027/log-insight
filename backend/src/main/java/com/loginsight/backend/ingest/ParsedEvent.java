package com.loginsight.backend.ingest;

import java.time.Instant;

/** One log line after parsing. rawLine keeps the original text for traceability. */
public record ParsedEvent(
        Instant occurredAt,
        String source,
        Severity severity,
        String message,
        String rawLine) {
}
