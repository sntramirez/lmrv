package com.empresa.monitoring.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "execution_log")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecutionLog {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID id;

    @Column(name = "run_id", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID runId;

    @Column(name = "query_id", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID queryId;

    @Column(name = "server_id", nullable = false, columnDefinition = "UNIQUEIDENTIFIER")
    private UUID serverId;

    @Column(name = "attempt", nullable = false)
    @Builder.Default
    private Integer attempt = 1;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "error_detail", columnDefinition = "NVARCHAR(MAX)")
    private String errorDetail;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(name = "executed_at", nullable = false, updatable = false)
    private LocalDateTime executedAt;

    @PrePersist
    void prePersist() {
        executedAt = LocalDateTime.now();
    }
}
