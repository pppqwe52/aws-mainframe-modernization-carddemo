-- =====================================================================
-- CardDemo Modernization - Initial Database Schema
-- =====================================================================
-- Description: Creates the user_security table corresponding to the 
--              COBOL USRSEC VSAM file and CSUSR01Y.cpy Copybook
-- Requirements: 5.1, 5.2, 5.3
-- Date: 2025-12-14
-- =====================================================================

-- Create user_security table
-- Corresponds to COBOL USRSEC VSAM file structure
CREATE TABLE user_security (
    -- Primary Key: User ID (corresponds to SEC-USR-ID in CSUSR01Y.cpy)
    sec_usr_id VARCHAR(8) NOT NULL,
    
    -- User Password (corresponds to SEC-USR-PWD)
    -- Note: In modern system, password is BCrypt hashed (60 characters)
    -- Requirement: 1.4 - BCrypt password hashing with strength 12
    sec_usr_pwd VARCHAR(60) NOT NULL,
    
    -- User First Name (corresponds to SEC-USR-FNAME)
    sec_usr_fname VARCHAR(20),
    
    -- User Last Name (corresponds to SEC-USR-LNAME)
    sec_usr_lname VARCHAR(20),
    
    -- User Type: 'A' = Admin, 'U' = User (corresponds to SEC-USR-TYPE)
    sec_usr_type CHAR(1) NOT NULL,
    
    -- Audit timestamps (not in original COBOL, added for modernization)
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Primary Key Constraint
    CONSTRAINT pk_user_security PRIMARY KEY (sec_usr_id),
    
    -- Check Constraint: User type must be 'A' (Admin) or 'U' (User)
    CONSTRAINT chk_user_type CHECK (sec_usr_type IN ('A', 'U'))
);

-- Create index on user type for efficient filtering
-- Corresponds to VSAM Alternate Index (AIX) on SEC-USR-TYPE
CREATE INDEX idx_user_security_type ON user_security(sec_usr_type);

-- Add comments for documentation
COMMENT ON TABLE user_security IS 'User security table - corresponds to COBOL USRSEC VSAM file';
COMMENT ON COLUMN user_security.sec_usr_id IS 'User ID - Primary Key (max 8 characters)';
COMMENT ON COLUMN user_security.sec_usr_pwd IS 'User Password (BCrypt hashed, 60 characters)';
COMMENT ON COLUMN user_security.sec_usr_fname IS 'User First Name (max 20 characters)';
COMMENT ON COLUMN user_security.sec_usr_lname IS 'User Last Name (max 20 characters)';
COMMENT ON COLUMN user_security.sec_usr_type IS 'User Type: A=Admin, U=User';
COMMENT ON COLUMN user_security.created_at IS 'Record creation timestamp';
COMMENT ON COLUMN user_security.updated_at IS 'Record last update timestamp';

-- Create function to automatically update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create trigger to automatically update updated_at on row updates
CREATE TRIGGER trg_user_security_updated_at
    BEFORE UPDATE ON user_security
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

COMMENT ON FUNCTION update_updated_at_column() IS 'Automatically updates the updated_at timestamp on row modification';
COMMENT ON TRIGGER trg_user_security_updated_at ON user_security IS 'Trigger to automatically update updated_at timestamp';
