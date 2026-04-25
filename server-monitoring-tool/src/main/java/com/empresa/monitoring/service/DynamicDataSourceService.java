package com.empresa.monitoring.service;

import com.empresa.monitoring.domain.entity.ServerRegistry;
import com.empresa.monitoring.domain.repository.ServerRegistryRepository;
import com.empresa.monitoring.exception.ServerNotFoundException;
import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jasypt.encryption.StringEncryptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DynamicDataSourceService {

    private final ServerRegistryRepository serverRegistryRepository;
    private final StringEncryptor stringEncryptor;

    @Value("${monitoring.datasource.connection-timeout:10000}")
    private long connectionTimeout;

    @Value("${monitoring.datasource.max-pool-size:3}")
    private int maxPoolSize;

    @Value("${monitoring.datasource.min-idle:1}")
    private int minIdle;

    @Value("${monitoring.datasource.idle-timeout:300000}")
    private long idleTimeout;

    @Value("${monitoring.datasource.max-lifetime:600000}")
    private long maxLifetime;

    private final ConcurrentHashMap<UUID, HikariDataSource> dataSources = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        log.info("Initializing dynamic datasources...");
        loadDataSources();
        log.info("Initialized {} datasources", dataSources.size());
    }

    public DataSource getDataSource(UUID serverId) {
        HikariDataSource ds = dataSources.get(serverId);
        if (ds == null) {
            throw new ServerNotFoundException(serverId);
        }
        return ds;
    }

    public synchronized void refreshDataSources() {
        log.info("Refreshing datasources...");
        List<ServerRegistry> activeServers = serverRegistryRepository.findAllByActiveTrue();
        Set<UUID> activeIds = activeServers.stream()
                .map(ServerRegistry::getId)
                .collect(Collectors.toSet());

        // Close datasources no longer active
        dataSources.entrySet().removeIf(entry -> {
            if (!activeIds.contains(entry.getKey())) {
                log.info("Closing datasource for server {}", entry.getKey());
                entry.getValue().close();
                return true;
            }
            return false;
        });

        // Open new datasources
        for (ServerRegistry server : activeServers) {
            dataSources.computeIfAbsent(server.getId(), id -> buildDataSource(server));
        }

        log.info("Datasource refresh complete. Active pool size: {}", dataSources.size());
    }

    private void loadDataSources() {
        List<ServerRegistry> servers = serverRegistryRepository.findAllByActiveTrue();
        for (ServerRegistry server : servers) {
            try {
                HikariDataSource ds = buildDataSource(server);
                dataSources.put(server.getId(), ds);
                log.info("Datasource created for server: {} ({})", server.getName(), server.getDbType());
            } catch (Exception e) {
                log.error("Failed to create datasource for server {}: {}", server.getName(), e.getMessage());
            }
        }
    }

    private HikariDataSource buildDataSource(ServerRegistry server) {
        String decryptedPassword = stringEncryptor.decrypt(server.getPasswordEnc());

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(buildJdbcUrl(server));
        config.setUsername(server.getUsername());
        config.setPassword(decryptedPassword);
        config.setDriverClassName(resolveDriverClass(server.getDbType()));
        config.setPoolName("pool-" + server.getName());
        config.setMaximumPoolSize(maxPoolSize);
        config.setMinimumIdle(minIdle);
        config.setConnectionTimeout(connectionTimeout);
        config.setIdleTimeout(idleTimeout);
        config.setMaxLifetime(maxLifetime);
        config.setAutoCommit(true);

        return new HikariDataSource(config);
    }

    private String buildJdbcUrl(ServerRegistry server) {
        return switch (server.getDbType()) {
            case "SQLSERVER" -> String.format(
                    "jdbc:sqlserver://%s:%d;databaseName=%s;encrypt=true;trustServerCertificate=true;loginTimeout=10;",
                    server.getHost(), server.getPort(), server.getDatabaseName());
            case "ORACLE" -> String.format(
                    "jdbc:oracle:thin:@%s:%d:%s",
                    server.getHost(), server.getPort(), server.getDatabaseName());
            default -> throw new IllegalArgumentException("Unsupported db type: " + server.getDbType());
        };
    }

    private String resolveDriverClass(String dbType) {
        return switch (dbType) {
            case "SQLSERVER" -> "com.microsoft.sqlserver.jdbc.SQLServerDriver";
            case "ORACLE"    -> "oracle.jdbc.OracleDriver";
            default -> throw new IllegalArgumentException("Unsupported db type: " + dbType);
        };
    }

    public int getActivePoolCount() {
        return dataSources.size();
    }

    @PreDestroy
    public void shutdown() {
        log.info("Shutting down {} dynamic datasources", dataSources.size());
        dataSources.values().forEach(HikariDataSource::close);
        dataSources.clear();
    }
}
