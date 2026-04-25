package com.empresa.monitoring.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ServerDTO {

    private UUID id;
    private String name;
    private String dbType;
    private String host;
    private Integer port;
    private String databaseName;
    private String username;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
