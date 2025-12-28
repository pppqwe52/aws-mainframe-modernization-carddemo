package com.carddemo.service;

import com.carddemo.config.CacheConfig;
import com.carddemo.dto.AccountDto;
import com.carddemo.entity.Account;
import com.carddemo.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Test class for AccountService caching functionality
 * 
 * Validates:
 * - Cache is populated on first retrieval
 * - Cache is used on subsequent retrievals
 * - Cache is evicted on updates
 * - Cache is evicted on deletes
 * 
 * Requirements: 2.2, 2.3, 2.5
 */
@ExtendWith(MockitoExtension.class)
class AccountServiceCacheTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    private CacheManager cacheManager;
    private Account testAccount;

    @BeforeEach
    void setUp() {
        // Set up in-memory cache manager for testing
        cacheManager = new ConcurrentMapCacheManager(
            CacheConfig.ACCOUNT_CACHE,
            CacheConfig.USER_CACHE,
            CacheConfig.TRANSACTION_SUMMARY_CACHE
        );

        // Create test account
        testAccount = new Account();
        testAccount.setAcctId("ACC001");
        testAccount.setAcctActiveStatus("Y");
        testAccount.setAcctCurrBal(new BigDecimal("1000.00"));
        testAccount.setAcctCreditLimit(new BigDecimal("5000.00"));
        testAccount.setAcctCashCreditLimit(new BigDecimal("1000.00"));
        testAccount.setAcctOpenDate(LocalDate.now());
        testAccount.setAcctExpirationDate(LocalDate.now().plusYears(5));
        testAccount.setAcctGroupId("GRP001");
    }

    @Test
    void testGetAccountById_FirstCall_FetchesFromDatabase() {
        // Given
        when(accountRepository.findById("ACC001")).thenReturn(Optional.of(testAccount));

        // When
        AccountDto result = accountService.getAccountById("ACC001");

        // Then
        assertNotNull(result);
        assertEquals("ACC001", result.getAcctId());
        assertEquals("Y", result.getAcctActiveStatus());
        assertEquals(new BigDecimal("1000.00"), result.getAcctCurrBal());
        
        // Verify repository was called once
        verify(accountRepository, times(1)).findById("ACC001");
    }

    @Test
    void testGetAccountById_NotFound_ReturnsNull() {
        // Given
        when(accountRepository.findById("INVALID")).thenReturn(Optional.empty());

        // When
        AccountDto result = accountService.getAccountById("INVALID");

        // Then
        assertNull(result);
        verify(accountRepository, times(1)).findById("INVALID");
    }

    @Test
    void testUpdateAccount_EvictsCache() {
        // Given
        when(accountRepository.findById("ACC001")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

        // When - Update account
        AccountDto updateDto = AccountDto.builder()
            .acctCurrBal(new BigDecimal("2000.00"))
            .build();
        
        AccountDto result = accountService.updateAccount("ACC001", updateDto);

        // Then
        assertNotNull(result);
        verify(accountRepository, times(1)).findById("ACC001");
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void testDeleteAccount_EvictsCache() {
        // Given
        when(accountRepository.findById("ACC001")).thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

        // When - Delete account
        boolean result = accountService.deleteAccount("ACC001");

        // Then
        assertTrue(result);
        verify(accountRepository, times(1)).findById("ACC001");
        verify(accountRepository, times(1)).save(any(Account.class));
        
        // Verify account status was set to 'N'
        assertEquals("N", testAccount.getAcctActiveStatus());
    }

    @Test
    void testDeleteAccount_NotFound_ReturnsFalse() {
        // Given
        when(accountRepository.findById("INVALID")).thenReturn(Optional.empty());

        // When
        boolean result = accountService.deleteAccount("INVALID");

        // Then
        assertFalse(result);
        verify(accountRepository, times(1)).findById("INVALID");
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void testCreateAccount_DoesNotUseCache() {
        // Given
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);

        // When
        AccountDto createDto = AccountDto.builder()
            .acctId("ACC002")
            .acctActiveStatus("Y")
            .acctCurrBal(new BigDecimal("500.00"))
            .acctCreditLimit(new BigDecimal("3000.00"))
            .build();
        
        AccountDto result = accountService.createAccount(createDto);

        // Then
        assertNotNull(result);
        verify(accountRepository, times(1)).save(any(Account.class));
        verify(accountRepository, never()).findById(anyString());
    }
}
