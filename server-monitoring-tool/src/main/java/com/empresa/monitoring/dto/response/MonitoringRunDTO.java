package com.empresa.monitoring.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class MonitoringRunDTO {

    private UUID runId;
    private String triggeredBy;
    private String status;
    private Integer totalServers;
    private Integer totalQueries;
    private Integer successCount;
    private Integer failedCount;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private Long durationMs;
}
