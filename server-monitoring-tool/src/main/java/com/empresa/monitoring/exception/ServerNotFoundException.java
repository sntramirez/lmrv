package com.empresa.monitoring.exception;

import java.util.UUID;

public class ServerNotFoundException extends RuntimeException {

    public ServerNotFoundException(UUID serverId) {
        super("Server not found with id: " + serverId);
    }

    public ServerNotFoundException(String message) {
        super(message);
    }
}
