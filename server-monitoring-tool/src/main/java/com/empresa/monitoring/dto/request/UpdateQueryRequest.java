package com.empresa.monitoring.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UpdateQueryRequest {

    @Size(max = 150)
    private String name;

    private String description;

    private String sqlText;

    @Pattern(regexp = "SQLSERVER|ORACLE|BOTH", message = "targetDbType must be SQLSERVER, ORACLE or BOTH")
    private String targetDbType;

    @Min(1)
    @Max(300)
    private Integer timeoutSeconds;

    private Integer displayOrder;
}
