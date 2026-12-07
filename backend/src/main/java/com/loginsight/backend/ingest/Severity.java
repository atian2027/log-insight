package com.loginsight.backend.ingest;

/** Ordered lowest to highest, so compareTo can be used to find the worst severity. */
public enum Severity {
    UNKNOWN, DEBUG, INFO, WARN, ERROR, CRITICAL
}
