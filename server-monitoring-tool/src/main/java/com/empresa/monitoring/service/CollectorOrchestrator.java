package com.empresa.monitoring.service;

import com.empresa.monitoring.domain.entity.MonitoringRun;
import com.empresa.monitoring.domain.entity.QueryCatalog;
import com.empresa.monitoring.domain.entity.QueryResult;
import com.empresa.monitoring.domain.entity.ServerRegistry;
import com.empresa.monitoring.domain.repository.MonitoringRunRepository;
import com.empresa.monitoring.domain.repository.QueryCatalogRepository;
import com.empresa.monitoring.domain.repository.ServerRegistryRepository;
import com.empresa.monitoring.dto.mapper.RunMapper;
import com.empresa.monitoring.dto.response.MonitoringRunDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class CollectorOrchestrator {

    private final MonitoringRunRepository monitoringRunRepository;
    private final QueryCatalogRepository queryCatalogRepository;
    private final ServerRegistryRepository serverRegistryRepository;
    private final QueryExecutorService queryExecutorService;
    private final RunMapper runMapper;

    @Qualifier("collectorExecutor")
    private final Executor executor;

    private static final int GLOBAL_TIMEOUT_SECONDS = 180;

    public MonitoringRunDTO executeRun(String triggeredBy) {
        log.info("Starting monitoring run triggered by: {}", triggeredBy);

        MonitoringRun run = monitoringRunRepository.save(MonitoringRun.builder()
                .triggeredBy(triggeredBy)
                .status("RUNNING")
                .build());

        UUID runId = run.getRunId();

        try {
            List<QueryCatalog> queries = queryCatalogRepository.findAllByActiveTrueOrderByDisplayOrder();
            List<ServerRegistry> servers = serverRegistryRepository.findAllByActiveTrue();

            run.setTotalQueries(queries.size());
            run.setTotalServers(servers.size());
            monitoringRunRepository.save(run);

            log.info("Run {}: {} queries x {} servers", runId, queries.size(), servers.size());

            List<CompletableFuture<QueryResult>> futures = new ArrayList<>();
            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger failedCount = new AtomicInteger(0);

            for (QueryCatalog query : queries) {
                for (ServerRegistry server : servers) {
                    if (!isCompatible(query.getTargetDbType(), server.getDbType())) {
                        continue;
                    }

                    long queryTimeoutMs = query.getTimeoutSeconds() * 1000L;

                    CompletableFuture<QueryResult> future = CompletableFuture
                            .supplyAsync(() -> queryExecutorService.executeQuery(runId, query, server), executor)
                            .orTimeout(queryTimeoutMs, TimeUnit.MILLISECONDS)
                            .exceptionally(ex -> {
                                long durationMs = queryTimeoutMs;
                                if (ex.getCause() instanceof TimeoutException) {
                                    log.warn("TIMEOUT: query '{}' on server '{}'", query.getName(), server.getName());
                                    failedCount.incrementAndGet();
                                    return queryExecutorService.buildTimeoutResult(runId, query, server, durationMs);
                                }
                                log.error("FAILED: query '{}' on server '{}': {}",
                                        query.getName(), server.getName(), ex.getMessage());
                                failedCount.incrementAndGet();
                                return queryExecutorService.buildFailedResult(runId, query, server,
                                        ex.getMessage(), durationMs);
                            })
                            .thenApply(result -> {
                                if ("SUCCESS".equals(result.getStatus())) {
                                    successCount.incrementAndGet();
                                }
                                return result;
                            });

                    futures.add(future);
                }
            }

            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0]));

            try {
                allFutures.get(GLOBAL_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            } catch (TimeoutException e) {
                log.warn("Run {} reached global timeout of {}s. Some futures may still be running.",
                        runId, GLOBAL_TIMEOUT_SECONDS);
            } catch (Exception e) {
                log.error("Run {} encountered error during join: {}", runId, e.getMessage());
            }

            run.setStatus("COMPLETED");
            run.setSuccessCount(successCount.get());
            run.setFailedCount(failedCount.get());
            run.setFinishedAt(LocalDateTime.now());
            monitoringRunRepository.save(run);

            log.info("Run {} COMPLETED: success={}, failed={}", runId, successCount.get(), failedCount.get());

        } catch (Exception e) {
            log.error("Run {} FAILED with unexpected error: {}", runId, e.getMessage(), e);
            run.setStatus("FAILED");
            run.setFinishedAt(LocalDateTime.now());
            monitoringRunRepository.save(run);
        }

        return runMapper.toDTO(monitoringRunRepository.findById(runId).orElse(run));
    }

    private boolean isCompatible(String targetDbType, String serverDbType) {
        return "BOTH".equals(targetDbType) || targetDbType.equals(serverDbType);
    }
}
