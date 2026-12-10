CREATE TABLE incidents (
    id           BIGSERIAL PRIMARY KEY,
    source       TEXT        NOT NULL,
    started_at   TIMESTAMPTZ NOT NULL,
    ended_at     TIMESTAMPTZ NOT NULL,
    event_count  INTEGER     NOT NULL DEFAULT 0,
    max_severity TEXT        NOT NULL DEFAULT 'UNKNOWN',
    status       TEXT        NOT NULL DEFAULT 'OPEN',
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT incidents_status_chk
        CHECK (status IN ('OPEN', 'REVIEWED', 'IGNORED')),
    CONSTRAINT incidents_severity_chk
        CHECK (max_severity IN ('UNKNOWN', 'DEBUG', 'INFO', 'WARN', 'ERROR', 'CRITICAL'))
);

CREATE TABLE events (
    id          BIGSERIAL PRIMARY KEY,
    incident_id BIGINT REFERENCES incidents (id) ON DELETE SET NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    source      TEXT        NOT NULL,
    severity    TEXT        NOT NULL DEFAULT 'UNKNOWN',
    message     TEXT        NOT NULL,
    raw_line    TEXT        NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT events_severity_chk
        CHECK (severity IN ('UNKNOWN', 'DEBUG', 'INFO', 'WARN', 'ERROR', 'CRITICAL'))
);

CREATE INDEX idx_events_occurred_at    ON events (occurred_at);
CREATE INDEX idx_events_source_time    ON events (source, occurred_at);
CREATE INDEX idx_events_incident       ON events (incident_id);
CREATE INDEX idx_incidents_started_at  ON incidents (started_at);
