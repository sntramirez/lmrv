package com.empresa.monitoring.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UpdateServerRequest {

    @Size(max = 100)
    private String name;

    @Size(max = 255)
    private String host;

    @Min(1)
    @Max(65535)
    private Integer port;

    @Size(max = 100)
    private String databaseName;

    @Size(max = 100)
    private String username;

    @Size(max = 200)
    private String password;
}
