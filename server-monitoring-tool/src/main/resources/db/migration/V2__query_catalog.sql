CREATE TABLE query_catalog (
    id              UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    name            VARCHAR(150)  NOT NULL,
    description     NVARCHAR(MAX),
    sql_text        NVARCHAR(MAX) NOT NULL,
    target_db_type  VARCHAR(20)   NOT NULL DEFAULT 'BOTH',
    timeout_seconds INTEGER       NOT NULL DEFAULT 30,
    active          BIT           NOT NULL DEFAULT 1,
    display_order   INTEGER       NOT NULL DEFAULT 0,
    created_at      DATETIME2     NOT NULL DEFAULT GETUTCDATE(),
    CONSTRAINT uq_query_name    UNIQUE (name),
    CONSTRAINT chk_target_type  CHECK (target_db_type IN ('SQLSERVER', 'ORACLE', 'BOTH'))
);

CREATE INDEX idx_qc_active ON query_catalog (active, display_order);
