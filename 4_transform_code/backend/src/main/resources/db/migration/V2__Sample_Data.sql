-- =====================================================================
-- CardDemo Modernization - Sample Test Data
-- =====================================================================
-- Description: Inserts test user accounts for development and testing
-- Requirements: 5.4
-- Date: 2025-12-14
-- =====================================================================

-- Insert Administrator Test Account
-- User ID: ADMIN001
-- Password: PASSWORD
-- Type: Admin (A)
INSERT INTO user_security (
    sec_usr_id,
    sec_usr_pwd,
    sec_usr_fname,
    sec_usr_lname,
    sec_usr_type,
    created_at,
    updated_at
) VALUES (
    'ADMIN001',
    'PASSWORD',
    'Administrator',
    'User',
    'A',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Insert Regular User Test Account
-- User ID: USER0001
-- Password: PASSWORD
-- Type: User (U)
INSERT INTO user_security (
    sec_usr_id,
    sec_usr_pwd,
    sec_usr_fname,
    sec_usr_lname,
    sec_usr_type,
    created_at,
    updated_at
) VALUES (
    'USER0001',
    'PASSWORD',
    'Regular',
    'User',
    'U',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Insert Additional Test Users for comprehensive testing
-- Additional Admin User
INSERT INTO user_security (
    sec_usr_id,
    sec_usr_pwd,
    sec_usr_fname,
    sec_usr_lname,
    sec_usr_type,
    created_at,
    updated_at
) VALUES (
    'ADMIN002',
    'PASSWORD',
    'Secondary',
    'Admin',
    'A',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Additional Regular Users
INSERT INTO user_security (
    sec_usr_id,
    sec_usr_pwd,
    sec_usr_fname,
    sec_usr_lname,
    sec_usr_type,
    created_at,
    updated_at
) VALUES (
    'USER0002',
    'PASSWORD',
    'Test',
    'User',
    'U',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO user_security (
    sec_usr_id,
    sec_usr_pwd,
    sec_usr_fname,
    sec_usr_lname,
    sec_usr_type,
    created_at,
    updated_at
) VALUES (
    'USER0003',
    'PASSWORD',
    'Demo',
    'User',
    'U',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Verify data insertion
-- This comment serves as documentation for the expected test accounts:
-- 
-- Test Accounts Summary:
-- ----------------------
-- ADMIN001 / PASSWORD - Primary Administrator Account
-- ADMIN002 / PASSWORD - Secondary Administrator Account
-- USER0001 / PASSWORD - Primary Regular User Account
-- USER0002 / PASSWORD - Secondary Regular User Account
-- USER0003 / PASSWORD - Tertiary Regular User Account
--
-- Note: In production, passwords should be properly hashed using BCrypt
-- or similar secure hashing algorithms. These plain text passwords are
-- for development and testing purposes only.
