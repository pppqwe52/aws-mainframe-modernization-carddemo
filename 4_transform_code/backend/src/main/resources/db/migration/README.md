# Flyway Database Migrations

This directory contains Flyway migration scripts for the CardDemo modernization project.

## Migration Files

### V1__Initial_Schema.sql
**Purpose**: Creates the initial database schema for the user_security table

**Features**:
- Creates `user_security` table corresponding to COBOL USRSEC VSAM file
- Defines all columns matching CSUSR01Y.cpy Copybook structure
- Adds primary key constraint on `sec_usr_id`
- Adds check constraint for `sec_usr_type` (must be 'A' or 'U')
- Creates index on `sec_usr_type` for efficient filtering
- Implements automatic timestamp management with triggers
- Includes comprehensive table and column comments

**Requirements Validated**: 5.1, 5.2, 5.3

**Table Structure**:
```sql
user_security (
    sec_usr_id VARCHAR(8) PRIMARY KEY,
    sec_usr_pwd VARCHAR(8) NOT NULL,
    sec_usr_fname VARCHAR(20),
    sec_usr_lname VARCHAR(20),
    sec_usr_type CHAR(1) NOT NULL CHECK (sec_usr_type IN ('A', 'U')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
)
```

### V2__Sample_Data.sql
**Purpose**: Inserts test user accounts for development and testing

**Test Accounts**:
- `ADMIN001` / `PASSWORD` - Primary Administrator Account (Type: A)
- `ADMIN002` / `PASSWORD` - Secondary Administrator Account (Type: A)
- `USER0001` / `PASSWORD` - Primary Regular User Account (Type: U)
- `USER0002` / `PASSWORD` - Secondary Regular User Account (Type: U)
- `USER0003` / `PASSWORD` - Tertiary Regular User Account (Type: U)

**Requirements Validated**: 5.4

**Security Note**: These passwords are plain text for development/testing only. In production, passwords should be properly hashed using BCrypt or similar algorithms.

## Flyway Configuration

Flyway is configured in `application.yml`:

```yaml
spring:
  flyway:
    enabled: true
    baseline-on-migrate: true
    locations: classpath:db/migration
    validate-on-migrate: true
```

## Migration Naming Convention

Flyway migrations follow the pattern: `V{version}__{description}.sql`

- `V1__Initial_Schema.sql` - Version 1: Initial schema
- `V2__Sample_Data.sql` - Version 2: Sample data

## Running Migrations

Migrations run automatically when the Spring Boot application starts. You can also run them manually using Maven:

```bash
# Run migrations
mvn flyway:migrate

# Validate migrations
mvn flyway:validate

# Get migration info
mvn flyway:info

# Clean database (WARNING: Drops all objects)
mvn flyway:clean
```

## Database Requirements

- PostgreSQL 15 or higher
- Database name: `carddemo`
- Default credentials (development):
  - Username: `carddemo`
  - Password: `carddemo123`

## Verification

After migrations run successfully, you can verify the schema:

```sql
-- Check table exists
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'public' 
AND table_name = 'user_security';

-- Check columns
SELECT column_name, data_type, character_maximum_length, is_nullable
FROM information_schema.columns
WHERE table_name = 'user_security'
ORDER BY ordinal_position;

-- Check constraints
SELECT constraint_name, constraint_type
FROM information_schema.table_constraints
WHERE table_name = 'user_security';

-- Check indexes
SELECT indexname, indexdef
FROM pg_indexes
WHERE tablename = 'user_security';

-- Verify test data
SELECT sec_usr_id, sec_usr_fname, sec_usr_lname, sec_usr_type
FROM user_security
ORDER BY sec_usr_type, sec_usr_id;
```

## Troubleshooting

### Migration Failed
If a migration fails, Flyway will mark it as failed in the `flyway_schema_history` table. To fix:

1. Fix the SQL script
2. Run `mvn flyway:repair` to mark the failed migration as resolved
3. Run `mvn flyway:migrate` again

### Schema Out of Sync
If the schema is out of sync with migrations:

```bash
# Validate current state
mvn flyway:validate

# Repair schema history
mvn flyway:repair
```

### Clean Start (Development Only)
To start fresh in development:

```bash
# WARNING: This drops all database objects
mvn flyway:clean
mvn flyway:migrate
```

## COBOL to PostgreSQL Mapping

| COBOL Field | PostgreSQL Column | Type | Notes |
|-------------|------------------|------|-------|
| SEC-USR-ID | sec_usr_id | VARCHAR(8) | Primary Key |
| SEC-USR-PWD | sec_usr_pwd | VARCHAR(8) | Not Null |
| SEC-USR-FNAME | sec_usr_fname | VARCHAR(20) | Nullable |
| SEC-USR-LNAME | sec_usr_lname | VARCHAR(20) | Nullable |
| SEC-USR-TYPE | sec_usr_type | CHAR(1) | 'A' or 'U' |
| - | created_at | TIMESTAMP | Auto-generated |
| - | updated_at | TIMESTAMP | Auto-updated |

## References

- Design Document: `.kiro/specs/carddemo-modernization/design.md`
- Requirements Document: `.kiro/specs/carddemo-modernization/requirements.md`
- COBOL Copybook: `app/cpy/CSUSR01Y.cpy`
- Flyway Documentation: https://flywaydb.org/documentation/
