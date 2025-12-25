package com.carddemo.migration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Password Migration Helper
 * 
 * Utility class to detect and handle legacy password formats
 * during the migration from COBOL to modern system
 * 
 * Requirements: 9.4
 */
@Slf4j
@Component
public class PasswordMigrationHelper {
    
    /**
     * Check if a password is in legacy format
     * 
     * Legacy passwords from COBOL are:
     * - Plain text (not hashed)
     * - Maximum 8 characters (PIC X(8))
     * - Do not start with BCrypt prefix ($2a$, $2b$, $2y$)
     * 
     * @param password Password to check
     * @return true if password is in legacy format
     */
    public boolean isLegacyPassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        
        // BCrypt hashes always start with $2a$, $2b$, or $2y$ and are 60 characters
        if (password.startsWith("$2a$") || 
            password.startsWith("$2b$") || 
            password.startsWith("$2y$")) {
            return false;
        }
        
        // Legacy passwords are typically 8 characters or less (COBOL PIC X(8))
        // and contain only printable ASCII characters
        return password.length() <= 8 && password.matches("^[\\x20-\\x7E]+$");
    }
    
    /**
     * Validate legacy password format
     * 
     * Ensures the password meets COBOL format requirements:
     * - Not empty
     * - Maximum 8 characters
     * - Contains only printable ASCII characters
     * 
     * @param password Password to validate
     * @return true if password is valid legacy format
     */
    public boolean isValidLegacyFormat(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        
        if (password.length() > 8) {
            return false;
        }
        
        // Check for printable ASCII characters only
        return password.matches("^[\\x20-\\x7E]+$");
    }
    
    /**
     * Get password format description
     * 
     * @param password Password to analyze
     * @return Human-readable description of password format
     */
    public String getPasswordFormat(String password) {
        if (password == null || password.isEmpty()) {
            return "EMPTY";
        }
        
        if (password.startsWith("$2a$")) {
            return "BCRYPT_2A";
        } else if (password.startsWith("$2b$")) {
            return "BCRYPT_2B";
        } else if (password.startsWith("$2y$")) {
            return "BCRYPT_2Y";
        } else if (isValidLegacyFormat(password)) {
            return "LEGACY_PLAINTEXT";
        } else {
            return "UNKNOWN";
        }
    }
    
    /**
     * Log password migration event
     * 
     * @param userId User ID
     * @param oldFormat Old password format
     * @param newFormat New password format
     */
    public void logPasswordMigration(String userId, String oldFormat, String newFormat) {
        log.info("Password migrated for userId={}: {} -> {}", userId, oldFormat, newFormat);
    }
}
