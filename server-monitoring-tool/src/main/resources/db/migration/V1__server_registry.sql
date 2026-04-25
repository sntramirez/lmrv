CREATE TABLE server_registry (
    id            UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    name          VARCHAR(100)  NOT NULL,
    db_type       VARCHAR(20)   NOT NULL,
    host          VARCHAR(255)  NOT NULL,
    port          INTEGER       NOT NULL,
    database_name VARCHAR(100)  NOT NULL,
    username      VARCHAR(100)  NOT NULL,
    password_enc  VARCHAR(500)  NOT NULL,
    active        BIT           NOT NULL DEFAULT 1,
    created_at    DATETIME2     NOT NULL DEFAULT GETUTCDATE(),
    updated_at    DATETIME2     NOT NULL DEFAULT GETUTCDATE(),
    CONSTRAINT chk_db_type CHECK (db_type IN ('SQLSERVER', 'ORACLE'))
);

CREATE INDEX idx_sr_active  ON server_registry (active);
CREATE INDEX idx_sr_db_type ON server_registry (db_type);
