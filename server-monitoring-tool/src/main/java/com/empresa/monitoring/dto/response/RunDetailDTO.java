package com.empresa.monitoring.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class RunDetailDTO {

    private UUID runId;
    private String triggeredBy;
    private String status;
    private Integer totalServers;
    private Integer totalQueries;
    private Integer successCount;
    private Integer failedCount;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private List<QuerySummary> querySummaries;
    private List<ServerSummary> serverSummaries;

    @Data
    @Builder
    public static class QuerySummary {
        private UUID queryId;
        private String queryName;
        private long successCount;
        private long failedCount;
    }

    @Data
    @Builder
    public static class ServerSummary {
        private UUID serverId;
        private String serverName;
        private long successCount;
        private long failedCount;
    }
}
