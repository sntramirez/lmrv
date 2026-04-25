package com.empresa.monitoring.service;

import com.empresa.monitoring.domain.entity.ServerRegistry;
import com.empresa.monitoring.domain.repository.ServerRegistryRepository;
import com.empresa.monitoring.dto.mapper.ServerMapper;
import com.empresa.monitoring.dto.request.CreateServerRequest;
import com.empresa.monitoring.dto.request.UpdateServerRequest;
import com.empresa.monitoring.dto.response.ServerDTO;
import com.empresa.monitoring.exception.ServerNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jasypt.encryption.StringEncryptor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ServerRegistryService {

    private final ServerRegistryRepository serverRegistryRepository;
    private final ServerMapper serverMapper;
    private final StringEncryptor stringEncryptor;
    private final DynamicDataSourceService dynamicDataSourceService;

    public List<ServerDTO> findAll() {
        return serverRegistryRepository.findAll().stream()
                .map(serverMapper::toDTO)
                .collect(Collectors.toList());
    }

    public ServerDTO findById(UUID id) {
        return serverRegistryRepository.findById(id)
                .map(serverMapper::toDTO)
                .orElseThrow(() -> new ServerNotFoundException(id));
    }

    @Transactional
    public ServerDTO create(CreateServerRequest request) {
        if (serverRegistryRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Server name already exists: " + request.getName());
        }

        String encryptedPassword = stringEncryptor.encrypt(request.getPassword());

        ServerRegistry server = ServerRegistry.builder()
                .name(request.getName())
                .dbType(request.getDbType())
                .host(request.getHost())
                .port(request.getPort())
                .databaseName(request.getDatabaseName())
                .username(request.getUsername())
                .passwordEnc(encryptedPassword)
                .active(true)
                .build();

        server = serverRegistryRepository.save(server);
        log.info("Registered new server: {} ({})", server.getName(), server.getDbType());

        dynamicDataSourceService.refreshDataSources();
        return serverMapper.toDTO(server);
    }

    @Transactional
    public ServerDTO update(UUID id, UpdateServerRequest request) {
        ServerRegistry server = serverRegistryRepository.findById(id)
                .orElseThrow(() -> new ServerNotFoundException(id));

        if (request.getName() != null) server.setName(request.getName());
        if (request.getHost() != null) server.setHost(request.getHost());
        if (request.getPort() != null) server.setPort(request.getPort());
        if (request.getDatabaseName() != null) server.setDatabaseName(request.getDatabaseName());
        if (request.getUsername() != null) server.setUsername(request.getUsername());
        if (request.getPassword() != null) {
            server.setPasswordEnc(stringEncryptor.encrypt(request.getPassword()));
        }

        server = serverRegistryRepository.save(server);
        dynamicDataSourceService.refreshDataSources();

        log.info("Updated server: {}", server.getName());
        return serverMapper.toDTO(server);
    }

    @Transactional
    public ServerDTO toggleActive(UUID id) {
        ServerRegistry server = serverRegistryRepository.findById(id)
                .orElseThrow(() -> new ServerNotFoundException(id));

        server.setActive(!server.getActive());
        server = serverRegistryRepository.save(server);
        dynamicDataSourceService.refreshDataSources();

        log.info("Server '{}' active={}", server.getName(), server.getActive());
        return serverMapper.toDTO(server);
    }

    public void refresh() {
        dynamicDataSourceService.refreshDataSources();
    }
}
