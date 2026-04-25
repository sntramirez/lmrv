package com.empresa.monitoring.service;

import com.empresa.monitoring.domain.entity.QueryCatalog;
import com.empresa.monitoring.domain.repository.QueryCatalogRepository;
import com.empresa.monitoring.dto.mapper.QueryMapper;
import com.empresa.monitoring.dto.request.CreateQueryRequest;
import com.empresa.monitoring.dto.request.UpdateQueryRequest;
import com.empresa.monitoring.dto.response.QueryCatalogDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QueryCatalogService {

    private final QueryCatalogRepository queryCatalogRepository;
    private final QueryMapper queryMapper;

    public List<QueryCatalogDTO> findAll() {
        return queryCatalogRepository.findAll().stream()
                .sorted((a, b) -> Integer.compare(a.getDisplayOrder(), b.getDisplayOrder()))
                .map(queryMapper::toDTO)
                .collect(Collectors.toList());
    }

    public QueryCatalogDTO findById(UUID id) {
        return queryCatalogRepository.findById(id)
                .map(queryMapper::toDTO)
                .orElseThrow(() -> new NoSuchElementException("Query not found: " + id));
    }

    @Transactional
    public QueryCatalogDTO create(CreateQueryRequest request) {
        if (queryCatalogRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Query name already exists: " + request.getName());
        }

        QueryCatalog query = QueryCatalog.builder()
                .name(request.getName())
                .description(request.getDescription())
                .sqlText(request.getSqlText())
                .targetDbType(request.getTargetDbType() != null ? request.getTargetDbType() : "BOTH")
                .timeoutSeconds(request.getTimeoutSeconds() != null ? request.getTimeoutSeconds() : 30)
                .active(true)
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .build();

        query = queryCatalogRepository.save(query);
        log.info("Created query: {} ({})", query.getName(), query.getTargetDbType());
        return queryMapper.toDTO(query);
    }

    @Transactional
    public QueryCatalogDTO update(UUID id, UpdateQueryRequest request) {
        QueryCatalog query = queryCatalogRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Query not found: " + id));

        if (request.getName() != null) query.setName(request.getName());
        if (request.getDescription() != null) query.setDescription(request.getDescription());
        if (request.getSqlText() != null) query.setSqlText(request.getSqlText());
        if (request.getTargetDbType() != null) query.setTargetDbType(request.getTargetDbType());
        if (request.getTimeoutSeconds() != null) query.setTimeoutSeconds(request.getTimeoutSeconds());
        if (request.getDisplayOrder() != null) query.setDisplayOrder(request.getDisplayOrder());

        query = queryCatalogRepository.save(query);
        log.info("Updated query: {}", query.getName());
        return queryMapper.toDTO(query);
    }

    @Transactional
    public QueryCatalogDTO toggleActive(UUID id) {
        QueryCatalog query = queryCatalogRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Query not found: " + id));

        query.setActive(!query.getActive());
        query = queryCatalogRepository.save(query);

        log.info("Query '{}' active={}", query.getName(), query.getActive());
        return queryMapper.toDTO(query);
    }
}
