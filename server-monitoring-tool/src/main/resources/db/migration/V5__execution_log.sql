CREATE TABLE execution_log (
    id           UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    run_id       UNIQUEIDENTIFIER NOT NULL REFERENCES monitoring_run(run_id),
    query_id     UNIQUEIDENTIFIER NOT NULL REFERENCES query_catalog(id),
    server_id    UNIQUEIDENTIFIER NOT NULL REFERENCES server_registry(id),
    attempt      INTEGER          NOT NULL DEFAULT 1,
    status       VARCHAR(20)      NOT NULL,
    error_detail NVARCHAR(MAX),
    duration_ms  BIGINT,
    executed_at  DATETIME2        NOT NULL DEFAULT GETUTCDATE(),
    CONSTRAINT chk_el_status CHECK (status IN ('SUCCESS', 'FAILED', 'TIMEOUT'))
);

CREATE INDEX idx_el_run    ON execution_log (run_id);
CREATE INDEX idx_el_server ON execution_log (server_id);
CREATE INDEX idx_el_status ON execution_log (status);
