package com.empresa.monitoring.service;

import com.empresa.monitoring.domain.entity.ExecutionLog;
import com.empresa.monitoring.domain.entity.QueryCatalog;
import com.empresa.monitoring.domain.entity.QueryResult;
import com.empresa.monitoring.domain.entity.ServerRegistry;
import com.empresa.monitoring.domain.repository.ExecutionLogRepository;
import com.empresa.monitoring.domain.repository.QueryResultRepository;
import com.empresa.monitoring.exception.QueryExecutionException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
@RequiredArgsConstructor
public class QueryExecutorService {

    private final DynamicDataSourceService dynamicDataSourceService;
    private final QueryResultRepository queryResultRepository;
    private final ExecutionLogRepository executionLogRepository;
    private final ObjectMapper objectMapper;

    private final ThreadLocal<AtomicInteger> attemptCounter = ThreadLocal.withInitial(() -> new AtomicInteger(0));

    @Retryable(
            retryFor = {QueryExecutionException.class, Exception.class},
            maxAttempts = 2,
            backoff = @Backoff(delay = 3000)
    )
    public QueryResult executeQuery(UUID runId, QueryCatalog query, ServerRegistry server) {
        int attempt = attemptCounter.get().incrementAndGet();
        long startMs = System.currentTimeMillis();

        log.debug("Executing query '{}' on server '{}' (attempt {})",
                query.getName(), server.getName(), attempt);

        try {
            DataSource ds = dynamicDataSourceService.getDataSource(server.getId());
            JdbcTemplate jdbc = new JdbcTemplate(ds);
            jdbc.setQueryTimeout(query.getTimeoutSeconds());

            List<Map<String, Object>> rows = jdbc.queryForList(query.getSqlText());
            long durationMs = System.currentTimeMillis() - startMs;

            String resultJson = objectMapper.writeValueAsString(rows);

            QueryResult result = QueryResult.builder()
                    .runId(runId)
                    .queryId(query.getId())
                    .serverId(server.getId())
                    .resultJson(resultJson)
                    .rowCount(rows.size())
                    .status("SUCCESS")
                    .durationMs(durationMs)
                    .build();

            queryResultRepository.save(result);

            saveExecutionLog(runId, query.getId(), server.getId(), attempt, "SUCCESS", null, durationMs);

            log.debug("Query '{}' on '{}' succeeded: {} rows in {}ms",
                    query.getName(), server.getName(), rows.size(), durationMs);

            return result;

        } catch (Exception ex) {
            long durationMs = System.currentTimeMillis() - startMs;
            log.warn("Query '{}' on server '{}' failed (attempt {}): {}",
                    query.getName(), server.getName(), attempt, ex.getMessage());

            saveExecutionLog(runId, query.getId(), server.getId(), attempt, "FAILED",
                    truncate(ex.getMessage(), 2000), durationMs);

            throw new QueryExecutionException(
                    String.format("Query '%s' failed on server '%s'", query.getName(), server.getName()), ex);
        } finally {
            attemptCounter.remove();
        }
    }

    public QueryResult buildFailedResult(UUID runId, QueryCatalog query, ServerRegistry server,
                                         String errorMessage, long durationMs) {
        QueryResult result = QueryResult.builder()
                .runId(runId)
                .queryId(query.getId())
                .serverId(server.getId())
                .rowCount(0)
                .status("FAILED")
                .errorMessage(truncate(errorMessage, 2000))
                .durationMs(durationMs)
                .build();
        return queryResultRepository.save(result);
    }

    public QueryResult buildTimeoutResult(UUID runId, QueryCatalog query, ServerRegistry server,
                                           long durationMs) {
        QueryResult result = QueryResult.builder()
                .runId(runId)
                .queryId(query.getId())
                .serverId(server.getId())
                .rowCount(0)
                .status("TIMEOUT")
                .errorMessage("Query timed out after " + query.getTimeoutSeconds() + "s")
                .durationMs(durationMs)
                .build();
        return queryResultRepository.save(result);
    }

    private void saveExecutionLog(UUID runId, UUID queryId, UUID serverId,
                                   int attempt, String status, String errorDetail, long durationMs) {
        try {
            ExecutionLog log = ExecutionLog.builder()
                    .runId(runId)
                    .queryId(queryId)
                    .serverId(serverId)
                    .attempt(attempt)
                    .status(status)
                    .errorDetail(errorDetail)
                    .durationMs(durationMs)
                    .build();
            executionLogRepository.save(log);
        } catch (Exception e) {
            log.error("Failed to save execution log: {}", e.getMessage());
        }
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return null;
        return text.length() > maxLen ? text.substring(0, maxLen) : text;
    }
}
