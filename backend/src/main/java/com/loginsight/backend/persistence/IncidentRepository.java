package com.loginsight.backend.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<IncidentEntity, Long> {

    List<IncidentEntity> findByStatusOrderByStartedAtDesc(IncidentStatus status);
}
