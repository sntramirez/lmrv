package com.empresa.monitoring.controller;

import com.empresa.monitoring.domain.entity.ExecutionLog;
import com.empresa.monitoring.domain.entity.MonitoringRun;
import com.empresa.monitoring.domain.entity.QueryResult;
import com.empresa.monitoring.domain.repository.ExecutionLogRepository;
import com.empresa.monitoring.domain.repository.MonitoringRunRepository;
import com.empresa.monitoring.domain.repository.QueryCatalogRepository;
import com.empresa.monitoring.domain.repository.QueryResultRepository;
import com.empresa.monitoring.domain.repository.ServerRegistryRepository;
import com.empresa.monitoring.dto.mapper.RunMapper;
import com.empresa.monitoring.dto.response.*;
import com.empresa.monitoring.exception.ServerNotFoundException;
import com.empresa.monitoring.service.CollectorOrchestrator;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/v1/runs")
@RequiredArgsConstructor
@Tag(name = "Monitoring Runs", description = "Ejecuciones de monitoreo")
public class MonitoringController {

    private final CollectorOrchestrator collectorOrchestrator;
    private final MonitoringRunRepository monitoringRunRepository;
    private final QueryResultRepository queryResultRepository;
    private final ExecutionLogRepository executionLogRepository;
    private final QueryCatalogRepository queryCatalogRepository;
    private final ServerRegistryRepository serverRegistryRepository;
    private final RunMapper runMapper;
    private final ObjectMapper objectMapper;

    @PostMapping
    @Operation(summary = "Dispara una nueva ejecución de monitoreo")
    public ResponseEntity<ApiResponse<MonitoringRunDTO>> triggerRun() {
        MonitoringRunDTO result = collectorOrchestrator.executeRun("API");
        return ResponseEntity.ok(ApiResponse.ok(result, "Monitoring run completed"));
    }

    @GetMapping
    @Operation(summary = "Lista las últimas 50 ejecuciones")
    public ResponseEntity<ApiResponse<List<MonitoringRunDTO>>> listRuns() {
        PageRequest pageable = PageRequest.of(0, 50, Sort.by(Sort.Direction.DESC, "startedAt"));
        List<MonitoringRunDTO> runs = monitoringRunRepository
                .findAllByOrderByStartedAtDesc(pageable)
                .stream()
                .map(runMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok(runs));
    }

    @GetMapping("/{runId}")
    @Operation(summary = "Detalle de una ejecución con totales por query y servidor")
    public ResponseEntity<ApiResponse<RunDetailDTO>> getRunDetail(@PathVariable UUID runId) {
        MonitoringRun run = monitoringRunRepository.findById(runId)
                .orElseThrow(() -> new ServerNotFoundException("Run not found: " + runId));

        List<QueryResult> results = queryResultRepository.findByRunId(runId);

        Map<UUID, long[]> byQuery = results.stream().collect(Collectors.groupingBy(
                QueryResult::getQueryId,
                Collectors.collectingAndThen(Collectors.toList(),
                        list -> new long[]{
                                list.stream().filter(r -> "SUCCESS".equals(r.getStatus())).count(),
                                list.stream().filter(r -> !"SUCCESS".equals(r.getStatus())).count()
                        })));

        Map<UUID, long[]> byServer = results.stream().collect(Collectors.groupingBy(
                QueryResult::getServerId,
                Collectors.collectingAndThen(Collectors.toList(),
                        list -> new long[]{
                                list.stream().filter(r -> "SUCCESS".equals(r.getStatus())).count(),
                                list.stream().filter(r -> !"SUCCESS".equals(r.getStatus())).count()
                        })));

        List<RunDetailDTO.QuerySummary> querySummaries = byQuery.entrySet().stream()
                .map(e -> {
                    String name = queryCatalogRepository.findById(e.getKey())
                            .map(q -> q.getName()).orElse(e.getKey().toString());
                    return RunDetailDTO.QuerySummary.builder()
                            .queryId(e.getKey())
                            .queryName(name)
                            .successCount(e.getValue()[0])
                            .failedCount(e.getValue()[1])
                            .build();
                }).collect(Collectors.toList());

        List<RunDetailDTO.ServerSummary> serverSummaries = byServer.entrySet().stream()
                .map(e -> {
                    String name = serverRegistryRepository.findById(e.getKey())
                            .map(s -> s.getName()).orElse(e.getKey().toString());
                    return RunDetailDTO.ServerSummary.builder()
                            .serverId(e.getKey())
                            .serverName(name)
                            .successCount(e.getValue()[0])
                            .failedCount(e.getValue()[1])
                            .build();
                }).collect(Collectors.toList());

        RunDetailDTO detail = RunDetailDTO.builder()
                .runId(run.getRunId())
                .triggeredBy(run.getTriggeredBy())
                .status(run.getStatus())
                .totalServers(run.getTotalServers())
                .totalQueries(run.getTotalQueries())
                .successCount(run.getSuccessCount())
                .failedCount(run.getFailedCount())
                .startedAt(run.getStartedAt())
                .finishedAt(run.getFinishedAt())
                .querySummaries(querySummaries)
                .serverSummaries(serverSummaries)
                .build();

        return ResponseEntity.ok(ApiResponse.ok(detail));
    }

    @GetMapping("/{runId}/results")
    @Operation(summary = "Resultados de una ejecución con filtros opcionales")
    public ResponseEntity<ApiResponse<Page<QueryResultDTO>>> getResults(
            @PathVariable UUID runId,
            @RequestParam(required = false) UUID queryId,
            @RequestParam(required = false) UUID serverId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "collectedAt"));
        Page<QueryResult> results = queryResultRepository
                .findByRunIdFiltered(runId, queryId, serverId, status, pageable);

        Page<QueryResultDTO> dtoPage = results.map(r -> {
            List<Map<String, Object>> data = null;
            if (r.getResultJson() != null) {
                try {
                    data = objectMapper.readValue(r.getResultJson(), new TypeReference<>() {});
                } catch (Exception e) {
                    log.warn("Failed to deserialize result_json for result {}", r.getId());
                }
            }
            String queryName = queryCatalogRepository.findById(r.getQueryId())
                    .map(q -> q.getName()).orElse(null);
            String serverName = serverRegistryRepository.findById(r.getServerId())
                    .map(s -> s.getName()).orElse(null);

            return QueryResultDTO.builder()
                    .id(r.getId())
                    .runId(r.getRunId())
                    .queryId(r.getQueryId())
                    .queryName(queryName)
                    .serverId(r.getServerId())
                    .serverName(serverName)
                    .resultData(data)
                    .rowCount(r.getRowCount())
                    .status(r.getStatus())
                    .errorMessage(r.getErrorMessage())
                    .durationMs(r.getDurationMs())
                    .collectedAt(r.getCollectedAt())
                    .build();
        });

        return ResponseEntity.ok(ApiResponse.ok(dtoPage));
    }

    @GetMapping("/{runId}/logs")
    @Operation(summary = "Logs de ejecución detallados")
    public ResponseEntity<ApiResponse<Page<ExecutionLogDTO>>> getLogs(
            @PathVariable UUID runId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "executedAt"));
        Page<ExecutionLog> logs = status != null
                ? executionLogRepository.findByRunIdAndStatus(runId, status, pageable)
                : executionLogRepository.findByRunId(runId, pageable);

        Page<ExecutionLogDTO> dtoPage = logs.map(l -> ExecutionLogDTO.builder()
                .id(l.getId())
                .runId(l.getRunId())
                .queryId(l.getQueryId())
                .serverId(l.getServerId())
                .attempt(l.getAttempt())
                .status(l.getStatus())
                .errorDetail(l.getErrorDetail())
                .durationMs(l.getDurationMs())
                .executedAt(l.getExecutedAt())
                .build());

        return ResponseEntity.ok(ApiResponse.ok(dtoPage));
    }
}
