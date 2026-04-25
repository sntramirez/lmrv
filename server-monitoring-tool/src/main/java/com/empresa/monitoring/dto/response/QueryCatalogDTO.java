package com.empresa.monitoring.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class QueryCatalogDTO {

    private UUID id;
    private String name;
    private String description;
    private String sqlText;
    private String targetDbType;
    private Integer timeoutSeconds;
    private Boolean active;
    private Integer displayOrder;
    private LocalDateTime createdAt;
}
