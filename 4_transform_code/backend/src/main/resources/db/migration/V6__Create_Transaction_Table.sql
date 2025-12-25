-- =====================================================================
-- CardDemo Modernization - Transaction Table
-- =====================================================================
-- Description: Creates the transaction table corresponding to the 
--              COBOL TRANSACTION VSAM file and CVTRA01Y.cpy Copybook
-- Requirements: 9.1, 9.2, 9.5
-- Date: 2025-12-25
-- =====================================================================

-- Create transaction table
-- Corresponds to COBOL TRANSACTION VSAM file structure
CREATE TABLE transaction (
    -- Primary Key: Transaction ID (corresponds to TRAN-ID in CVTRA01Y.cpy)
    tran_id VARCHAR(16) NOT NULL,
    
    -- Transaction Type Code (corresponds to TRAN-TYPE-CD)
    tran_type_cd VARCHAR(2) NOT NULL,
    
    -- Transaction Category Code (corresponds to TRAN-CAT-CD)
    tran_cat_cd VARCHAR(4),
    
    -- Transaction Source (corresponds to TRAN-SOURCE)
    tran_source VARCHAR(10),
    
    -- Transaction Description (corresponds to TRAN-DESC)
    tran_desc VARCHAR(100),
    
    -- Transaction Amount (corresponds to TRAN-AMT)
    -- COBOL: PIC S9(8)V99 COMP-3 (packed decimal)
    tran_amt NUMERIC(10, 2) NOT NULL,
    
    -- Card Number (corresponds to TRAN-CARD-NUM)
    tran_card_num VARCHAR(16) NOT NULL,
    
    -- Merchant ID (corresponds to TRAN-MERCHANT-ID)
    tran_merchant_id VARCHAR(9),
    
    -- Merchant Name (corresponds to TRAN-MERCHANT-NAME)
    tran_merchant_name VARCHAR(50),
    
    -- Merchant City (corresponds to TRAN-MERCHANT-CITY)
    tran_merchant_city VARCHAR(50),
    
    -- Merchant ZIP (corresponds to TRAN-MERCHANT-ZIP)
    tran_merchant_zip VARCHAR(10),
    
    -- Transaction Date (corresponds to TRAN-DATE)
    tran_date TIMESTAMP NOT NULL,
    
    -- Transaction Original Timestamp (corresponds to TRAN-ORIG-TS)
    tran_orig_ts TIMESTAMP,
    
    -- Transaction Processing Timestamp (corresponds to TRAN-PROC-TS)
    tran_proc_ts TIMESTAMP,
    
    -- Audit timestamps (not in original COBOL, added for modernization)
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Primary Key Constraint
    CONSTRAINT pk_transaction PRIMARY KEY (tran_id),
    
    -- Foreign Key Constraint
    CONSTRAINT fk_transaction_card FOREIGN KEY (tran_card_num) 
        REFERENCES card(card_num) ON DELETE RESTRICT,
    
    -- Check Constraints
    CONSTRAINT chk_tran_amt CHECK (tran_amt != 0)
);

-- Create indexes for efficient querying and performance
-- These indexes are critical for transaction filtering and reporting
-- Requirement: 3.1 - Database query optimization with indexes

-- Composite index for card and date queries (most common query pattern)
CREATE INDEX idx_trans_acct_date ON transaction(tran_card_num, tran_date DESC);

-- Index for transaction type filtering
CREATE INDEX idx_trans_type ON transaction(tran_type_cd);

-- Index for transaction category filtering
CREATE INDEX idx_trans_category ON transaction(tran_cat_cd);

-- Index for date range queries
CREATE INDEX idx_trans_date ON transaction(tran_date DESC);

-- Index for merchant queries
CREATE INDEX idx_trans_merchant ON transaction(tran_merchant_id);

-- Index for transaction source
CREATE INDEX idx_trans_source ON transaction(tran_source);

-- Add comments for documentation
COMMENT ON TABLE transaction IS 'Transaction table - corresponds to COBOL TRANSACTION VSAM file';
COMMENT ON COLUMN transaction.tran_id IS 'Transaction ID - Primary Key (max 16 characters, legacy format preserved)';
COMMENT ON COLUMN transaction.tran_type_cd IS 'Transaction Type Code (2 characters)';
COMMENT ON COLUMN transaction.tran_cat_cd IS 'Transaction Category Code (4 characters)';
COMMENT ON COLUMN transaction.tran_amt IS 'Transaction Amount (COMP-3 packed decimal in COBOL)';
COMMENT ON COLUMN transaction.tran_card_num IS 'Card Number - Foreign Key to card table';
COMMENT ON COLUMN transaction.tran_date IS 'Transaction Date and Time';

-- Create trigger to automatically update updated_at on row updates
CREATE TRIGGER trg_transaction_updated_at
    BEFORE UPDATE ON transaction
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TRIGGER trg_transaction_updated_at ON transaction IS 'Trigger to automatically update updated_at timestamp';

-- Add index comments for documentation
COMMENT ON INDEX idx_trans_acct_date IS 'Composite index for card and date queries - optimizes most common query pattern';
COMMENT ON INDEX idx_trans_type IS 'Index for transaction type filtering';
COMMENT ON INDEX idx_trans_category IS 'Index for transaction category filtering';
COMMENT ON INDEX idx_trans_date IS 'Index for date range queries';
