package com.empresa.monitoring.domain.repository;

import com.empresa.monitoring.domain.entity.MonitoringRun;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MonitoringRunRepository extends JpaRepository<MonitoringRun, UUID> {

    List<MonitoringRun> findTop10ByOrderByStartedAtDesc();

    List<MonitoringRun> findAllByOrderByStartedAtDesc(Pageable pageable);
}
