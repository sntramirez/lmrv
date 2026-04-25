CREATE TABLE query_result (
    id            UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    run_id        UNIQUEIDENTIFIER NOT NULL REFERENCES monitoring_run(run_id),
    query_id      UNIQUEIDENTIFIER NOT NULL REFERENCES query_catalog(id),
    server_id     UNIQUEIDENTIFIER NOT NULL REFERENCES server_registry(id),
    result_json   NVARCHAR(MAX),
    row_count     INTEGER          DEFAULT 0,
    status        VARCHAR(20)      NOT NULL DEFAULT 'SUCCESS',
    error_message NVARCHAR(MAX),
    duration_ms   BIGINT,
    collected_at  DATETIME2        NOT NULL DEFAULT GETUTCDATE(),
    CONSTRAINT chk_qr_status CHECK (status IN ('SUCCESS', 'FAILED', 'TIMEOUT'))
);

CREATE INDEX idx_qr_run     ON query_result (run_id);
CREATE INDEX idx_qr_query   ON query_result (query_id);
CREATE INDEX idx_qr_server  ON query_result (server_id);
CREATE INDEX idx_qr_date    ON query_result (collected_at DESC);
CREATE INDEX idx_qr_status  ON query_result (status);
