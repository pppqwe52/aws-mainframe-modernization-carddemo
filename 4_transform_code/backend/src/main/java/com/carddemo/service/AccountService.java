package com.carddemo.service;

import com.carddemo.config.CacheConfig;
import com.carddemo.dto.AccountDto;
import com.carddemo.dto.CardDto;
import com.carddemo.dto.CustomerDto;
import com.carddemo.entity.Account;
import com.carddemo.entity.Card;
import com.carddemo.entity.Customer;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for Account management operations
 * Implements caching for frequently accessed account data
 * 
 * Requirements:
 * - 2.1: Account retrieval with associated data
 * - 2.2: Redis caching for performance
 * - 2.3: Cache invalidation on updates
 * - 2.4: Pagination support
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;

    /**
     * Get paginated list of accounts
     * 
     * @param page Page number (0-indexed)
     * @param size Page size
     * @return Page of AccountDto
     */
    public Page<AccountDto> getAccounts(int page, int size) {
        log.debug("Fetching accounts - page: {}, size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<Account> accountPage = accountRepository.findAll(pageable);
        return accountPage.map(this::convertToDto);
    }

    /**
     * Get account by ID with caching
     * Cached in Redis with 5-minute TTL
     * 
     * @param accountId Account ID
     * @return AccountDto or null if not found
     */
    @Cacheable(value = CacheConfig.ACCOUNT_CACHE, key = "#accountId", unless = "#result == null")
    public AccountDto getAccountById(String accountId) {
        log.debug("Fetching account by ID: {}", accountId);
        return accountRepository.findById(accountId)
                .map(this::convertToDto)
                .orElse(null);
    }

    /**
     * Create new account
     * 
     * @param accountDto Account data
     * @return Created AccountDto
     */
    @Transactional
    public AccountDto createAccount(AccountDto accountDto) {
        log.debug("Creating new account: {}", accountDto.getAcctId());
        Account account = convertToEntity(accountDto);
        Account savedAccount = accountRepository.save(account);
        return convertToDto(savedAccount);
    }

    /**
     * Update existing account
     * Evicts cache entry for the updated account
     * 
     * @param accountId Account ID
     * @param accountDto Updated account data
     * @return Updated AccountDto or null if not found
     */
    @Transactional
    @CacheEvict(value = CacheConfig.ACCOUNT_CACHE, key = "#accountId")
    public AccountDto updateAccount(String accountId, AccountDto accountDto) {
        log.debug("Updating account: {}", accountId);
        return accountRepository.findById(accountId)
                .map(existingAccount -> {
                    updateAccountFields(existingAccount, accountDto);
                    Account savedAccount = accountRepository.save(existingAccount);
                    return convertToDto(savedAccount);
                })
                .orElse(null);
    }

    /**
     * Delete account (soft delete by setting status to 'N')
     * Evicts cache entry for the deleted account
     * 
     * @param accountId Account ID
     * @return true if deleted, false if not found
     */
    @Transactional
    @CacheEvict(value = CacheConfig.ACCOUNT_CACHE, key = "#accountId")
    public boolean deleteAccount(String accountId) {
        log.debug("Deleting account: {}", accountId);
        return accountRepository.findById(accountId)
                .map(account -> {
                    account.setAcctActiveStatus("N");
                    accountRepository.save(account);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Get accounts by customer ID
     * 
     * @param customerId Customer ID
     * @return List of AccountDto
     */
    public List<AccountDto> getAccountsByCustomerId(String customerId) {
        log.debug("Fetching accounts for customer: {}", customerId);
        return accountRepository.findByCustomer_CustId(customerId)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Get cards for a specific account
     * 
     * @param accountId Account ID
     * @return List of CardDto
     */
    public List<CardDto> getCardsByAccountId(String accountId) {
        log.debug("Fetching cards for account: {}", accountId);
        return cardRepository.findByCardAcctId(accountId)
                .stream()
                .map(this::convertCardToDto)
                .collect(Collectors.toList());
    }

    /**
     * Convert Account entity to DTO
     * 
     * @param account Account entity
     * @return AccountDto
     */
    private AccountDto convertToDto(Account account) {
        if (account == null) {
            return null;
        }

        AccountDto dto = AccountDto.builder()
                .acctId(account.getAcctId())
                .acctActiveStatus(account.getAcctActiveStatus())
                .acctCurrBal(account.getAcctCurrBal())
                .acctCreditLimit(account.getAcctCreditLimit())
                .acctCashCreditLimit(account.getAcctCashCreditLimit())
                .acctOpenDate(account.getAcctOpenDate())
                .acctExpirationDate(account.getAcctExpirationDate())
                .acctReissueDate(account.getAcctReissueDate())
                .acctCurrCycCredit(account.getAcctCurrCycCredit())
                .acctCurrCycDebit(account.getAcctCurrCycDebit())
                .acctGroupId(account.getAcctGroupId())
                .build();

        // Convert customer if present
        if (account.getCustomer() != null) {
            dto.setCustomer(convertCustomerToDto(account.getCustomer()));
        }

        // Convert cards if present
        if (account.getCards() != null && !account.getCards().isEmpty()) {
            List<CardDto> cardDtos = account.getCards().stream()
                    .map(this::convertCardToDto)
                    .collect(Collectors.toList());
            dto.setCards(cardDtos);
        }

        return dto;
    }

    /**
     * Convert Customer entity to DTO
     * 
     * @param customer Customer entity
     * @return CustomerDto
     */
    private CustomerDto convertCustomerToDto(Customer customer) {
        if (customer == null) {
            return null;
        }

        return CustomerDto.builder()
                .custId(customer.getCustId())
                .custFirstName(customer.getCustFirstName())
                .custMiddleName(customer.getCustMiddleName())
                .custLastName(customer.getCustLastName())
                .custAddrLine1(customer.getCustAddrLine1())
                .custAddrLine2(customer.getCustAddrLine2())
                .custAddrLine3(customer.getCustAddrLine3())
                .custAddrStateCd(customer.getCustAddrStateCd())
                .custAddrCountryCd(customer.getCustAddrCountryCd())
                .custAddrZip(customer.getCustAddrZip())
                .custPhoneNum1(customer.getCustPhoneNum1())
                .custPhoneNum2(customer.getCustPhoneNum2())
                .custSsn(customer.getCustSsn())
                .custGovtIssuedId(customer.getCustGovtIssuedId())
                .custDobYyyyMmDd(customer.getCustDobYyyyMmDd())
                .custFicoCreditScore(customer.getCustFicoCreditScore())
                .build();
    }

    /**
     * Convert Card entity to DTO
     * 
     * @param card Card entity
     * @return CardDto
     */
    private CardDto convertCardToDto(Card card) {
        if (card == null) {
            return null;
        }

        return CardDto.builder()
                .cardNum(card.getCardNum())
                .cardAcctId(card.getCardAcctId())
                .cardCvvCd(card.getCardCvvCd())
                .cardEmbossedName(card.getCardEmbossedName())
                .cardExpiryDate(card.getCardExpiryDate())
                .cardActiveStatus(card.getCardActiveStatus())
                .build();
    }

    /**
     * Convert AccountDto to entity
     * 
     * @param dto AccountDto
     * @return Account entity
     */
    private Account convertToEntity(AccountDto dto) {
        if (dto == null) {
            return null;
        }

        Account account = new Account();
        account.setAcctId(dto.getAcctId());
        account.setAcctActiveStatus(dto.getAcctActiveStatus());
        account.setAcctCurrBal(dto.getAcctCurrBal());
        account.setAcctCreditLimit(dto.getAcctCreditLimit());
        account.setAcctCashCreditLimit(dto.getAcctCashCreditLimit());
        account.setAcctOpenDate(dto.getAcctOpenDate());
        account.setAcctExpirationDate(dto.getAcctExpirationDate());
        account.setAcctReissueDate(dto.getAcctReissueDate());
        account.setAcctCurrCycCredit(dto.getAcctCurrCycCredit());
        account.setAcctCurrCycDebit(dto.getAcctCurrCycDebit());
        account.setAcctGroupId(dto.getAcctGroupId());

        return account;
    }

    /**
     * Update account fields from DTO
     * 
     * @param account Existing account entity
     * @param dto Updated account data
     */
    private void updateAccountFields(Account account, AccountDto dto) {
        if (dto.getAcctActiveStatus() != null) {
            account.setAcctActiveStatus(dto.getAcctActiveStatus());
        }
        if (dto.getAcctCurrBal() != null) {
            account.setAcctCurrBal(dto.getAcctCurrBal());
        }
        if (dto.getAcctCreditLimit() != null) {
            account.setAcctCreditLimit(dto.getAcctCreditLimit());
        }
        if (dto.getAcctCashCreditLimit() != null) {
            account.setAcctCashCreditLimit(dto.getAcctCashCreditLimit());
        }
        if (dto.getAcctOpenDate() != null) {
            account.setAcctOpenDate(dto.getAcctOpenDate());
        }
        if (dto.getAcctExpirationDate() != null) {
            account.setAcctExpirationDate(dto.getAcctExpirationDate());
        }
        if (dto.getAcctReissueDate() != null) {
            account.setAcctReissueDate(dto.getAcctReissueDate());
        }
        if (dto.getAcctCurrCycCredit() != null) {
            account.setAcctCurrCycCredit(dto.getAcctCurrCycCredit());
        }
        if (dto.getAcctCurrCycDebit() != null) {
            account.setAcctCurrCycDebit(dto.getAcctCurrCycDebit());
        }
        if (dto.getAcctGroupId() != null) {
            account.setAcctGroupId(dto.getAcctGroupId());
        }
    }
}
