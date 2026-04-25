package com.empresa.monitoring.controller;

import com.empresa.monitoring.dto.request.CreateServerRequest;
import com.empresa.monitoring.dto.request.UpdateServerRequest;
import com.empresa.monitoring.dto.response.ApiResponse;
import com.empresa.monitoring.dto.response.ServerDTO;
import com.empresa.monitoring.service.ServerRegistryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/servers")
@RequiredArgsConstructor
@Tag(name = "Server Registry", description = "Registro de servidores monitoreados")
public class ServerController {

    private final ServerRegistryService serverRegistryService;

    @GetMapping
    @Operation(summary = "Lista todos los servidores registrados (sin contraseña)")
    public ResponseEntity<ApiResponse<List<ServerDTO>>> listAll() {
        return ResponseEntity.ok(ApiResponse.ok(serverRegistryService.findAll()));
    }

    @PostMapping
    @Operation(summary = "Registra un nuevo servidor")
    public ResponseEntity<ApiResponse<ServerDTO>> create(@Valid @RequestBody CreateServerRequest request) {
        ServerDTO dto = serverRegistryService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(dto, "Server registered"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un servidor existente")
    public ResponseEntity<ApiResponse<ServerDTO>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateServerRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(serverRegistryService.update(id, request), "Server updated"));
    }

    @DeleteMapping("/{id}/toggle")
    @Operation(summary = "Activa o desactiva un servidor")
    public ResponseEntity<ApiResponse<ServerDTO>> toggle(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(serverRegistryService.toggleActive(id), "Server toggled"));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Recarga los datasources dinámicos desde la base de datos")
    public ResponseEntity<ApiResponse<String>> refresh() {
        serverRegistryService.refresh();
        return ResponseEntity.ok(ApiResponse.ok("Datasources refreshed", "Refresh complete"));
    }
}
