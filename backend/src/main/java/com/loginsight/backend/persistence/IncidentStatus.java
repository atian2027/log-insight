package com.loginsight.backend.persistence;

/** Must match the incidents_status_chk constraint in the Flyway migration. */
public enum IncidentStatus {
    OPEN, REVIEWED, IGNORED
}
