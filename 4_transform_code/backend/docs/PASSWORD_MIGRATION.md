# Password Migration Guide

## Overview

This guide describes the password migration strategy for transitioning from legacy COBOL plaintext passwords to modern BCrypt hashed passwords.

**Requirement:** 9.4 - Legacy passwords are re-hashed on first successful login

## Background

### Legacy System (COBOL)

In the original COBOL CardDemo application:
- Passwords are stored in plaintext
- Maximum length: 8 characters (PIC X(8))
- Stored in USRSEC VSAM file
- No encryption or hashing

**Example from CSUSR01Y.cpy:**
```cobol
05 SEC-USR-PWD                PIC X(08).
```

### Modern System (Spring Boot)

In the modernized application:
- Passwords are hashed using BCrypt
- Hash length: 60 characters
- Strength factor: 12 (configurable)
- Stored in `user_security` PostgreSQL table

**Example:**
```
Original: PASS1234
BCrypt:   $2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIpSVkrS6i
```

## Migration Strategy

### Phase 1: Data Migration

When migrating user data from VSAM to PostgreSQL:

1. **Preserve Legacy Passwords** - Legacy passwords are migrated as-is (plaintext)
2. **No Pre-hashing** - Passwords are NOT hashed during initial migration
3. **Reason** - We don't know which passwords are still active/valid

**Migration Code:**
```java
// In DataMigrationService.parseUserSecurityRecord()
UserSecurity user = UserSecurity.builder()
    .secUsrId(parser.parseAlphanumeric(userId, 8))
    .secUsrPwd(parser.parseAlphanumeric(password, 8)) // Legacy format preserved
    .secUsrType(UserSecurity.UserType.valueOf(userType))
    .build();
```

### Phase 2: Runtime Re-hashing

When a user logs in for the first time after migration:

1. **Detect Legacy Format** - Check if password is plaintext (not BCrypt)
2. **Verify Password** - Compare plaintext password with stored value
3. **Re-hash Password** - Hash the password using BCrypt
4. **Update Database** - Store the new BCrypt hash
5. **Continue Login** - Complete authentication normally

**Authentication Flow:**

```
┌─────────────────────────────────────────────────────────────┐
│ User Login Request                                          │
│ userId: USER001, password: PASS1234                         │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│ 1. Retrieve User from Database                              │
│    secUsrId: USER001                                        │
│    secUsrPwd: PASS1234 (legacy plaintext)                   │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│ 2. Detect Password Format                                   │
│    Is BCrypt? NO (doesn't start with $2a$/$2b$/$2y$)        │
│    Is Legacy? YES (8 chars, printable ASCII)                │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│ 3. Verify Password (Plaintext Comparison)                   │
│    Input: PASS1234                                          │
│    Stored: PASS1234                                         │
│    Match? YES                                               │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│ 4. Re-hash Password with BCrypt                             │
│    Input: PASS1234                                          │
│    Output: $2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/...   │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│ 5. Update Database                                          │
│    UPDATE user_security                                     │
│    SET sec_usr_pwd = '$2a$12$LQv3c1yqBWVHxkd0...'           │
│    WHERE sec_usr_id = 'USER001'                             │
└────────────────────┬────────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│ 6. Generate JWT Token & Complete Login                      │
│    Token: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...          │
└─────────────────────────────────────────────────────────────┘
```

## Implementation Details

### Password Format Detection

The system detects password format using these rules:

**BCrypt Format:**
- Starts with `$2a$`, `$2b$`, or `$2y$`
- Length: 60 characters
- Example: `$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIpSVkrS6i`

**Legacy Format:**
- Does NOT start with BCrypt prefix
- Length: 1-8 characters
- Contains only printable ASCII (0x20-0x7E)
- Example: `PASS1234`

**Code Example:**
```java
// In AuthService.signin()
boolean isLegacyPassword = false;

if (user.getSecUsrPwd().startsWith("$2a$") || 
    user.getSecUsrPwd().startsWith("$2b$") || 
    user.getSecUsrPwd().startsWith("$2y$")) {
    // Modern BCrypt password
    passwordValid = passwordEncoder.matches(request.getPassword(), user.getSecUsrPwd());
} else {
    // Legacy plaintext password
    isLegacyPassword = true;
    passwordValid = request.getPassword().equals(user.getSecUsrPwd());
}
```

### Re-hashing Process

When a legacy password is detected and verified:

```java
if (isLegacyPassword && passwordValid) {
    // Re-hash the password using BCrypt
    String newHashedPassword = passwordEncoder.encode(request.getPassword());
    
    // Update the user record
    user.setSecUsrPwd(newHashedPassword);
    userSecurityRepository.save(user);
    
    log.info("Legacy password re-hashed successfully for userId={}", user.getSecUsrId());
}
```

### Security Considerations

1. **Transactional Safety** - Password update is part of the login transaction
2. **Atomic Operation** - Either the entire login succeeds (including re-hash) or fails
3. **No Plaintext Logging** - Passwords are never logged in plaintext
4. **Audit Trail** - Password migrations are logged (without password values)

## Testing

### Test Scenarios

**Scenario 1: First Login with Legacy Password**
```
Given: User has legacy password "PASS1234" in database
When: User logs in with password "PASS1234"
Then: Login succeeds
And: Password is re-hashed to BCrypt format
And: Database is updated with BCrypt hash
```

**Scenario 2: Second Login After Migration**
```
Given: User's password was re-hashed to BCrypt
When: User logs in with password "PASS1234"
Then: Login succeeds using BCrypt verification
And: No re-hashing occurs
```

**Scenario 3: Invalid Legacy Password**
```
Given: User has legacy password "PASS1234" in database
When: User logs in with password "WRONG"
Then: Login fails
And: No re-hashing occurs
```

**Scenario 4: Already Migrated Password**
```
Given: User has BCrypt password in database
When: User logs in with correct password
Then: Login succeeds using BCrypt verification
And: No re-hashing occurs
```

### Manual Testing

1. **Prepare Test Data:**
```sql
-- Insert user with legacy password
INSERT INTO user_security (sec_usr_id, sec_usr_fname, sec_usr_lname, sec_usr_pwd, sec_usr_type)
VALUES ('TEST001', 'Test', 'User', 'PASS1234', 'U');
```

2. **Test First Login:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/signin \
  -H "Content-Type: application/json" \
  -d '{"userId":"TEST001","password":"PASS1234"}'
```

3. **Verify Password Was Re-hashed:**
```sql
SELECT sec_usr_id, sec_usr_pwd 
FROM user_security 
WHERE sec_usr_id = 'TEST001';

-- Should show BCrypt hash starting with $2a$
```

4. **Test Second Login:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/signin \
  -H "Content-Type: application/json" \
  -d '{"userId":"TEST001","password":"PASS1234"}'
```

## Monitoring

### Log Messages

**Legacy Password Detected:**
```
INFO  c.c.service.AuthService - Legacy password detected for userId=USER001, will re-hash
```

**Re-hashing Successful:**
```
INFO  c.c.service.AuthService - Legacy password re-hashed successfully for userId=USER001
```

**Login Successful:**
```
INFO  c.c.service.AuthService - User signin successful: userId=USER001, userType=U
```

### Metrics to Track

1. **Total Users with Legacy Passwords** - Count before migration starts
2. **Users Re-hashed** - Count of successful re-hashing operations
3. **Migration Progress** - Percentage of users migrated
4. **Failed Logins** - Track if migration causes authentication issues

### SQL Queries

**Count Legacy Passwords:**
```sql
SELECT COUNT(*) as legacy_count
FROM user_security
WHERE sec_usr_pwd NOT LIKE '$2a$%'
  AND sec_usr_pwd NOT LIKE '$2b$%'
  AND sec_usr_pwd NOT LIKE '$2y$%';
```

**Count BCrypt Passwords:**
```sql
SELECT COUNT(*) as bcrypt_count
FROM user_security
WHERE sec_usr_pwd LIKE '$2a$%'
   OR sec_usr_pwd LIKE '$2b$%'
   OR sec_usr_pwd LIKE '$2y$%';
```

**Migration Progress:**
```sql
SELECT 
    COUNT(*) as total_users,
    SUM(CASE WHEN sec_usr_pwd LIKE '$2%' THEN 1 ELSE 0 END) as migrated,
    ROUND(100.0 * SUM(CASE WHEN sec_usr_pwd LIKE '$2%' THEN 1 ELSE 0 END) / COUNT(*), 2) as progress_pct
FROM user_security;
```

## Rollback Plan

If issues occur during password migration:

### Option 1: Restore from Backup

```sql
-- Restore user_security table from backup
RESTORE TABLE user_security FROM BACKUP 'pre_migration_backup';
```

### Option 2: Disable Auto-Migration

Temporarily disable automatic re-hashing by modifying `AuthService`:

```java
// Comment out re-hashing logic
// if (isLegacyPassword) {
//     String newHashedPassword = passwordEncoder.encode(request.getPassword());
//     user.setSecUsrPwd(newHashedPassword);
//     userSecurityRepository.save(user);
// }
```

### Option 3: Manual Re-migration

Re-run the data migration with corrected logic:

```bash
./scripts/run-migration.sh /path/to/data users
```

## Best Practices

1. **Backup First** - Always backup `user_security` table before migration
2. **Test in Staging** - Verify migration works in non-production environment
3. **Monitor Logs** - Watch for re-hashing events and errors
4. **Gradual Rollout** - Consider migrating users in batches
5. **User Communication** - Inform users about potential first-login delays
6. **Password Reset** - Provide password reset option for users with issues

## FAQ

**Q: What happens if a user never logs in after migration?**
A: Their password remains in legacy format until they log in. This is safe because the system handles both formats.

**Q: Can users change their password before first login?**
A: Password change functionality should also include re-hashing logic for legacy passwords.

**Q: What if the re-hashing fails?**
A: The transaction rolls back, login fails, and the user can retry. The legacy password remains unchanged.

**Q: How long does re-hashing take?**
A: BCrypt with strength 12 takes approximately 200-300ms. Users may notice a slight delay on first login.

**Q: Can we pre-hash all passwords during migration?**
A: Not recommended. We don't know which passwords are still valid, and users may have forgotten them.

## Related Documentation

- [Data Migration Guide](./DATA_MIGRATION_GUIDE.md)
- [Security Configuration](../src/main/java/com/carddemo/config/SecurityConfig.java)
- [Authentication Service](../src/main/java/com/carddemo/service/AuthService.java)
