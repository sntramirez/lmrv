package com.empresa.monitoring.dto.mapper;

import com.empresa.monitoring.domain.entity.MonitoringRun;
import com.empresa.monitoring.dto.response.MonitoringRunDTO;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class RunMapper {

    public MonitoringRunDTO toDTO(MonitoringRun entity) {
        Long durationMs = null;
        if (entity.getStartedAt() != null && entity.getFinishedAt() != null) {
            durationMs = Duration.between(entity.getStartedAt(), entity.getFinishedAt()).toMillis();
        }
        return MonitoringRunDTO.builder()
                .runId(entity.getRunId())
                .triggeredBy(entity.getTriggeredBy())
                .status(entity.getStatus())
                .totalServers(entity.getTotalServers())
                .totalQueries(entity.getTotalQueries())
                .successCount(entity.getSuccessCount())
                .failedCount(entity.getFailedCount())
                .startedAt(entity.getStartedAt())
                .finishedAt(entity.getFinishedAt())
                .durationMs(durationMs)
                .build();
    }
}
