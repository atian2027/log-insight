package com.loginsight.backend.persistence;

import com.loginsight.backend.ingest.ParsedEvent;
import com.loginsight.backend.ingest.Severity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "events")
public class EventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many events belong to one incident. Null until the grouping step assigns one.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id")
    private IncidentEntity incident;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(nullable = false)
    private String source;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity;

    @Column(nullable = false)
    private String message;

    @Column(name = "raw_line", nullable = false)
    private String rawLine;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    /** Required by JPA. Not for application code. */
    protected EventEntity() {
    }

    public EventEntity(Instant occurredAt, String source, Severity severity,
                       String message, String rawLine) {
        this.occurredAt = occurredAt;
        this.source = source;
        this.severity = severity;
        this.message = message;
        this.rawLine = rawLine;
    }

    /** Converts the parser's plain record into something we can save. */
    public static EventEntity from(ParsedEvent e) {
        return new EventEntity(e.occurredAt(), e.source(), e.severity(), e.message(), e.rawLine());
    }

    public Long getId() { return id; }
    public IncidentEntity getIncident() { return incident; }
    public Instant getOccurredAt() { return occurredAt; }
    public String getSource() { return source; }
    public Severity getSeverity() { return severity; }
    public String getMessage() { return message; }
    public String getRawLine() { return rawLine; }
    public Instant getCreatedAt() { return createdAt; }

    public void setIncident(IncidentEntity incident) { this.incident = incident; }
}
