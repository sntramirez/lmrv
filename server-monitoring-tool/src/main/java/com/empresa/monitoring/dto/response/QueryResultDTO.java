package com.empresa.monitoring.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QueryResultDTO {

    private UUID id;
    private UUID runId;
    private UUID queryId;
    private String queryName;
    private UUID serverId;
    private String serverName;
    private List<Map<String, Object>> resultData;
    private Integer rowCount;
    private String status;
    private String errorMessage;
    private Long durationMs;
    private LocalDateTime collectedAt;
}
