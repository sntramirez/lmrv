package com.empresa.monitoring.controller;

import com.empresa.monitoring.dto.request.CreateQueryRequest;
import com.empresa.monitoring.dto.request.UpdateQueryRequest;
import com.empresa.monitoring.dto.response.ApiResponse;
import com.empresa.monitoring.dto.response.QueryCatalogDTO;
import com.empresa.monitoring.service.QueryCatalogService;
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
@RequestMapping("/api/v1/queries")
@RequiredArgsConstructor
@Tag(name = "Query Catalog", description = "Catálogo de queries configurables")
public class QueryCatalogController {

    private final QueryCatalogService queryCatalogService;

    @GetMapping
    @Operation(summary = "Lista todas las queries del catálogo")
    public ResponseEntity<ApiResponse<List<QueryCatalogDTO>>> listAll() {
        return ResponseEntity.ok(ApiResponse.ok(queryCatalogService.findAll()));
    }

    @PostMapping
    @Operation(summary = "Crea una nueva query en el catálogo")
    public ResponseEntity<ApiResponse<QueryCatalogDTO>> create(@Valid @RequestBody CreateQueryRequest request) {
        QueryCatalogDTO dto = queryCatalogService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(dto, "Query created"));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza una query existente")
    public ResponseEntity<ApiResponse<QueryCatalogDTO>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateQueryRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(queryCatalogService.update(id, request), "Query updated"));
    }

    @DeleteMapping("/{id}/toggle")
    @Operation(summary = "Activa o desactiva una query")
    public ResponseEntity<ApiResponse<QueryCatalogDTO>> toggle(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(queryCatalogService.toggleActive(id), "Query toggled"));
    }
}
