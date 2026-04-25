CREATE TABLE monitoring_run (
    run_id        UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    triggered_by  VARCHAR(50)  NOT NULL DEFAULT 'SCHEDULER',
    status        VARCHAR(20)  NOT NULL DEFAULT 'RUNNING',
    total_servers INTEGER,
    total_queries INTEGER,
    success_count INTEGER      DEFAULT 0,
    failed_count  INTEGER      DEFAULT 0,
    started_at    DATETIME2    NOT NULL DEFAULT GETUTCDATE(),
    finished_at   DATETIME2,
    CONSTRAINT chk_triggered_by CHECK (triggered_by IN ('SCHEDULER', 'API', 'MANUAL')),
    CONSTRAINT chk_run_status   CHECK (status IN ('RUNNING', 'COMPLETED', 'FAILED'))
);

CREATE INDEX idx_mr_started ON monitoring_run (started_at DESC);
CREATE INDEX idx_mr_status  ON monitoring_run (status);
