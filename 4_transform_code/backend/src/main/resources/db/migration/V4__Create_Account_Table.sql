-- =====================================================================
-- CardDemo Modernization - Account Table
-- =====================================================================
-- Description: Creates the account table corresponding to the 
--              COBOL ACCOUNT VSAM file and CVACT01Y.cpy Copybook
-- Requirements: 9.1, 9.2, 9.5
-- Date: 2025-12-25
-- =====================================================================

-- Create account table
-- Corresponds to COBOL ACCOUNT VSAM file structure
CREATE TABLE account (
    -- Primary Key: Account ID (corresponds to ACCT-ID in CVACT01Y.cpy)
    acct_id VARCHAR(11) NOT NULL,
    
    -- Account Active Status (corresponds to ACCT-ACTIVE-STATUS)
    -- Y = Active, N = Inactive
    acct_active_status VARCHAR(1) NOT NULL DEFAULT 'Y',
    
    -- Current Balance (corresponds to ACCT-CURR-BAL)
    -- COBOL: PIC S9(8)V99 COMP-3 (packed decimal)
    acct_curr_bal NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    
    -- Credit Limit (corresponds to ACCT-CREDIT-LIMIT)
    -- COBOL: PIC S9(8)V99 COMP-3 (packed decimal)
    acct_credit_limit NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    
    -- Cash Credit Limit (corresponds to ACCT-CASH-CREDIT-LIMIT)
    -- COBOL: PIC S9(8)V99 COMP-3 (packed decimal)
    acct_cash_credit_limit NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    
    -- Account Open Date (corresponds to ACCT-OPEN-DATE)
    acct_open_date DATE NOT NULL,
    
    -- Account Expiration Date (corresponds to ACCT-EXPIRATION-DATE)
    acct_expiration_date DATE,
    
    -- Account Reissue Date (corresponds to ACCT-REISSUE-DATE)
    acct_reissue_date DATE,
    
    -- Current Cycle Credit (corresponds to ACCT-CURR-CYC-CREDIT)
    -- COBOL: PIC S9(8)V99 COMP-3 (packed decimal)
    acct_curr_cyc_credit NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    
    -- Current Cycle Debit (corresponds to ACCT-CURR-CYC-DEBIT)
    -- COBOL: PIC S9(8)V99 COMP-3 (packed decimal)
    acct_curr_cyc_debit NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    
    -- Account Group ID (corresponds to ACCT-GROUP-ID)
    acct_group_id VARCHAR(10),
    
    -- Foreign Key: Customer ID
    cust_id VARCHAR(9) NOT NULL,
    
    -- Audit timestamps (not in original COBOL, added for modernization)
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Primary Key Constraint
    CONSTRAINT pk_account PRIMARY KEY (acct_id),
    
    -- Foreign Key Constraint
    CONSTRAINT fk_account_customer FOREIGN KEY (cust_id) 
        REFERENCES customer(cust_id) ON DELETE RESTRICT,
    
    -- Check Constraints
    CONSTRAINT chk_account_status CHECK (acct_active_status IN ('Y', 'N')),
    CONSTRAINT chk_credit_limit CHECK (acct_credit_limit >= 0),
    CONSTRAINT chk_cash_credit_limit CHECK (acct_cash_credit_limit >= 0),
    CONSTRAINT chk_curr_cyc_credit CHECK (acct_curr_cyc_credit >= 0),
    CONSTRAINT chk_curr_cyc_debit CHECK (acct_curr_cyc_debit >= 0)
);

-- Create indexes for efficient querying
-- Corresponds to VSAM Alternate Indexes (AIX)
CREATE INDEX idx_account_customer ON account(cust_id);
CREATE INDEX idx_account_status ON account(acct_active_status);
CREATE INDEX idx_account_group ON account(acct_group_id);
CREATE INDEX idx_account_open_date ON account(acct_open_date);

-- Add comments for documentation
COMMENT ON TABLE account IS 'Account table - corresponds to COBOL ACCOUNT VSAM file';
COMMENT ON COLUMN account.acct_id IS 'Account ID - Primary Key (max 11 characters)';
COMMENT ON COLUMN account.acct_active_status IS 'Account Active Status: Y=Active, N=Inactive';
COMMENT ON COLUMN account.acct_curr_bal IS 'Current Balance (COMP-3 packed decimal in COBOL)';
COMMENT ON COLUMN account.acct_credit_limit IS 'Credit Limit (COMP-3 packed decimal in COBOL)';
COMMENT ON COLUMN account.acct_cash_credit_limit IS 'Cash Credit Limit (COMP-3 packed decimal in COBOL)';
COMMENT ON COLUMN account.acct_curr_cyc_credit IS 'Current Cycle Credit (COMP-3 packed decimal in COBOL)';
COMMENT ON COLUMN account.acct_curr_cyc_debit IS 'Current Cycle Debit (COMP-3 packed decimal in COBOL)';
COMMENT ON COLUMN account.cust_id IS 'Customer ID - Foreign Key to customer table';

-- Create trigger to automatically update updated_at on row updates
CREATE TRIGGER trg_account_updated_at
    BEFORE UPDATE ON account
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TRIGGER trg_account_updated_at ON account IS 'Trigger to automatically update updated_at timestamp';
