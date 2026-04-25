package com.empresa.monitoring.dto.mapper;

import com.empresa.monitoring.domain.entity.QueryCatalog;
import com.empresa.monitoring.dto.response.QueryCatalogDTO;
import org.springframework.stereotype.Component;

@Component
public class QueryMapper {

    public QueryCatalogDTO toDTO(QueryCatalog entity) {
        return QueryCatalogDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .sqlText(entity.getSqlText())
                .targetDbType(entity.getTargetDbType())
                .timeoutSeconds(entity.getTimeoutSeconds())
                .active(entity.getActive())
                .displayOrder(entity.getDisplayOrder())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
