-- =====================================================================
-- CardDemo Modernization - Card Table
-- =====================================================================
-- Description: Creates the card table corresponding to the 
--              COBOL CARD VSAM file and CVCRD01Y.cpy Copybook
-- Requirements: 9.1, 9.2, 9.5
-- Date: 2025-12-25
-- =====================================================================

-- Create card table
-- Corresponds to COBOL CARD VSAM file structure
CREATE TABLE card (
    -- Primary Key: Card Number (corresponds to CARD-NUM in CVCRD01Y.cpy)
    card_num VARCHAR(16) NOT NULL,
    
    -- Account ID (corresponds to CARD-ACCT-ID)
    card_acct_id VARCHAR(11) NOT NULL,
    
    -- Card CVV Code (corresponds to CARD-CVV-CD)
    card_cvv_cd VARCHAR(3),
    
    -- Card Embossed Name (corresponds to CARD-EMBOSSED-NAME)
    card_embossed_name VARCHAR(50),
    
    -- Card Expiry Date (corresponds to CARD-EXPIRY-DATE)
    card_expiry_date DATE,
    
    -- Card Active Status (corresponds to CARD-ACTIVE-STATUS)
    -- Y = Active, N = Inactive
    card_active_status VARCHAR(1) NOT NULL DEFAULT 'Y',
    
    -- Audit timestamps (not in original COBOL, added for modernization)
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Primary Key Constraint
    CONSTRAINT pk_card PRIMARY KEY (card_num),
    
    -- Foreign Key Constraint
    CONSTRAINT fk_card_account FOREIGN KEY (card_acct_id) 
        REFERENCES account(acct_id) ON DELETE RESTRICT,
    
    -- Check Constraints
    CONSTRAINT chk_card_status CHECK (card_active_status IN ('Y', 'N')),
    CONSTRAINT chk_card_num_length CHECK (LENGTH(card_num) = 16),
    CONSTRAINT chk_cvv_length CHECK (card_cvv_cd IS NULL OR LENGTH(card_cvv_cd) = 3)
);

-- Create indexes for efficient querying
-- Corresponds to VSAM Alternate Indexes (AIX)
CREATE INDEX idx_card_account ON card(card_acct_id);
CREATE INDEX idx_card_status ON card(card_active_status);
CREATE INDEX idx_card_expiry ON card(card_expiry_date);

-- Add comments for documentation
COMMENT ON TABLE card IS 'Card table - corresponds to COBOL CARD VSAM file';
COMMENT ON COLUMN card.card_num IS 'Card Number - Primary Key (16 digits)';
COMMENT ON COLUMN card.card_acct_id IS 'Account ID - Foreign Key to account table';
COMMENT ON COLUMN card.card_cvv_cd IS 'Card CVV Code (3 digits)';
COMMENT ON COLUMN card.card_embossed_name IS 'Name embossed on card (max 50 characters)';
COMMENT ON COLUMN card.card_expiry_date IS 'Card expiration date';
COMMENT ON COLUMN card.card_active_status IS 'Card Active Status: Y=Active, N=Inactive';

-- Create trigger to automatically update updated_at on row updates
CREATE TRIGGER trg_card_updated_at
    BEFORE UPDATE ON card
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

COMMENT ON TRIGGER trg_card_updated_at ON card IS 'Trigger to automatically update updated_at timestamp';
