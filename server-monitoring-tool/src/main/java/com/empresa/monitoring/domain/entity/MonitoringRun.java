package com.empresa.monitoring.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "monitoring_run")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitoringRun {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "run_id", updatable = false, nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID runId;

    @Column(name = "triggered_by", nullable = false, length = 50)
    @Builder.Default
    private String triggeredBy = "SCHEDULER";

    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "RUNNING";

    @Column(name = "total_servers")
    private Integer totalServers;

    @Column(name = "total_queries")
    private Integer totalQueries;

    @Column(name = "success_count")
    @Builder.Default
    private Integer successCount = 0;

    @Column(name = "failed_count")
    @Builder.Default
    private Integer failedCount = 0;

    @Column(name = "started_at", nullable = false, updatable = false)
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    @PrePersist
    void prePersist() {
        startedAt = LocalDateTime.now();
    }
}
