-- =====================================================================
-- CardDemo Modernization - Customer Table
-- =====================================================================
-- Description: Creates the customer table corresponding to the 
--              COBOL CUSTOMER VSAM file and CVCUS01Y.cpy Copybook
-- Requirements: 9.1, 9.2, 9.5
-- Date: 2025-12-25
-- =====================================================================

-- Create customer table
-- Corresponds to COBOL CUSTOMER VSAM file structure
CREATE TABLE customer (
    -- Primary Key: Customer ID (corresponds to CUST-ID in CVCUS01Y.cpy)
    cust_id VARCHAR(9) NOT NULL,
    
    -- Customer First Name (corresponds to CUST-FIRST-NAME)
    cust_first_name VARCHAR(25) NOT NULL,
    
    -- Customer Middle Name (corresponds to CUST-MIDDLE-NAME)
    cust_middle_name VARCHAR(25),
    
    -- Customer Last Name (corresponds to CUST-LAST-NAME)
    cust_last_name VARCHAR(25) NOT NULL,
    
    -- Address Line 1 (corresponds to CUST-ADDR-LINE-1)
    cust_addr_line_1 VARCHAR(50),
    
    -- Address Line 2 (corresponds to CUST-ADDR-LINE-2)
    cust_addr_line_2 VARCHAR(50),
    
    -- Address Line 3 (corresponds to CUST-ADDR-LINE-3)
    cust_addr_line_3 VARCHAR(50),
    
    -- State Code (corresponds to CUST-ADDR-STATE-CD)
    cust_addr_state_cd VARCHAR(2),
    
    -- Country Code (corresponds to CUST-ADDR-COUNTRY-CD)
    cust_addr_country_cd VARCHAR(3),
    
    -- ZIP Code (corresponds to CUST-ADDR-ZIP)
    cust_addr_zip VARCHAR(10),
    
    -- Phone Number 1 (corresponds to CUST-PHONE-NUM-1)
    cust_phone_num_1 VARCHAR(15),
    
    -- Phone Number 2 (corresponds to CUST-PHONE-NUM-2)
    cust_phone_num_2 VARCHAR(15),
    
    -- Social Security Number (corresponds to CUST-SSN)
    cust_ssn VARCHAR(9),
    
    -- Government Issued ID (corresponds to CUST-GOVT-ISSUED-ID)
    cust_govt_issued_id VARCHAR(20),
    
    -- Date of Birth (corresponds to CUST-DOB-YYYY-MM-DD)
    cust_dob_yyyy_mm_dd DATE,
    
    -- FICO Credit Score (corresponds to CUST-FICO-CREDIT-SCORE)
    cust_fico_credit_score INTEGER,
    
    -- Audit timestamps (not in original COBOL, added for modernization)
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Primary Key Constraint
    CONSTRAINT pk_customer PRIMARY KEY (cust_id),
    
    -- Check Constraint: FICO score range
    CONSTRAINT chk_fico_score CHECK (cust_fico_credit_score IS NULL OR 
                                     (cust_fico_credit_score >= 300 AND cust_fico_credit_score <= 850))
);

-- Create indexes for efficient querying
CREATE INDEX idx_customer_last_name ON customer(cust_last_name);
CREATE INDEX idx_customer_ssn ON customer(cust_ssn);
CREATE INDEX idx_customer_state ON customer(cust_addr_state_cd);

-- Add comments for documentation
COMMENT ON TABLE customer IS 'Customer table - corresponds to COBOL CUSTOMER VSAM file';
COMMENT ON COLUMN customer.cust_id IS 'Customer ID - Primary Key (max 9 characters)';
COMMENT ON COLUMN customer.cust_first_name IS 'Customer First Name (max 25 characters)';
COMMENT ON COLUMN customer.cust_middle_name IS 'Customer Middle Name (max 25 characters)';
COMMENT ON COLUMN customer.cust_last_name IS 'Customer Last Name (max 25 characters)';
COMMENT ON COLUMN customer.cust_ssn IS 'Social Security Number (9 digits)';
COMMENT ON COLUMN customer.cust_fico_credit_score IS 'FICO Credit Score (300-850)';

-- Create trigger to automatically update updated_at on row updates
CREATE TRIGGER trg_customer_updated_at
    BEFORE UPDATE ON customer
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TRIGGER trg_customer_updated_at ON customer IS 'Trigger to automatically update updated_at timestamp';
