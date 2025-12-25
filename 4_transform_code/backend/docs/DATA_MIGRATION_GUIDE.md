# Data Migration Guide

## Overview

This guide describes the process of migrating data from COBOL VSAM files to PostgreSQL database for the CardDemo application modernization project.

**Requirements:** 9.1, 9.2, 9.3, 9.5

## Architecture

The migration system consists of several components:

1. **CobolDataParser** - Parses COBOL data formats including COMP-3 packed decimal
2. **DataMigrationService** - Orchestrates the migration process
3. **MigrationValidator** - Validates migration integrity
4. **MigrationRunner** - Command-line tool to execute migrations

## Data Format Mapping

### COBOL to PostgreSQL Type Mapping

| COBOL Type | Example | PostgreSQL Type | Notes |
|------------|---------|-----------------|-------|
| PIC 9(n) | PIC 9(11) | VARCHAR or BIGINT | Numeric identifier |
| PIC X(n) | PIC X(50) | VARCHAR(n) | Alphanumeric |
| PIC S9(n)V99 | PIC S9(10)V99 | NUMERIC(12,2) | COMP-3 packed decimal |
| PIC X(10) date | YYYY-MM-DD | DATE | Date field |
| PIC X(26) timestamp | YYYY-MM-DD-HH.MM.SS.SSSSSS | TIMESTAMP | Timestamp field |

### COMP-3 Packed Decimal Conversion

COMP-3 (packed decimal) is a COBOL data type that stores decimal numbers efficiently. In ASCII export files, COMP-3 values are represented with special characters:

**Sign Indicators:**
- `{` = positive zero (0)
- `}` = negative zero (0)
- `A-I` = positive digits 1-9
- `J-R` = negative digits 1-9

**Example:**
```
COBOL: PIC S9(10)V99 COMP-3
Value: 00000001940{
Meaning: +1940.00 (positive, 2 decimal places)

Value: 00000001580}
Meaning: -1580.00 (negative, 2 decimal places)
```

The `CobolDataParser.parseSignedDecimal()` method handles this conversion automatically.

## Migration Process

### Step 1: Prepare Data Files

Ensure your VSAM data has been exported to ASCII format. The expected files are:

```
app/data/ASCII/
├── usrsec.txt      # User security data
├── custdata.txt    # Customer data
├── acctdata.txt    # Account data
├── carddata.txt    # Card data
└── dailytran.txt   # Transaction data (optional)
```

### Step 2: Run Database Migrations

First, ensure the database schema is up to date:

```bash
cd 4_transform_code/backend
./mvnw flyway:migrate
```

This will create:
- All entity tables (user_security, customer, account, card, transaction)
- Migration tracking tables (migration_log, migration_errors)

### Step 3: Execute Data Migration

Run the migration script:

```bash
cd 4_transform_code/backend
./scripts/run-migration.sh
```

Or with custom parameters:

```bash
# Migrate from custom path
./scripts/run-migration.sh /path/to/data

# Migrate specific tables only
./scripts/run-migration.sh /path/to/data users,customers

# Migrate all tables
./scripts/run-migration.sh /path/to/data all
```

### Step 4: Verify Migration

The migration process automatically validates:

1. **Record Count Validation** - Ensures source and target record counts match
2. **Data Integrity** - Logs any parsing or conversion errors
3. **Migration Log** - Tracks all migration operations in `migration_log` table

Check the migration results:

```sql
-- View migration summary
SELECT 
    migration_name,
    target_table,
    records_processed,
    records_success,
    records_failed,
    status,
    started_at,
    completed_at
FROM migration_log
ORDER BY started_at DESC;

-- View migration errors
SELECT 
    me.record_number,
    me.error_type,
    me.error_message,
    me.source_data
FROM migration_errors me
JOIN migration_log ml ON me.migration_log_id = ml.id
WHERE ml.target_table = 'customer'
ORDER BY me.record_number;
```

## Record Format Specifications

### User Security Record (80 bytes)

Based on `CSUSR01Y.cpy`:

| Field | Position | Length | Type | Description |
|-------|----------|--------|------|-------------|
| SEC-USR-ID | 0 | 8 | X | User ID |
| SEC-USR-FNAME | 8 | 20 | X | First name |
| SEC-USR-LNAME | 28 | 20 | X | Last name |
| SEC-USR-PWD | 48 | 8 | X | Password (legacy) |
| SEC-USR-TYPE | 56 | 1 | X | User type (A/U) |
| FILLER | 57 | 23 | X | Unused |

### Customer Record (500 bytes)

Based on `CVCUS01Y.cpy`:

| Field | Position | Length | Type | Description |
|-------|----------|--------|------|-------------|
| CUST-ID | 0 | 9 | 9 | Customer ID |
| CUST-FIRST-NAME | 9 | 25 | X | First name |
| CUST-MIDDLE-NAME | 34 | 25 | X | Middle name |
| CUST-LAST-NAME | 59 | 25 | X | Last name |
| CUST-ADDR-LINE-1 | 84 | 50 | X | Address line 1 |
| CUST-ADDR-LINE-2 | 134 | 50 | X | Address line 2 |
| CUST-ADDR-LINE-3 | 184 | 50 | X | Address line 3 |
| CUST-ADDR-STATE-CD | 234 | 2 | X | State code |
| CUST-ADDR-COUNTRY-CD | 236 | 3 | X | Country code |
| CUST-ADDR-ZIP | 239 | 10 | X | ZIP code |
| CUST-PHONE-NUM-1 | 249 | 15 | X | Phone 1 |
| CUST-PHONE-NUM-2 | 264 | 15 | X | Phone 2 |
| CUST-SSN | 279 | 9 | 9 | SSN |
| CUST-GOVT-ISSUED-ID | 288 | 20 | X | Government ID |
| CUST-DOB-YYYY-MM-DD | 308 | 10 | X | Date of birth |
| ... | ... | ... | ... | ... |
| CUST-FICO-CREDIT-SCORE | 329 | 3 | 9 | FICO score |

### Account Record (300 bytes)

Based on `CVACT01Y.cpy`:

| Field | Position | Length | Type | Description |
|-------|----------|--------|------|-------------|
| ACCT-ID | 0 | 11 | 9 | Account ID |
| ACCT-ACTIVE-STATUS | 11 | 1 | X | Status (Y/N) |
| ACCT-CURR-BAL | 12 | 13 | S9(10)V99 | Current balance (COMP-3) |
| ACCT-CREDIT-LIMIT | 25 | 13 | S9(10)V99 | Credit limit (COMP-3) |
| ACCT-CASH-CREDIT-LIMIT | 38 | 13 | S9(10)V99 | Cash limit (COMP-3) |
| ACCT-OPEN-DATE | 51 | 10 | X | Open date |
| ACCT-EXPIRATION-DATE | 61 | 10 | X | Expiration date |
| ACCT-REISSUE-DATE | 71 | 10 | X | Reissue date |
| ACCT-CURR-CYC-CREDIT | 81 | 13 | S9(10)V99 | Cycle credit (COMP-3) |
| ACCT-CURR-CYC-DEBIT | 94 | 13 | S9(10)V99 | Cycle debit (COMP-3) |
| ACCT-GROUP-ID | 117 | 10 | X | Group ID |

### Card Record (150 bytes)

Based on `CVACT02Y.cpy`:

| Field | Position | Length | Type | Description |
|-------|----------|--------|------|-------------|
| CARD-NUM | 0 | 16 | X | Card number |
| CARD-ACCT-ID | 16 | 11 | 9 | Account ID |
| CARD-CVV-CD | 27 | 3 | 9 | CVV code |
| CARD-EMBOSSED-NAME | 30 | 50 | X | Embossed name |
| CARD-EXPIRY-DATE | 80 | 10 | X | Expiry date |
| CARD-ACTIVE-STATUS | 90 | 1 | X | Status (Y/N) |

## Troubleshooting

### Common Issues

**Issue: Record count mismatch**
```
Expected: 100 records
Found: 95 records
Difference: 5 records
```

**Solution:** Check the `migration_errors` table for details:
```sql
SELECT * FROM migration_errors 
WHERE migration_log_id = (
    SELECT id FROM migration_log 
    WHERE target_table = 'customer' 
    ORDER BY started_at DESC LIMIT 1
);
```

**Issue: COMP-3 conversion errors**
```
Failed to parse signed decimal field: 00000001940X
```

**Solution:** The data may contain invalid COMP-3 characters. Check the source file encoding and ensure it's properly exported from VSAM.

**Issue: Date parsing errors**
```
Failed to parse date field: 2024-13-45
```

**Solution:** Invalid dates in source data. These records will be logged in `migration_errors` and skipped.

### Manual Verification Queries

```sql
-- Verify customer count
SELECT COUNT(*) FROM customer;

-- Verify account balances are reasonable
SELECT 
    acct_id,
    acct_curr_bal,
    acct_credit_limit
FROM account
WHERE acct_curr_bal < 0 OR acct_curr_bal > acct_credit_limit;

-- Verify card-account relationships
SELECT 
    c.card_num,
    c.card_acct_id,
    a.acct_id
FROM card c
LEFT JOIN account a ON c.card_acct_id = a.acct_id
WHERE a.acct_id IS NULL;

-- Verify user types
SELECT 
    sec_usr_type,
    COUNT(*) as count
FROM user_security
GROUP BY sec_usr_type;
```

## Legacy ID Compatibility

**Requirement 9.5:** The migration preserves legacy transaction ID formats to maintain compatibility with existing systems.

All ID fields are stored as VARCHAR to preserve:
- Leading zeros (e.g., "00000000001")
- Original formatting
- Compatibility with legacy systems

## Performance Considerations

- **Batch Size:** Records are processed in batches of 100 for optimal performance
- **Transaction Management:** Each batch is committed as a transaction
- **Error Handling:** Failed records don't block the entire migration
- **Indexing:** Indexes are created after migration for better performance

## Next Steps

After successful migration:

1. **Verify Data Integrity** - Run validation queries
2. **Update Passwords** - Legacy passwords will be re-hashed on first login (see Password Migration section)
3. **Test Application** - Verify the application works with migrated data
4. **Backup Database** - Create a backup of the migrated data

## Related Documentation

- [Password Migration Logic](./PASSWORD_MIGRATION.md)
- [COBOL Copybook Reference](../../app/cpy/)
- [Database Schema](../src/main/resources/db/migration/)
