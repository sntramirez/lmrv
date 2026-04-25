package com.empresa.monitoring.domain.repository;

import com.empresa.monitoring.domain.entity.ExecutionLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ExecutionLogRepository extends JpaRepository<ExecutionLog, UUID> {

    List<ExecutionLog> findByRunIdAndStatus(UUID runId, String status);

    Page<ExecutionLog> findByRunId(UUID runId, Pageable pageable);

    Page<ExecutionLog> findByRunIdAndStatus(UUID runId, String status, Pageable pageable);
}
