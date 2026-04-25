package com.empresa.monitoring.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ExecutionLogDTO {

    private UUID id;
    private UUID runId;
    private UUID queryId;
    private UUID serverId;
    private Integer attempt;
    private String status;
    private String errorDetail;
    private Long durationMs;
    private LocalDateTime executedAt;
}
