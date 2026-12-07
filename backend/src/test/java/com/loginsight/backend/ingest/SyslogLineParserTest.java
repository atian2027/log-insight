package com.loginsight.backend.ingest;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

class SyslogLineParserTest {

    private final SyslogLineParser parser = new SyslogLineParser(2005, ZoneOffset.UTC);

    @Test
    void parsesStandardLineWithPidAndModule() {
        String line = "Jun 14 15:16:01 combo sshd(pam_unix)[19939]: authentication failure; "
                + "logname= uid=0 euid=0 tty=NODEVssh ruser= rhost=203.0.113.5";
        ParsedEvent e = parser.parse(line).orElseThrow();

        assertEquals(Instant.parse("2005-06-14T15:16:01Z"), e.occurredAt());
        assertEquals("combo/sshd", e.source());
        assertEquals(Severity.ERROR, e.severity());
        assertTrue(e.message().startsWith("authentication failure"));
        assertEquals(line, e.rawLine());
    }

    @Test
    void parsesProcessNameWithVersion() {
        ParsedEvent e = parser.parse("Jun 15 02:04:59 combo syslogd 1.4.1: restart.").orElseThrow();

        assertEquals("combo/syslogd", e.source());
        assertEquals("restart.", e.message());
        assertEquals(Severity.INFO, e.severity());
    }

    @Test
    void parsesPaddedSingleDigitDay() {
        ParsedEvent e = parser.parse("Jul  1 09:00:55 combo kernel: Linux version 2.6.5").orElseThrow();

        assertEquals(Instant.parse("2005-07-01T09:00:55Z"), e.occurredAt());
        assertEquals("combo/kernel", e.source());
    }

    @Test
    void classifiesPanicAsCritical() {
        ParsedEvent e = parser.parse("Jun 16 03:00:00 combo kernel: Kernel panic - not syncing").orElseThrow();

        assertEquals(Severity.CRITICAL, e.severity());
    }

    @Test
    void rejectsMalformedInputWithoutThrowing() {
        assertEquals(Optional.empty(), parser.parse("this is not a log line"));
        assertEquals(Optional.empty(), parser.parse(""));
        assertEquals(Optional.empty(), parser.parse("   "));
        assertEquals(Optional.empty(), parser.parse(null));
        assertEquals(Optional.empty(), parser.parse("Feb 30 10:00:00 combo cron: impossible date"));
    }

    @Test
    void parsesMostOfTheSampleFile() throws IOException {
        Path file = Path.of("..", "data", "Linux_2k.log");
        Assumptions.assumeTrue(Files.exists(file), "sample log not found, skipping");

        List<String> lines = Files.readAllLines(file, StandardCharsets.ISO_8859_1);
        List<String> unparsed = lines.stream().filter(l -> parser.parse(l).isEmpty()).toList();

        System.out.printf("Parsed %d of %d lines%n", lines.size() - unparsed.size(), lines.size());
        unparsed.stream().limit(10).forEach(l -> System.out.println("UNPARSED: " + l));

        assertTrue(unparsed.size() <= lines.size() * 0.05,
                "More than 5% of lines could not be parsed");
    }
}
