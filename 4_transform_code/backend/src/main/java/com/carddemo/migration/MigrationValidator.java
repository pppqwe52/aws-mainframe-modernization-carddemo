package com.carddemo.migration;

import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.CardRepository;
import com.carddemo.repository.CustomerRepository;
import com.carddemo.repository.UserSecurityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Migration Validator
 * 
 * Validates data migration integrity by comparing record counts
 * and verifying data consistency
 * 
 * Requirements: 9.3 - Migration preserves record counts
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MigrationValidator {
    
    private final UserSecurityRepository userSecurityRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;
    
    /**
     * Validate customer migration
     * Property 26: Migration preserves record counts
     */
    public void validateCustomerMigration(Path sourceFile) throws IOException {
        log.info("Validating customer migration...");
        
        long sourceCount = countRecords(sourceFile);
        long targetCount = customerRepository.count();
        
        log.info("Source records: {}", sourceCount);
        log.info("Target records: {}", targetCount);
        
        if (sourceCount == targetCount) {
            log.info("✓ Customer migration validation PASSED");
        } else {
            log.error("✗ Customer migration validation FAILED");
            log.error("  Expected: {} records", sourceCount);
            log.error("  Found: {} records", targetCount);
            log.error("  Difference: {} records", Math.abs(sourceCount - targetCount));
        }
    }
    
    /**
     * Validate account migration
     * Property 26: Migration preserves record counts
     */
    public void validateAccountMigration(Path sourceFile) throws IOException {
        log.info("Validating account migration...");
        
        long sourceCount = countRecords(sourceFile);
        long targetCount = accountRepository.count();
        
        log.info("Source records: {}", sourceCount);
        log.info("Target records: {}", targetCount);
        
        if (sourceCount == targetCount) {
            log.info("✓ Account migration validation PASSED");
        } else {
            log.error("✗ Account migration validation FAILED");
            log.error("  Expected: {} records", sourceCount);
            log.error("  Found: {} records", targetCount);
            log.error("  Difference: {} records", Math.abs(sourceCount - targetCount));
        }
    }
    
    /**
     * Validate card migration
     * Property 26: Migration preserves record counts
     */
    public void validateCardMigration(Path sourceFile) throws IOException {
        log.info("Validating card migration...");
        
        long sourceCount = countRecords(sourceFile);
        long targetCount = cardRepository.count();
        
        log.info("Source records: {}", sourceCount);
        log.info("Target records: {}", targetCount);
        
        if (sourceCount == targetCount) {
            log.info("✓ Card migration validation PASSED");
        } else {
            log.error("✗ Card migration validation FAILED");
            log.error("  Expected: {} records", sourceCount);
            log.error("  Found: {} records", targetCount);
            log.error("  Difference: {} records", Math.abs(sourceCount - targetCount));
        }
    }
    
    /**
     * Count records in source file
     */
    private long countRecords(Path file) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            return reader.lines().count();
        }
    }
}
