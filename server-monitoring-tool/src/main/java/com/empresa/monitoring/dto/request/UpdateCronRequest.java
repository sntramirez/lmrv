package com.empresa.monitoring.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateCronRequest {

    @NotBlank(message = "cron expression is required")
    private String cron;
}
