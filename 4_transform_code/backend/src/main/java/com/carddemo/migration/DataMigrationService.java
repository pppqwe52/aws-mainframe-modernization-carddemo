package com.carddemo.migration;

import com.carddemo.entity.*;
import com.carddemo.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Migration Service
 * 
 * Orchestrates migration of data from VSAM/ASCII files to PostgreSQL
 * Handles batch processing, error tracking, and validation
 * 
 * Requirements: 9.1, 9.3
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataMigrationService {
    
    private final CobolDataParser parser;
    private final MigrationLogRepository migrationLogRepository;
    private final MigrationErrorRepository migrationErrorRepository;
    private final UserSecurityRepository userSecurityRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    
    private static final int BATCH_SIZE = 100;
    
    /**
     * Migrate user security data from USRSEC file
     * 
     * File format (80 bytes):
     * - SEC-USR-ID: 8 bytes
     * - SEC-USR-FNAME: 20 bytes
     * - SEC-USR-LNAME: 20 bytes
     * - SEC-USR-PWD: 8 bytes (legacy format, will be re-hashed on first login)
     * - SEC-USR-TYPE: 1 byte
     * - FILLER: 23 bytes
     * 
     * Requirements: 9.1, 9.4
     */
    @Transactional
    public MigrationResult migrateUserSecurity(Path sourceFile) {
        String migrationName = "USER_SECURITY_" + LocalDateTime.now();
        MigrationLog log = createMigrationLog(migrationName, sourceFile.toString(), "user_security");
        
        List<UserSecurity> batch = new ArrayList<>();
        int recordNumber = 0;
        int successCount = 0;
        int failCount = 0;
        
        try (BufferedReader reader = Files.newBufferedReader(sourceFile)) {
            String line;
            
            while ((line = reader.readLine()) != null) {
                recordNumber++;
                
                try {
                    UserSecurity user = parseUserSecurityRecord(line);
                    batch.add(user);
                    
                    if (batch.size() >= BATCH_SIZE) {
                        successCount += saveBatch(batch, userSecurityRepository);
                        batch.clear();
                    }
                } catch (Exception e) {
                    failCount++;
                    logMigrationError(log.getId(), recordNumber, line, "PARSE_ERROR", e.getMessage());
                }
            }
            
            // Save remaining records
            if (!batch.isEmpty()) {
                successCount += saveBatch(batch, userSecurityRepository);
            }
            
            completeMigrationLog(log, recordNumber, successCount, failCount);
            
        } catch (IOException e) {
            failMigrationLog(log, "Failed to read source file: " + e.getMessage());
            throw new RuntimeException("Migration failed", e);
        }
        
        return new MigrationResult(migrationName, recordNumber, successCount, failCount);
    }
    
    /**
     * Migrate customer data from CUSTDATA file
     * 
     * File format (500 bytes) - see CVCUS01Y.cpy
     */
    @Transactional
    public MigrationResult migrateCustomers(Path sourceFile) {
        String migrationName = "CUSTOMER_" + LocalDateTime.now();
        MigrationLog log = createMigrationLog(migrationName, sourceFile.toString(), "customer");
        
        List<Customer> batch = new ArrayList<>();
        int recordNumber = 0;
        int successCount = 0;
        int failCount = 0;
        
        try (BufferedReader reader = Files.newBufferedReader(sourceFile)) {
            String line;
            
            while ((line = reader.readLine()) != null) {
                recordNumber++;
                
                try {
                    Customer customer = parseCustomerRecord(line);
                    batch.add(customer);
                    
                    if (batch.size() >= BATCH_SIZE) {
                        successCount += saveBatch(batch, customerRepository);
                        batch.clear();
                    }
                } catch (Exception e) {
                    failCount++;
                    logMigrationError(log.getId(), recordNumber, line, "PARSE_ERROR", e.getMessage());
                }
            }
            
            if (!batch.isEmpty()) {
                successCount += saveBatch(batch, customerRepository);
            }
            
            completeMigrationLog(log, recordNumber, successCount, failCount);
            
        } catch (IOException e) {
            failMigrationLog(log, "Failed to read source file: " + e.getMessage());
            throw new RuntimeException("Migration failed", e);
        }
        
        return new MigrationResult(migrationName, recordNumber, successCount, failCount);
    }
    
    /**
     * Migrate account data from ACCTDATA file
     * 
     * File format (300 bytes) - see CVACT01Y.cpy
     * Requirements: 9.2 - COMP-3 conversion for balance fields
     */
    @Transactional
    public MigrationResult migrateAccounts(Path sourceFile) {
        String migrationName = "ACCOUNT_" + LocalDateTime.now();
        MigrationLog log = createMigrationLog(migrationName, sourceFile.toString(), "account");
        
        List<Account> batch = new ArrayList<>();
        int recordNumber = 0;
        int successCount = 0;
        int failCount = 0;
        
        try (BufferedReader reader = Files.newBufferedReader(sourceFile)) {
            String line;
            
            while ((line = reader.readLine()) != null) {
                recordNumber++;
                
                try {
                    Account account = parseAccountRecord(line);
                    batch.add(account);
                    
                    if (batch.size() >= BATCH_SIZE) {
                        successCount += saveBatch(batch, accountRepository);
                        batch.clear();
                    }
                } catch (Exception e) {
                    failCount++;
                    logMigrationError(log.getId(), recordNumber, line, "PARSE_ERROR", e.getMessage());
                }
            }
            
            if (!batch.isEmpty()) {
                successCount += saveBatch(batch, accountRepository);
            }
            
            completeMigrationLog(log, recordNumber, successCount, failCount);
            
        } catch (IOException e) {
            failMigrationLog(log, "Failed to read source file: " + e.getMessage());
            throw new RuntimeException("Migration failed", e);
        }
        
        return new MigrationResult(migrationName, recordNumber, successCount, failCount);
    }
    
    /**
     * Migrate card data from CARDDATA file
     * 
     * File format (150 bytes) - see CVACT02Y.cpy
     */
    @Transactional
    public MigrationResult migrateCards(Path sourceFile) {
        String migrationName = "CARD_" + LocalDateTime.now();
        MigrationLog log = createMigrationLog(migrationName, sourceFile.toString(), "card");
        
        List<Card> batch = new ArrayList<>();
        int recordNumber = 0;
        int successCount = 0;
        int failCount = 0;
        
        try (BufferedReader reader = Files.newBufferedReader(sourceFile)) {
            String line;
            
            while ((line = reader.readLine()) != null) {
                recordNumber++;
                
                try {
                    Card card = parseCardRecord(line);
                    batch.add(card);
                    
                    if (batch.size() >= BATCH_SIZE) {
                        successCount += saveBatch(batch, cardRepository);
                        batch.clear();
                    }
                } catch (Exception e) {
                    failCount++;
                    logMigrationError(log.getId(), recordNumber, line, "PARSE_ERROR", e.getMessage());
                }
            }
            
            if (!batch.isEmpty()) {
                successCount += saveBatch(batch, cardRepository);
            }
            
            completeMigrationLog(log, recordNumber, successCount, failCount);
            
        } catch (IOException e) {
            failMigrationLog(log, "Failed to read source file: " + e.getMessage());
            throw new RuntimeException("Migration failed", e);
        }
        
        return new MigrationResult(migrationName, recordNumber, successCount, failCount);
    }
    
    /**
     * Parse user security record from fixed-width format
     */
    private UserSecurity parseUserSecurityRecord(String line) {
        int pos = 0;
        
        String userId = parser.extractField(line, pos, 8);
        pos += 8;
        
        String firstName = parser.extractField(line, pos, 20);
        pos += 20;
        
        String lastName = parser.extractField(line, pos, 20);
        pos += 20;
        
        String password = parser.extractField(line, pos, 8);
        pos += 8;
        
        String userType = parser.extractField(line, pos, 1);
        
        return UserSecurity.builder()
                .secUsrId(parser.parseAlphanumeric(userId, 8))
                .secUsrFname(parser.parseAlphanumeric(firstName, 20))
                .secUsrLname(parser.parseAlphanumeric(lastName, 20))
                .secUsrPwd(parser.parseAlphanumeric(password, 8)) // Legacy format, will be re-hashed
                .secUsrType(UserSecurity.UserType.valueOf(parser.parseAlphanumeric(userType, 1)))
                .build();
    }
    
    /**
     * Parse customer record from fixed-width format
     */
    private Customer parseCustomerRecord(String line) {
        int pos = 0;
        
        String custId = parser.extractField(line, pos, 9);
        pos += 9;
        
        String firstName = parser.extractField(line, pos, 25);
        pos += 25;
        
        String middleName = parser.extractField(line, pos, 25);
        pos += 25;
        
        String lastName = parser.extractField(line, pos, 25);
        pos += 25;
        
        String addrLine1 = parser.extractField(line, pos, 50);
        pos += 50;
        
        String addrLine2 = parser.extractField(line, pos, 50);
        pos += 50;
        
        String addrLine3 = parser.extractField(line, pos, 50);
        pos += 50;
        
        String stateCd = parser.extractField(line, pos, 2);
        pos += 2;
        
        String countryCd = parser.extractField(line, pos, 3);
        pos += 3;
        
        String zip = parser.extractField(line, pos, 10);
        pos += 10;
        
        String phone1 = parser.extractField(line, pos, 15);
        pos += 15;
        
        String phone2 = parser.extractField(line, pos, 15);
        pos += 15;
        
        String ssn = parser.extractField(line, pos, 9);
        pos += 9;
        
        String govtId = parser.extractField(line, pos, 20);
        pos += 20;
        
        String dob = parser.extractField(line, pos, 10);
        pos += 10;
        
        pos += 10; // Skip EFT account ID
        pos += 1;  // Skip primary card holder indicator
        
        String ficoScore = parser.extractField(line, pos, 3);
        
        return Customer.builder()
                .custId(parser.parseAlphanumeric(custId, 9))
                .custFirstName(parser.parseAlphanumeric(firstName, 25))
                .custMiddleName(parser.parseAlphanumeric(middleName, 25))
                .custLastName(parser.parseAlphanumeric(lastName, 25))
                .custAddrLine1(parser.parseAlphanumeric(addrLine1, 50))
                .custAddrLine2(parser.parseAlphanumeric(addrLine2, 50))
                .custAddrLine3(parser.parseAlphanumeric(addrLine3, 50))
                .custAddrStateCd(parser.parseAlphanumeric(stateCd, 2))
                .custAddrCountryCd(parser.parseAlphanumeric(countryCd, 3))
                .custAddrZip(parser.parseAlphanumeric(zip, 10))
                .custPhoneNum1(parser.parseAlphanumeric(phone1, 15))
                .custPhoneNum2(parser.parseAlphanumeric(phone2, 15))
                .custSsn(parser.parseAlphanumeric(ssn, 9))
                .custGovtIssuedId(parser.parseAlphanumeric(govtId, 20))
                .custDobYyyyMmDd(parser.parseDate(dob))
                .custFicoCreditScore(parser.parseNumeric(ficoScore, 3) != null ? 
                        parser.parseNumeric(ficoScore, 3).intValue() : null)
                .build();
    }
    
    /**
     * Parse account record from fixed-width format
     * Requirements: 9.2 - COMP-3 conversion
     */
    private Account parseAccountRecord(String line) {
        int pos = 0;
        
        String acctId = parser.extractField(line, pos, 11);
        pos += 11;
        
        String activeStatus = parser.extractField(line, pos, 1);
        pos += 1;
        
        String currBal = parser.extractField(line, pos, 13); // S9(10)V99 = 13 chars
        pos += 13;
        
        String creditLimit = parser.extractField(line, pos, 13);
        pos += 13;
        
        String cashCreditLimit = parser.extractField(line, pos, 13);
        pos += 13;
        
        String openDate = parser.extractField(line, pos, 10);
        pos += 10;
        
        String expirationDate = parser.extractField(line, pos, 10);
        pos += 10;
        
        String reissueDate = parser.extractField(line, pos, 10);
        pos += 10;
        
        String currCycCredit = parser.extractField(line, pos, 13);
        pos += 13;
        
        String currCycDebit = parser.extractField(line, pos, 13);
        pos += 13;
        
        pos += 10; // Skip addr zip
        
        String groupId = parser.extractField(line, pos, 10);
        
        return Account.builder()
                .acctId(parser.parseAlphanumeric(acctId, 11))
                .acctActiveStatus(parser.parseAlphanumeric(activeStatus, 1))
                .acctCurrBal(parser.parseSignedDecimal(currBal, 10, 2))
                .acctCreditLimit(parser.parseSignedDecimal(creditLimit, 10, 2))
                .acctCashCreditLimit(parser.parseSignedDecimal(cashCreditLimit, 10, 2))
                .acctOpenDate(parser.parseDate(openDate))
                .acctExpirationDate(parser.parseDate(expirationDate))
                .acctReissueDate(parser.parseDate(reissueDate))
                .acctCurrCycCredit(parser.parseSignedDecimal(currCycCredit, 10, 2))
                .acctCurrCycDebit(parser.parseSignedDecimal(currCycDebit, 10, 2))
                .acctGroupId(parser.parseAlphanumeric(groupId, 10))
                .build();
    }
    
    /**
     * Parse card record from fixed-width format
     */
    private Card parseCardRecord(String line) {
        int pos = 0;
        
        String cardNum = parser.extractField(line, pos, 16);
        pos += 16;
        
        String acctId = parser.extractField(line, pos, 11);
        pos += 11;
        
        String cvv = parser.extractField(line, pos, 3);
        pos += 3;
        
        String embossedName = parser.extractField(line, pos, 50);
        pos += 50;
        
        String expiryDate = parser.extractField(line, pos, 10);
        pos += 10;
        
        String activeStatus = parser.extractField(line, pos, 1);
        
        return Card.builder()
                .cardNum(parser.parseAlphanumeric(cardNum, 16))
                .cardAcctId(parser.parseAlphanumeric(acctId, 11))
                .cardCvvCd(parser.parseAlphanumeric(cvv, 3))
                .cardEmbossedName(parser.parseAlphanumeric(embossedName, 50))
                .cardExpiryDate(parser.parseDate(expiryDate))
                .cardActiveStatus(parser.parseAlphanumeric(activeStatus, 1))
                .build();
    }
    
    private <T> int saveBatch(List<T> batch, org.springframework.data.jpa.repository.JpaRepository<T, ?> repository) {
        try {
            repository.saveAll(batch);
            return batch.size();
        } catch (Exception e) {
            log.error("Failed to save batch", e);
            return 0;
        }
    }
    
    private MigrationLog createMigrationLog(String name, String sourceFile, String targetTable) {
        MigrationLog log = new MigrationLog();
        log.setMigrationName(name);
        log.setSourceFile(sourceFile);
        log.setTargetTable(targetTable);
        log.setStatus("IN_PROGRESS");
        log.setStartedAt(LocalDateTime.now());
        return migrationLogRepository.save(log);
    }
    
    private void completeMigrationLog(MigrationLog log, int processed, int success, int failed) {
        log.setRecordsProcessed(processed);
        log.setRecordsSuccess(success);
        log.setRecordsFailed(failed);
        log.setStatus("COMPLETED");
        log.setCompletedAt(LocalDateTime.now());
        migrationLogRepository.save(log);
    }
    
    private void failMigrationLog(MigrationLog log, String errorMessage) {
        log.setStatus("FAILED");
        log.setErrorMessage(errorMessage);
        log.setCompletedAt(LocalDateTime.now());
        migrationLogRepository.save(log);
    }
    
    private void logMigrationError(Long logId, int recordNumber, String sourceData, 
                                   String errorType, String errorMessage) {
        MigrationError error = new MigrationError();
        error.setMigrationLogId(logId);
        error.setRecordNumber(recordNumber);
        error.setSourceData(sourceData.length() > 1000 ? sourceData.substring(0, 1000) : sourceData);
        error.setErrorType(errorType);
        error.setErrorMessage(errorMessage);
        migrationErrorRepository.save(error);
    }
}
