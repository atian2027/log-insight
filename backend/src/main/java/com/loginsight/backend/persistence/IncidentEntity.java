package com.loginsight.backend.persistence;

import com.loginsight.backend.ingest.Severity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "incidents")
public class IncidentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String source;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "ended_at", nullable = false)
    private Instant endedAt;

    @Column(name = "event_count", nullable = false)
    private int eventCount;

    @Enumerated(EnumType.STRING)
    @Column(name = "max_severity", nullable = false)
    private Severity maxSeverity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IncidentStatus status = IncidentStatus.OPEN;

    // Filled in by the database default (now()), so Hibernate never writes it.
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    /** Required by JPA. Not for application code. */
    protected IncidentEntity() {
    }

    public IncidentEntity(String source, Instant startedAt, Instant endedAt,
                          int eventCount, Severity maxSeverity) {
        this.source = source;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.eventCount = eventCount;
        this.maxSeverity = maxSeverity;
    }

    public Long getId() { return id; }
    public String getSource() { return source; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getEndedAt() { return endedAt; }
    public int getEventCount() { return eventCount; }
    public Severity getMaxSeverity() { return maxSeverity; }
    public IncidentStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }

    public void setStatus(IncidentStatus status) { this.status = status; }
}
