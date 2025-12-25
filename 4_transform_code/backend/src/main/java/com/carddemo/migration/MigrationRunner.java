package com.carddemo.migration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Migration Runner
 * 
 * Command-line tool to execute data migration from VSAM to PostgreSQL
 * Enable with: --spring.profiles.active=migration
 * 
 * Usage:
 * java -jar backend.jar --spring.profiles.active=migration \
 *   --migration.data.path=/path/to/data \
 *   --migration.tables=users,customers,accounts,cards
 * 
 * Requirements: 9.1, 9.3
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "migration.enabled", havingValue = "true")
@RequiredArgsConstructor
public class MigrationRunner implements CommandLineRunner {
    
    private final DataMigrationService migrationService;
    private final MigrationValidator validator;
    
    @Override
    public void run(String... args) throws Exception {
        log.info("=".repeat(80));
        log.info("Starting VSAM to PostgreSQL Data Migration");
        log.info("=".repeat(80));
        
        String dataPath = System.getProperty("migration.data.path", "app/data/ASCII");
        String tables = System.getProperty("migration.tables", "all");
        
        log.info("Data path: {}", dataPath);
        log.info("Tables to migrate: {}", tables);
        
        boolean migrateAll = "all".equalsIgnoreCase(tables);
        
        try {
            // Migrate users
            if (migrateAll || tables.contains("users")) {
                log.info("\n" + "-".repeat(80));
                log.info("Migrating User Security Data");
                log.info("-".repeat(80));
                Path userFile = Paths.get(dataPath, "usrsec.txt");
                if (userFile.toFile().exists()) {
                    MigrationResult result = migrationService.migrateUserSecurity(userFile);
                    logResult(result);
                } else {
                    log.warn("User security file not found: {}", userFile);
                }
            }
            
            // Migrate customers
            if (migrateAll || tables.contains("customers")) {
                log.info("\n" + "-".repeat(80));
                log.info("Migrating Customer Data");
                log.info("-".repeat(80));
                Path custFile = Paths.get(dataPath, "custdata.txt");
                if (custFile.toFile().exists()) {
                    MigrationResult result = migrationService.migrateCustomers(custFile);
                    logResult(result);
                    
                    // Validate
                    validator.validateCustomerMigration(custFile);
                } else {
                    log.warn("Customer file not found: {}", custFile);
                }
            }
            
            // Migrate accounts
            if (migrateAll || tables.contains("accounts")) {
                log.info("\n" + "-".repeat(80));
                log.info("Migrating Account Data");
                log.info("-".repeat(80));
                Path acctFile = Paths.get(dataPath, "acctdata.txt");
                if (acctFile.toFile().exists()) {
                    MigrationResult result = migrationService.migrateAccounts(acctFile);
                    logResult(result);
                    
                    // Validate
                    validator.validateAccountMigration(acctFile);
                } else {
                    log.warn("Account file not found: {}", acctFile);
                }
            }
            
            // Migrate cards
            if (migrateAll || tables.contains("cards")) {
                log.info("\n" + "-".repeat(80));
                log.info("Migrating Card Data");
                log.info("-".repeat(80));
                Path cardFile = Paths.get(dataPath, "carddata.txt");
                if (cardFile.toFile().exists()) {
                    MigrationResult result = migrationService.migrateCards(cardFile);
                    logResult(result);
                    
                    // Validate
                    validator.validateCardMigration(cardFile);
                } else {
                    log.warn("Card file not found: {}", cardFile);
                }
            }
            
            log.info("\n" + "=".repeat(80));
            log.info("Migration Completed Successfully");
            log.info("=".repeat(80));
            
        } catch (Exception e) {
            log.error("\n" + "=".repeat(80));
            log.error("Migration Failed: {}", e.getMessage(), e);
            log.error("=".repeat(80));
            throw e;
        }
    }
    
    private void logResult(MigrationResult result) {
        log.info("Migration: {}", result.getMigrationName());
        log.info("Total Records: {}", result.getTotalRecords());
        log.info("Success: {}", result.getSuccessCount());
        log.info("Failed: {}", result.getFailureCount());
        log.info("Success Rate: {:.2f}%", result.getSuccessRate());
        
        if (!result.isSuccessful()) {
            log.warn("Migration completed with {} failures", result.getFailureCount());
        }
    }
}
