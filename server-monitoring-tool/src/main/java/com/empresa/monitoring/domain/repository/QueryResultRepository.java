package com.empresa.monitoring.domain.repository;

import com.empresa.monitoring.domain.entity.QueryResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QueryResultRepository extends JpaRepository<QueryResult, UUID> {

    Page<QueryResult> findByRunId(UUID runId, Pageable pageable);

    Page<QueryResult> findByRunIdAndQueryId(UUID runId, UUID queryId, Pageable pageable);

    Page<QueryResult> findByRunIdAndServerId(UUID runId, UUID serverId, Pageable pageable);

    Page<QueryResult> findByRunIdAndStatus(UUID runId, String status, Pageable pageable);

    @Query("""
           SELECT qr FROM QueryResult qr
           WHERE qr.runId = :runId
             AND (:queryId IS NULL OR qr.queryId = :queryId)
             AND (:serverId IS NULL OR qr.serverId = :serverId)
             AND (:status IS NULL OR qr.status = :status)
           """)
    Page<QueryResult> findByRunIdFiltered(
            @Param("runId") UUID runId,
            @Param("queryId") UUID queryId,
            @Param("serverId") UUID serverId,
            @Param("status") String status,
            Pageable pageable);

    List<QueryResult> findByRunId(UUID runId);

    long countByRunIdAndStatus(UUID runId, String status);
}
