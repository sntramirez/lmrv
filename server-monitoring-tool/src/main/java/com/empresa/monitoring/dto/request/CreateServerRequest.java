package com.empresa.monitoring.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateServerRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    @Pattern(regexp = "SQLSERVER|ORACLE", message = "dbType must be SQLSERVER or ORACLE")
    private String dbType;

    @NotBlank
    @Size(max = 255)
    private String host;

    @NotNull
    @Min(1)
    @Max(65535)
    private Integer port;

    @NotBlank
    @Size(max = 100)
    private String databaseName;

    @NotBlank
    @Size(max = 100)
    private String username;

    @NotBlank
    @Size(max = 200)
    private String password;
}
