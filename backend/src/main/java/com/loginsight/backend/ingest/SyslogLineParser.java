package com.loginsight.backend.ingest;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses classic syslog lines such as:
 * Jun 14 15:16:01 host sshd(pam_unix)[1234]: message text
 */
public class SyslogLineParser {

    private static final Pattern LINE = Pattern.compile(
            "^([A-Z][a-z]{2})\\s+(\\d{1,2})\\s+(\\d{2}):(\\d{2}):(\\d{2})\\s+(\\S+)\\s+([^:]+):\\s?(.*)$");

    private static final List<String> MONTHS =
            List.of("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec");

    private final int year;
    private final ZoneId zone;

    public SyslogLineParser(int year, ZoneId zone) {
        this.year = year;
        this.zone = zone;
    }

    public Optional<ParsedEvent> parse(String line) {
        if (line == null || line.isBlank()) {
            return Optional.empty();
        }
        Matcher m = LINE.matcher(line);
        if (!m.matches()) {
            return Optional.empty();
        }
        int month = MONTHS.indexOf(m.group(1)) + 1;
        if (month == 0) {
            return Optional.empty();
        }

        Instant occurredAt;
        try {
            occurredAt = LocalDateTime.of(year, month,
                            Integer.parseInt(m.group(2)),
                            Integer.parseInt(m.group(3)),
                            Integer.parseInt(m.group(4)),
                            Integer.parseInt(m.group(5)))
                    .atZone(zone).toInstant();
        } catch (DateTimeException e) {
            return Optional.empty();
        }

        String host = m.group(6);
        String process = processName(m.group(7));
        String message = m.group(8).trim();

        return Optional.of(new ParsedEvent(
                occurredAt,
                host + "/" + process,
                SeverityClassifier.classify(message),
                message,
                line));
    }

    private static String processName(String tag) {
        String name = tag.replaceAll("\\[[^\\]]*\\]", "")
                .replaceAll("\\([^)]*\\)", "")
                .trim()
                .split("\\s+")[0];
        return name.isBlank() ? "unknown" : name;
    }
}
