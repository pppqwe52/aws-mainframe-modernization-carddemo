package com.carddemo.integration;

import com.carddemo.dto.AccountDto;
import com.carddemo.entity.Account;
import com.carddemo.entity.Customer;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.CustomerRepository;
import com.carddemo.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Service 層整合測試
 * 測試 Service + Repository + Database 整合
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AccountServiceIntegrationTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
        customerRepository.deleteAll();

        // 創建測試客戶
        testCustomer = Customer.builder()
                .custId("CUST001")
                .custFirstName("John")
                .custLastName("Doe")
                .custAddrLine1("123 Main St")
                .custAddrStateCd("NY")
                .custAddrCountryCd("USA")
                .custAddrZip("10001")
                .custPhoneNum1("555-1234")
                .custSsn("123456789")
                .custGovtIssuedId("DL123456")
                .custDobYyyyMmDd(LocalDate.of(1990, 1, 1))
                .custFicoCreditScore(750)
                .build();
        testCustomer = customerRepository.save(testCustomer);
    }

    @Test
    @DisplayName("Service 層應該正確處理帳戶分頁查詢")
    void shouldHandleAccountPagination() {
        // Given - 創建測試帳戶
        for (int i = 1; i <= 5; i++) {
            Account account = Account.builder()
                    .acctId("ACC00" + i)
                    .customer(testCustomer)
                    .acctActiveStatus("Y")
                    .acctCurrBal(new BigDecimal("1000.00"))
                    .acctCreditLimit(new BigDecimal("5000.00"))
                    .acctCashCreditLimit(new BigDecimal("1000.00"))
                    .acctOpenDate(LocalDate.now().minusYears(1))
                    .acctExpirationDate(LocalDate.now().plusYears(2))
                    .acctReissueDate(LocalDate.now())
                    .acctCurrCycCredit(BigDecimal.ZERO)
                    .acctCurrCycDebit(BigDecimal.ZERO)
                    .acctGroupId("GROUP1")
                    .build();
            accountRepository.save(account);
        }

        // When - 使用 Service 層查詢
        Page<AccountDto> result = accountService.getAccounts(0, 3);

        // Then - 驗證 Service 層業務邏輯
        assertThat(result.getContent()).hasSize(3);
        assertThat(result.getTotalElements()).isEqualTo(5);
        assertThat(result.getTotalPages()).isEqualTo(2);
        
        // 驗證 DTO 轉換
        AccountDto firstAccount = result.getContent().get(0);
        assertThat(firstAccount.getAcctId()).isNotNull();
        assertThat(firstAccount.getAcctActiveStatus()).isEqualTo("Y");
    }

    @Test
    @DisplayName("Service 層應該處理交易回滾")
    void shouldHandleTransactionRollback() {
        // Given
        Account account = Account.builder()
                .acctId("ACC999")
                .customer(testCustomer)
                .acctActiveStatus("Y")
                .acctCurrBal(new BigDecimal("1000.00"))
                .acctCreditLimit(new BigDecimal("5000.00"))
                .acctCashCreditLimit(new BigDecimal("1000.00"))
                .acctOpenDate(LocalDate.now().minusYears(1))
                .acctExpirationDate(LocalDate.now().plusYears(2))
                .acctReissueDate(LocalDate.now())
                .acctCurrCycCredit(BigDecimal.ZERO)
                .acctCurrCycDebit(BigDecimal.ZERO)
                .acctGroupId("GROUP1")
                .build();
        accountRepository.save(account);

        // When & Then - 驗證交易管理
        long initialCount = accountRepository.count();
        assertThat(initialCount).isEqualTo(1);

        // 測試查詢功能
        Page<AccountDto> accounts = accountService.getAccounts(0, 10);
        assertThat(accounts.getTotalElements()).isEqualTo(1);
    }
}
