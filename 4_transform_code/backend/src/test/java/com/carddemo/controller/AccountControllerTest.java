package com.carddemo.controller;

import com.carddemo.dto.AccountDto;
import com.carddemo.dto.CardDto;
import com.carddemo.exception.ResourceNotFoundException;
import com.carddemo.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AccountController
 * 
 * Tests REST API endpoints for account management
 * Requirements: 2.1, 2.4, 5.1, 5.2
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AccountController Tests")
class AccountControllerTest {

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountController accountController;

    private AccountDto testAccount;
    private CardDto testCard;

    @BeforeEach
    void setUp() {
        testAccount = AccountDto.builder()
                .acctId("00000000001")
                .acctActiveStatus("Y")
                .acctCurrBal(new BigDecimal("1000.00"))
                .acctCreditLimit(new BigDecimal("5000.00"))
                .acctCashCreditLimit(new BigDecimal("2000.00"))
                .acctOpenDate(LocalDate.of(2020, 1, 1))
                .acctCurrCycCredit(new BigDecimal("0.00"))
                .acctCurrCycDebit(new BigDecimal("0.00"))
                .build();

        testCard = CardDto.builder()
                .cardNum("4111111111111111")
                .cardAcctId("00000000001")
                .cardActiveStatus("Y")
                .cardExpiryDate(LocalDate.of(2025, 12, 31))
                .build();
    }

    @Test
    @DisplayName("Should get paginated accounts successfully")
    void testGetAccounts() {
        // Given
        List<AccountDto> accounts = Arrays.asList(testAccount);
        Page<AccountDto> accountPage = new PageImpl<>(accounts);
        when(accountService.getAccounts(0, 10)).thenReturn(accountPage);

        // When
        ResponseEntity<?> response = accountController.getAccounts(0, 10);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(accountService).getAccounts(0, 10);
    }

    @Test
    @DisplayName("Should get account by ID successfully")
    void testGetAccountById() {
        // Given
        when(accountService.getAccountById("00000000001")).thenReturn(testAccount);

        // When
        ResponseEntity<?> response = accountController.getAccountById("00000000001");

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(accountService).getAccountById("00000000001");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when account not found")
    void testGetAccountById_NotFound() {
        // Given
        when(accountService.getAccountById("INVALID")).thenReturn(null);

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            accountController.getAccountById("INVALID");
        });
    }

    @Test
    @DisplayName("Should create account successfully")
    void testCreateAccount() {
        // Given
        when(accountService.createAccount(any(AccountDto.class))).thenReturn(testAccount);

        // When
        ResponseEntity<?> response = accountController.createAccount(testAccount);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(accountService).createAccount(any(AccountDto.class));
    }

    @Test
    @DisplayName("Should update account successfully")
    void testUpdateAccount() {
        // Given
        when(accountService.updateAccount(eq("00000000001"), any(AccountDto.class)))
                .thenReturn(testAccount);

        // When
        ResponseEntity<?> response = accountController.updateAccount("00000000001", testAccount);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(accountService).updateAccount(eq("00000000001"), any(AccountDto.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existent account")
    void testUpdateAccount_NotFound() {
        // Given
        when(accountService.updateAccount(eq("INVALID"), any(AccountDto.class)))
                .thenReturn(null);

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            accountController.updateAccount("INVALID", testAccount);
        });
    }

    @Test
    @DisplayName("Should delete account successfully")
    void testDeleteAccount() {
        // Given
        when(accountService.deleteAccount("00000000001")).thenReturn(true);

        // When
        ResponseEntity<?> response = accountController.deleteAccount("00000000001");

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(accountService).deleteAccount("00000000001");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent account")
    void testDeleteAccount_NotFound() {
        // Given
        when(accountService.deleteAccount("INVALID")).thenReturn(false);

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            accountController.deleteAccount("INVALID");
        });
    }

    @Test
    @DisplayName("Should get account cards successfully")
    void testGetAccountCards() {
        // Given
        List<CardDto> cards = Arrays.asList(testCard);
        when(accountService.getAccountById("00000000001")).thenReturn(testAccount);
        when(accountService.getCardsByAccountId("00000000001")).thenReturn(cards);

        // When
        ResponseEntity<?> response = accountController.getAccountCards("00000000001");

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(accountService).getAccountById("00000000001");
        verify(accountService).getCardsByAccountId("00000000001");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when getting cards for non-existent account")
    void testGetAccountCards_AccountNotFound() {
        // Given
        when(accountService.getAccountById("INVALID")).thenReturn(null);

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            accountController.getAccountCards("INVALID");
        });
    }
}
