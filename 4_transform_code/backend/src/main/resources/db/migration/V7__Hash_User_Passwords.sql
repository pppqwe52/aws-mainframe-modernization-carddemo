-- =====================================================================
-- CardDemo Modernization - Hash User Passwords with BCrypt
-- =====================================================================
-- Description: Updates plain text passwords to BCrypt hashed passwords
-- Requirements: 1.4, 4.3
-- Date: 2025-12-25
-- =====================================================================

-- Update passwords to BCrypt hashed values
-- BCrypt strength: 12
-- Plain text password: PASSWORD
-- BCrypt hash: Generated using BCryptPasswordEncoder(12)
-- Note: Each time this hash is generated, it will be different due to random salt
-- But all will validate correctly against the password "PASSWORD"

-- Generate a new hash for PASSWORD
-- You can generate this using: curl "http://localhost:8080/api/v1/test/hash/PASSWORD"
-- Or using: new BCryptPasswordEncoder(12).encode("PASSWORD")

-- Update Administrator Test Account (ADMIN001)
UPDATE user_security
SET sec_usr_pwd = '$2a$12$qwc5RjniqAYd8t9BEUy2au.J9QbYbzPg9cy4QHkU6IHJbfJvx.cVq',
    updated_at = CURRENT_TIMESTAMP
WHERE sec_usr_id = 'ADMIN001';

-- Update Regular User Test Account (USER0001)
UPDATE user_security
SET sec_usr_pwd = '$2a$12$qwc5RjniqAYd8t9BEUy2au.J9QbYbzPg9cy4QHkU6IHJbfJvx.cVq',
    updated_at = CURRENT_TIMESTAMP
WHERE sec_usr_id = 'USER0001';

-- Update Additional Admin User (ADMIN002)
UPDATE user_security
SET sec_usr_pwd = '$2a$12$qwc5RjniqAYd8t9BEUy2au.J9QbYbzPg9cy4QHkU6IHJbfJvx.cVq',
    updated_at = CURRENT_TIMESTAMP
WHERE sec_usr_id = 'ADMIN002';

-- Update Additional Regular Users (USER0002)
UPDATE user_security
SET sec_usr_pwd = '$2a$12$qwc5RjniqAYd8t9BEUy2au.J9QbYbzPg9cy4QHkU6IHJbfJvx.cVq',
    updated_at = CURRENT_TIMESTAMP
WHERE sec_usr_id = 'USER0002';

-- Update Additional Regular Users (USER0003)
UPDATE user_security
SET sec_usr_pwd = '$2a$12$qwc5RjniqAYd8t9BEUy2au.J9QbYbzPg9cy4QHkU6IHJbfJvx.cVq',
    updated_at = CURRENT_TIMESTAMP
WHERE sec_usr_id = 'USER0003';

-- Verify password updates
-- All passwords should now be BCrypt hashed with strength 12
-- Test Accounts Summary (after hashing):
-- ----------------------
-- ADMIN001 / PASSWORD (hashed) - Primary Administrator Account
-- ADMIN002 / PASSWORD (hashed) - Secondary Administrator Account
-- USER0001 / PASSWORD (hashed) - Primary Regular User Account
-- USER0002 / PASSWORD (hashed) - Secondary Regular User Account
-- USER0003 / PASSWORD (hashed) - Tertiary Regular User Account
--
-- BCrypt Hash: $2a$12$qwc5RjniqAYd8t9BEUy2au.J9QbYbzPg9cy4QHkU6IHJbfJvx.cVq
-- Plain Text: PASSWORD
-- Strength: 12

COMMENT ON TABLE user_security IS 'User security table - passwords are BCrypt hashed with strength 12';
