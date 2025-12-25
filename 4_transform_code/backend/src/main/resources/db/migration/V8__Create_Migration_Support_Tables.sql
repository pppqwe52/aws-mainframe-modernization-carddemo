-- V8__Create_Migration_Support_Tables.sql
-- Create tables to track data migration from VSAM to PostgreSQL
-- Requirements: 9.1, 9.3

-- Migration tracking table
CREATE TABLE IF NOT EXISTS migration_log (
    id BIGSERIAL PRIMARY KEY,
    migration_name VARCHAR(100) NOT NULL,
    source_file VARCHAR(255) NOT NULL,
    target_table VARCHAR(100) NOT NULL,
    records_processed INTEGER DEFAULT 0,
    records_success INTEGER DEFAULT 0,
    records_failed INTEGER DEFAULT 0,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    error_message TEXT,
    CONSTRAINT chk_migration_status CHECK (status IN ('IN_PROGRESS', 'COMPLETED', 'FAILED', 'ROLLED_BACK'))
);

-- Migration error details table
CREATE TABLE IF NOT EXISTS migration_errors (
    id BIGSERIAL PRIMARY KEY,
    migration_log_id BIGINT NOT NULL REFERENCES migration_log(id),
    record_number INTEGER NOT NULL,
    source_data TEXT,
    error_type VARCHAR(50) NOT NULL,
    error_message TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for performance
CREATE INDEX idx_migration_log_status ON migration_log(status);
CREATE INDEX idx_migration_log_name ON migration_log(migration_name);
CREATE INDEX idx_migration_errors_log_id ON migration_errors(migration_log_id);

-- Add comments
COMMENT ON TABLE migration_log IS 'Tracks data migration operations from VSAM to PostgreSQL';
COMMENT ON TABLE migration_errors IS 'Stores detailed error information for failed migration records';
COMMENT ON COLUMN migration_log.migration_name IS 'Unique identifier for the migration operation';
COMMENT ON COLUMN migration_log.source_file IS 'Path to the source VSAM/ASCII data file';
COMMENT ON COLUMN migration_log.target_table IS 'Target PostgreSQL table name';
COMMENT ON COLUMN migration_log.records_processed IS 'Total number of records processed';
COMMENT ON COLUMN migration_log.records_success IS 'Number of successfully migrated records';
COMMENT ON COLUMN migration_log.records_failed IS 'Number of failed records';
