package com.empresa.monitoring.controller;

import com.empresa.monitoring.dto.request.UpdateCronRequest;
import com.empresa.monitoring.dto.response.ApiResponse;
import com.empresa.monitoring.dto.response.MonitoringRunDTO;
import com.empresa.monitoring.dto.response.SchedulerStatusDTO;
import com.empresa.monitoring.scheduler.MonitoringScheduler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/scheduler")
@RequiredArgsConstructor
@Tag(name = "Scheduler", description = "Control del scheduler de monitoreo")
public class SchedulerController {

    private final MonitoringScheduler monitoringScheduler;

    @GetMapping("/status")
    @Operation(summary = "Estado actual del scheduler")
    public ResponseEntity<ApiResponse<SchedulerStatusDTO>> status() {
        return ResponseEntity.ok(ApiResponse.ok(monitoringScheduler.getStatus()));
    }

    @PostMapping("/trigger")
    @Operation(summary = "Dispara una ejecución manual inmediata")
    public ResponseEntity<ApiResponse<MonitoringRunDTO>> trigger() {
        MonitoringRunDTO result = monitoringScheduler.triggerManually();
        return ResponseEntity.ok(ApiResponse.ok(result, "Manual run triggered"));
    }

    @PutMapping("/cron")
    @Operation(summary = "Actualiza la expresión cron en caliente")
    public ResponseEntity<ApiResponse<String>> updateCron(@Valid @RequestBody UpdateCronRequest request) {
        monitoringScheduler.updateCron(request.getCron());
        return ResponseEntity.ok(ApiResponse.ok(request.getCron(), "Cron expression updated"));
    }
}
