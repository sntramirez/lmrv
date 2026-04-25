package com.empresa.monitoring.dto.mapper;

import com.empresa.monitoring.domain.entity.ServerRegistry;
import com.empresa.monitoring.dto.response.ServerDTO;
import org.springframework.stereotype.Component;

@Component
public class ServerMapper {

    public ServerDTO toDTO(ServerRegistry entity) {
        return ServerDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .dbType(entity.getDbType())
                .host(entity.getHost())
                .port(entity.getPort())
                .databaseName(entity.getDatabaseName())
                .username(entity.getUsername())
                .active(entity.getActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
