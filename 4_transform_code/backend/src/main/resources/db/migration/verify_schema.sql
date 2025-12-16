-- =====================================================================
-- Schema Verification Script
-- =====================================================================
-- Description: SQL queries to verify the database schema after migrations
-- Usage: Run these queries manually to verify the migration results
-- =====================================================================

-- 1. Check if user_security table exists
SELECT 
    table_name,
    table_type
FROM information_schema.tables 
WHERE table_schema = 'public' 
AND table_name = 'user_security';

-- Expected: 1 row with table_name = 'user_security', table_type = 'BASE TABLE'

-- 2. Verify all columns exist with correct data types
SELECT 
    column_name,
    data_type,
    character_maximum_length,
    is_nullable,
    column_default
FROM information_schema.columns
WHERE table_name = 'user_security'
ORDER BY ordinal_position;

-- Expected columns:
-- sec_usr_id       | character varying | 8  | NO  | NULL
-- sec_usr_pwd      | character varying | 8  | NO  | NULL
-- sec_usr_fname    | character varying | 20 | YES | NULL
-- sec_usr_lname    | character varying | 20 | YES | NULL
-- sec_usr_type     | character         | 1  | NO  | NULL
-- created_at       | timestamp         | -  | NO  | CURRENT_TIMESTAMP
-- updated_at       | timestamp         | -  | NO  | CURRENT_TIMESTAMP

-- 3. Verify primary key constraint
SELECT 
    tc.constraint_name,
    tc.constraint_type,
    kcu.column_name
FROM information_schema.table_constraints tc
JOIN information_schema.key_column_usage kcu 
    ON tc.constraint_name = kcu.constraint_name
WHERE tc.table_name = 'user_security'
AND tc.constraint_type = 'PRIMARY KEY';

-- Expected: pk_user_security on sec_usr_id

-- 4. Verify check constraint on user type
SELECT 
    constraint_name,
    check_clause
FROM information_schema.check_constraints
WHERE constraint_name LIKE '%user_security%';

-- Expected: chk_user_type with clause checking sec_usr_type IN ('A', 'U')

-- 5. Verify index on sec_usr_type
SELECT 
    indexname,
    indexdef
FROM pg_indexes
WHERE tablename = 'user_security'
ORDER BY indexname;

-- Expected: 
-- idx_user_security_type | CREATE INDEX idx_user_security_type ON public.user_security USING btree (sec_usr_type)
-- pk_user_security       | CREATE UNIQUE INDEX pk_user_security ON public.user_security USING btree (sec_usr_id)

-- 6. Verify trigger exists for auto-updating updated_at
SELECT 
    trigger_name,
    event_manipulation,
    event_object_table,
    action_statement
FROM information_schema.triggers
WHERE event_object_table = 'user_security';

-- Expected: trg_user_security_updated_at on BEFORE UPDATE

-- 7. Verify test data was inserted
SELECT 
    sec_usr_id,
    sec_usr_fname,
    sec_usr_lname,
    sec_usr_type,
    created_at,
    updated_at
FROM user_security
ORDER BY sec_usr_type, sec_usr_id;

-- Expected 5 rows:
-- ADMIN001 | Administrator | User | A
-- ADMIN002 | Secondary     | Admin | A
-- USER0001 | Regular       | User | U
-- USER0002 | Test          | User | U
-- USER0003 | Demo          | User | U

-- 8. Verify data integrity - count by user type
SELECT 
    sec_usr_type,
    COUNT(*) as user_count
FROM user_security
GROUP BY sec_usr_type
ORDER BY sec_usr_type;

-- Expected:
-- A | 2
-- U | 3

-- 9. Test the updated_at trigger
-- This will update a record and verify the trigger works
DO $$
DECLARE
    old_updated_at TIMESTAMP;
    new_updated_at TIMESTAMP;
BEGIN
    -- Get current updated_at
    SELECT updated_at INTO old_updated_at
    FROM user_security
    WHERE sec_usr_id = 'USER0001';
    
    -- Wait a moment
    PERFORM pg_sleep(1);
    
    -- Update the record
    UPDATE user_security
    SET sec_usr_fname = 'Updated'
    WHERE sec_usr_id = 'USER0001';
    
    -- Get new updated_at
    SELECT updated_at INTO new_updated_at
    FROM user_security
    WHERE sec_usr_id = 'USER0001';
    
    -- Verify trigger worked
    IF new_updated_at > old_updated_at THEN
        RAISE NOTICE 'SUCCESS: Trigger updated the updated_at timestamp';
    ELSE
        RAISE EXCEPTION 'FAILURE: Trigger did not update the updated_at timestamp';
    END IF;
    
    -- Rollback the test update
    ROLLBACK;
END $$;

-- 10. Verify Flyway schema history
SELECT 
    installed_rank,
    version,
    description,
    type,
    script,
    success,
    execution_time
FROM flyway_schema_history
ORDER BY installed_rank;

-- Expected 2 rows:
-- 1 | 1 | Initial Schema | SQL | V1__Initial_Schema.sql | true | <time>
-- 2 | 2 | Sample Data    | SQL | V2__Sample_Data.sql    | true | <time>

-- =====================================================================
-- All checks passed? Schema is correctly migrated!
-- =====================================================================
