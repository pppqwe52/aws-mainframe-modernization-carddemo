package com.carddemo.validation;

import com.carddemo.dto.*;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Validation Test
 * 
 * Tests Bean Validation annotations on DTOs
 * 
 * Requirements: 4.5
 */
class ValidationTest {
    
    private static Validator validator;
    
    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }
    
    @Test
    void testSigninRequestDto_Valid() {
        SigninRequestDto dto = SigninRequestDto.builder()
                .userId("USER0001")
                .password("password")
                .build();
        
        Set<ConstraintViolation<SigninRequestDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty(), "Valid SigninRequestDto should have no violations");
    }
    
    @Test
    void testSigninRequestDto_BlankUserId() {
        SigninRequestDto dto = SigninRequestDto.builder()
                .userId("")
                .password("password")
                .build();
        
        Set<ConstraintViolation<SigninRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "Blank userId should cause validation error");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("userId")));
    }
    
    @Test
    void testSigninRequestDto_UserIdTooLong() {
        SigninRequestDto dto = SigninRequestDto.builder()
                .userId("TOOLONGID")
                .password("password")
                .build();
        
        Set<ConstraintViolation<SigninRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "UserId longer than 8 characters should cause validation error");
    }
    
    @Test
    void testAccountDto_Valid() {
        AccountDto dto = AccountDto.builder()
                .acctId("00000000001")
                .acctActiveStatus("Y")
                .acctCurrBal(new BigDecimal("1500.00"))
                .acctCreditLimit(new BigDecimal("5000.00"))
                .acctCashCreditLimit(new BigDecimal("1000.00"))
                .acctOpenDate(LocalDate.now().minusYears(1))
                .acctExpirationDate(LocalDate.now().plusYears(2))
                .acctCurrCycCredit(new BigDecimal("0.00"))
                .acctCurrCycDebit(new BigDecimal("0.00"))
                .acctGroupId("GRP001")
                .build();
        
        Set<ConstraintViolation<AccountDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty(), "Valid AccountDto should have no violations");
    }
    
    @Test
    void testAccountDto_InvalidAccountId() {
        AccountDto dto = AccountDto.builder()
                .acctId("123") // Too short
                .acctActiveStatus("Y")
                .acctCurrBal(new BigDecimal("1500.00"))
                .acctCreditLimit(new BigDecimal("5000.00"))
                .acctCashCreditLimit(new BigDecimal("1000.00"))
                .acctOpenDate(LocalDate.now().minusYears(1))
                .acctExpirationDate(LocalDate.now().plusYears(2))
                .acctCurrCycCredit(new BigDecimal("0.00"))
                .acctCurrCycDebit(new BigDecimal("0.00"))
                .acctGroupId("GRP001")
                .build();
        
        Set<ConstraintViolation<AccountDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "Invalid account ID should cause validation error");
    }
    
    @Test
    void testAccountDto_InvalidStatus() {
        AccountDto dto = AccountDto.builder()
                .acctId("00000000001")
                .acctActiveStatus("X") // Invalid status
                .acctCurrBal(new BigDecimal("1500.00"))
                .acctCreditLimit(new BigDecimal("5000.00"))
                .acctCashCreditLimit(new BigDecimal("1000.00"))
                .acctOpenDate(LocalDate.now().minusYears(1))
                .acctExpirationDate(LocalDate.now().plusYears(2))
                .acctCurrCycCredit(new BigDecimal("0.00"))
                .acctCurrCycDebit(new BigDecimal("0.00"))
                .acctGroupId("GRP001")
                .build();
        
        Set<ConstraintViolation<AccountDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "Invalid status should cause validation error");
    }
    
    @Test
    void testCardDto_Valid() {
        CardDto dto = CardDto.builder()
                .cardNum("4000123456789010")
                .cardAcctId("00000000001")
                .cardCvvCd("123")
                .cardEmbossedName("JOHN DOE")
                .cardExpiryDate(LocalDate.now().plusYears(2))
                .cardActiveStatus("Y")
                .build();
        
        Set<ConstraintViolation<CardDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty(), "Valid CardDto should have no violations");
    }
    
    @Test
    void testCardDto_InvalidCardNumber() {
        CardDto dto = CardDto.builder()
                .cardNum("1234") // Too short
                .cardAcctId("00000000001")
                .cardCvvCd("123")
                .cardEmbossedName("JOHN DOE")
                .cardExpiryDate(LocalDate.now().plusYears(2))
                .cardActiveStatus("Y")
                .build();
        
        Set<ConstraintViolation<CardDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "Invalid card number should cause validation error");
    }
    
    @Test
    void testTransactionFilterDto_ValidDateRange() {
        TransactionFilterDto dto = TransactionFilterDto.builder()
                .startDate(LocalDateTime.now().minusDays(7))
                .endDate(LocalDateTime.now())
                .build();
        
        Set<ConstraintViolation<TransactionFilterDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty(), "Valid date range should have no violations");
    }
    
    @Test
    void testTransactionFilterDto_InvalidDateRange() {
        TransactionFilterDto dto = TransactionFilterDto.builder()
                .startDate(LocalDateTime.now())
                .endDate(LocalDateTime.now().minusDays(7)) // End before start
                .build();
        
        Set<ConstraintViolation<TransactionFilterDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "Invalid date range should cause validation error");
    }
    
    @Test
    void testTransactionFilterDto_ValidAmountRange() {
        TransactionFilterDto dto = TransactionFilterDto.builder()
                .minAmount(new BigDecimal("0.00"))
                .maxAmount(new BigDecimal("1000.00"))
                .build();
        
        Set<ConstraintViolation<TransactionFilterDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty(), "Valid amount range should have no violations");
    }
    
    @Test
    void testTransactionFilterDto_InvalidAmountRange() {
        TransactionFilterDto dto = TransactionFilterDto.builder()
                .minAmount(new BigDecimal("1000.00"))
                .maxAmount(new BigDecimal("0.00")) // Max less than min
                .build();
        
        Set<ConstraintViolation<TransactionFilterDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "Invalid amount range should cause validation error");
    }
    
    @Test
    void testCreateTransactionRequestDto_Valid() {
        CreateTransactionRequestDto dto = CreateTransactionRequestDto.builder()
                .tranTypeCd("01")
                .tranAmt(new BigDecimal("125.50"))
                .tranCardNum("4000123456789010")
                .build();
        
        Set<ConstraintViolation<CreateTransactionRequestDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty(), "Valid CreateTransactionRequestDto should have no violations");
    }
    
    @Test
    void testCreateTransactionRequestDto_InvalidCardNumber() {
        CreateTransactionRequestDto dto = CreateTransactionRequestDto.builder()
                .tranTypeCd("01")
                .tranAmt(new BigDecimal("125.50"))
                .tranCardNum("123") // Too short
                .build();
        
        Set<ConstraintViolation<CreateTransactionRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "Invalid card number should cause validation error");
    }
    
    @Test
    void testCreateTransactionRequestDto_MissingRequiredFields() {
        CreateTransactionRequestDto dto = CreateTransactionRequestDto.builder()
                .build();
        
        Set<ConstraintViolation<CreateTransactionRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "Missing required fields should cause validation errors");
        assertTrue(violations.size() >= 3, "Should have at least 3 violations for missing required fields");
    }
}
