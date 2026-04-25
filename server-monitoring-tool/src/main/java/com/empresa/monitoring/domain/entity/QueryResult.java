package com.empresa.monitoring.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "query_result")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryResult {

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

    @Column(name = "result_json", columnDefinition = "NVARCHAR(MAX)")
    private String resultJson;

    @Column(name = "row_count")
    @Builder.Default
    private Integer rowCount = 0;

    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "SUCCESS";

    @Column(name = "error_message", columnDefinition = "NVARCHAR(MAX)")
    private String errorMessage;

    @Column(name = "duration_ms")
    private Long durationMs;

    @Column(name = "collected_at", nullable = false, updatable = false)
    private LocalDateTime collectedAt;

    @PrePersist
    void prePersist() {
        collectedAt = LocalDateTime.now();
    }
}
