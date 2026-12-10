package com.loginsight.backend.persistence;

import static org.junit.jupiter.api.Assertions.*;

import com.loginsight.backend.ingest.Severity;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional // each test runs in a transaction that is rolled back afterwards
class EventRepositoryTest {

    @Autowired
    private EventRepository events;

    @Autowired
    private IncidentRepository incidents;

    private EventEntity sampleEvent(String when) {
        return new EventEntity(Instant.parse(when), "combo/sshd", Severity.ERROR,
                "authentication failure", "raw line text");
    }

    @Test
    void savesAndReloadsAnEvent() {
        EventEntity saved = events.saveAndFlush(sampleEvent("2005-06-14T15:16:01Z"));

        assertNotNull(saved.getId());
        EventEntity loaded = events.findById(saved.getId()).orElseThrow();
        assertEquals("combo/sshd", loaded.getSource());
        assertEquals(Severity.ERROR, loaded.getSeverity());
        assertEquals(Instant.parse("2005-06-14T15:16:01Z"), loaded.getOccurredAt());
        assertNull(loaded.getIncident());
    }

    @Test
    void findsOnlyEventsWithoutAnIncident() {
        IncidentEntity incident = incidents.save(new IncidentEntity("combo/sshd",
                Instant.parse("2005-06-14T15:00:00Z"), Instant.parse("2005-06-14T15:30:00Z"),
                1, Severity.ERROR));

        EventEntity grouped = sampleEvent("2005-06-14T15:16:01Z");
        grouped.setIncident(incident);
        events.save(grouped);
        EventEntity loose = events.save(sampleEvent("2005-06-14T16:00:00Z"));
        events.flush();

        List<EventEntity> unassigned = events.findByIncidentIsNullOrderByOccurredAt();

        assertTrue(unassigned.stream().anyMatch(e -> e.getId().equals(loose.getId())));
        assertTrue(unassigned.stream().noneMatch(e -> e.getId().equals(grouped.getId())));
    }

    @Test
    void newIncidentsDefaultToOpen() {
        IncidentEntity saved = incidents.saveAndFlush(new IncidentEntity("combo/cron",
                Instant.parse("2005-06-15T01:00:00Z"), Instant.parse("2005-06-15T01:05:00Z"),
                3, Severity.WARN));

        assertEquals(IncidentStatus.OPEN, saved.getStatus());
        assertTrue(incidents.findByStatusOrderByStartedAtDesc(IncidentStatus.OPEN)
                .stream().anyMatch(i -> i.getId().equals(saved.getId())));
    }
}
