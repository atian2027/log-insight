package com.loginsight.backend.persistence;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<EventEntity, Long> {

    /** Events the grouping step has not assigned to an incident yet. */
    List<EventEntity> findByIncidentIsNullOrderByOccurredAt();

    List<EventEntity> findByOccurredAtBetweenOrderByOccurredAt(Instant from, Instant to);
}
