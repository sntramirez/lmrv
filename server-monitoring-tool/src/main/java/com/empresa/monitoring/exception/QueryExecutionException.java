package com.empresa.monitoring.exception;

import java.util.UUID;

public class QueryExecutionException extends RuntimeException {

    public QueryExecutionException(UUID queryId, UUID serverId, String reason) {
        super(String.format("Query %s failed on server %s: %s", queryId, serverId, reason));
    }

    public QueryExecutionException(String message) {
        super(message);
    }

    public QueryExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
