package com.empresa.monitoring.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateQueryRequest {

    @NotBlank
    @Size(max = 150)
    private String name;

    private String description;

    @NotBlank
    private String sqlText;

    @Pattern(regexp = "SQLSERVER|ORACLE|BOTH", message = "targetDbType must be SQLSERVER, ORACLE or BOTH")
    private String targetDbType = "BOTH";

    @Min(1)
    @Max(300)
    private Integer timeoutSeconds = 30;

    private Integer displayOrder = 0;
}
