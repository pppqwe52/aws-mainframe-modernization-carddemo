package com.carddemo.service;

import com.carddemo.dto.*;
import com.carddemo.entity.Account;
import com.carddemo.entity.Card;
import com.carddemo.entity.Transaction;
import com.carddemo.exception.ResourceNotFoundException;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.CardRepository;
import com.carddemo.repository.TransactionRepository;
import com.carddemo.repository.TransactionSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Transaction Service
 * 
 * Provides business logic for transaction management including
 * querying, creating, and reporting on transactions
 * 
 * Requirements: 3.1, 3.2, 3.3
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;
    
    /**
     * Get transactions with filtering and pagination
     * 
     * @param filterDto Filter criteria
     * @return Page of transaction DTOs
     * 
     * Requirement: 3.1 - Transaction filtering by date, account, and type
     */
    @Transactional(readOnly = true)
    public Page<TransactionDto> getTransactions(TransactionFilterDto filterDto) {
        log.info("Getting transactions with filters: {}", filterDto);
        
        // Set default pagination if not provided
        int page = filterDto.getPage() != null ? filterDto.getPage() : 0;
        int pageSize = filterDto.getPageSize() != null ? filterDto.getPageSize() : 20;
        
        log.info("Pagination parameters - page: {}, pageSize: {}", page, pageSize);
        
        // Set default sort if not provided
        String sortBy = filterDto.getSortBy() != null ? filterDto.getSortBy() : "tranDate";
        String sortDirection = filterDto.getSortDirection() != null ? filterDto.getSortDirection() : "DESC";
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, pageSize, sort);
        
        // Use Specification for dynamic filtering
        Specification<Transaction> spec = TransactionSpecification.withFilters(
                filterDto.getCardNum(),
                filterDto.getStartDate(),
                filterDto.getEndDate(),
                filterDto.getTranTypeCd(),
                filterDto.getTranCatCd(),
                filterDto.getMinAmount(),
                filterDto.getMaxAmount()
        );
        
        Page<Transaction> transactionPage = transactionRepository.findAll(spec, pageable);
        
        log.info("Pagination parameters - page: {}, pageSize: {}", page, pageSize);
        log.info("Found {} transactions, totalPages: {}, currentPage: {}, pageSize: {}, contentSize: {}", 
                transactionPage.getTotalElements(), 
                transactionPage.getTotalPages(),
                transactionPage.getNumber(),
                transactionPage.getSize(),
                transactionPage.getContent().size());
        
        // Debug: Test simple pagination without specification
        Page<Transaction> simplePage = transactionRepository.findAll(pageable);
        log.info("Simple pagination test - totalElements: {}, totalPages: {}, contentSize: {}", 
                simplePage.getTotalElements(), 
                simplePage.getTotalPages(),
                simplePage.getContent().size());
        
        return transactionPage.map(this::convertToDto);
    }
    
    /**
     * Get transaction by ID
     * 
     * @param transactionId Transaction ID
     * @return Transaction DTO
     * @throws ResourceNotFoundException if transaction not found
     * 
     * Requirement: 3.1
     */
    @Transactional(readOnly = true)
    public TransactionDto getTransactionById(String transactionId) {
        log.info("Getting transaction by ID: {}", transactionId);
        
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + transactionId));
        
        return convertToDto(transaction);
    }
    
    /**
     * Create new transaction with atomic balance update
     * 
     * This method ensures atomicity by using @Transactional annotation.
     * Either both the transaction creation and balance update succeed, or both fail.
     * 
     * @param requestDto Transaction creation request
     * @return Created transaction DTO
     * @throws ResourceNotFoundException if card not found
     * 
     * Requirement: 3.3 - Atomic transaction creation with balance update
     */
    @Transactional
    public TransactionDto createTransaction(CreateTransactionRequestDto requestDto) {
        log.info("Creating transaction for card: {}", requestDto.getTranCardNum());
        
        // Validate card exists and is active
        Card card = cardRepository.findById(requestDto.getTranCardNum())
                .orElseThrow(() -> new ResourceNotFoundException("Card not found: " + requestDto.getTranCardNum()));
        
        if (!card.isActive()) {
            throw new IllegalStateException("Card is not active: " + requestDto.getTranCardNum());
        }
        
        if (card.isExpired()) {
            throw new IllegalStateException("Card is expired: " + requestDto.getTranCardNum());
        }
        
        // Get the account for balance update
        Account account = card.getAccount();
        if (account == null) {
            throw new ResourceNotFoundException("Account not found for card: " + requestDto.getTranCardNum());
        }
        
        if (!account.isActive()) {
            throw new IllegalStateException("Account is not active: " + account.getAcctId());
        }
        
        // Generate transaction ID
        String transactionId = generateTransactionId();
        
        // Set transaction date to current time if not provided
        LocalDateTime tranDate = requestDto.getTranDate() != null ? 
                requestDto.getTranDate() : LocalDateTime.now();
        
        // Create transaction entity
        Transaction transaction = Transaction.builder()
                .tranId(transactionId)
                .tranTypeCd(requestDto.getTranTypeCd())
                .tranCatCd(requestDto.getTranCatCd())
                .tranSource(requestDto.getTranSource())
                .tranDesc(requestDto.getTranDesc())
                .tranAmt(requestDto.getTranAmt())
                .tranCardNum(requestDto.getTranCardNum())
                .tranMerchantId(requestDto.getTranMerchantId())
                .tranMerchantName(requestDto.getTranMerchantName())
                .tranMerchantCity(requestDto.getTranMerchantCity())
                .tranMerchantZip(requestDto.getTranMerchantZip())
                .tranDate(tranDate)
                .tranOrigTs(requestDto.getTranOrigTs() != null ? requestDto.getTranOrigTs() : tranDate)
                .tranProcTs(LocalDateTime.now())
                .card(card)
                .build();
        
        // Save transaction
        transaction = transactionRepository.save(transaction);
        log.info("Transaction created with ID: {}", transactionId);
        
        // Update account balance atomically
        // Positive amount = debit (charge), increases balance
        // Negative amount = credit (payment/refund), decreases balance
        BigDecimal newBalance = account.getAcctCurrBal().add(requestDto.getTranAmt());
        account.setAcctCurrBal(newBalance);
        
        // Update current cycle debit/credit
        if (requestDto.getTranAmt().compareTo(BigDecimal.ZERO) > 0) {
            // Debit transaction
            BigDecimal newCycleDebit = account.getAcctCurrCycDebit().add(requestDto.getTranAmt());
            account.setAcctCurrCycDebit(newCycleDebit);
        } else if (requestDto.getTranAmt().compareTo(BigDecimal.ZERO) < 0) {
            // Credit transaction
            BigDecimal newCycleCredit = account.getAcctCurrCycCredit().add(requestDto.getTranAmt().abs());
            account.setAcctCurrCycCredit(newCycleCredit);
        }
        
        accountRepository.save(account);
        log.info("Account balance updated for account: {}, new balance: {}", 
                account.getAcctId(), newBalance);
        
        return convertToDto(transaction);
    }
    
    /**
     * Generate transaction report with summary statistics
     * 
     * @param filterDto Filter criteria for the report
     * @return Transaction report DTO
     * 
     * Requirement: 3.2 - Transaction reporting
     */
    @Transactional(readOnly = true)
    public TransactionReportDto generateReport(TransactionFilterDto filterDto) {
        log.info("Generating transaction report with filters: {}", filterDto);
        
        // Get all transactions matching filters (without pagination for report)
        Specification<Transaction> spec = TransactionSpecification.withFilters(
                filterDto.getCardNum(),
                filterDto.getStartDate(),
                filterDto.getEndDate(),
                filterDto.getTranTypeCd(),
                filterDto.getTranCatCd(),
                filterDto.getMinAmount(),
                filterDto.getMaxAmount()
        );
        
        List<Transaction> transactions = transactionRepository.findAll(spec);
        
        // Calculate summary statistics
        long totalTransactions = transactions.size();
        
        BigDecimal totalAmount = transactions.stream()
                .map(Transaction::getTranAmt)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalDebitAmount = transactions.stream()
                .filter(Transaction::isDebit)
                .map(Transaction::getTranAmt)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalCreditAmount = transactions.stream()
                .filter(Transaction::isCredit)
                .map(Transaction::getTranAmt)
                .map(BigDecimal::abs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        long debitCount = transactions.stream()
                .filter(Transaction::isDebit)
                .count();
        
        long creditCount = transactions.stream()
                .filter(Transaction::isCredit)
                .count();
        
        BigDecimal averageAmount = totalTransactions > 0 ?
                totalAmount.divide(BigDecimal.valueOf(totalTransactions), 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;
        
        Optional<BigDecimal> minAmount = transactions.stream()
                .map(Transaction::getTranAmt)
                .min(BigDecimal::compareTo);
        
        Optional<BigDecimal> maxAmount = transactions.stream()
                .map(Transaction::getTranAmt)
                .max(BigDecimal::compareTo);
        
        // Generate summaries by type
        List<TransactionReportDto.TransactionTypeSummary> typeSummaries = transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getTranTypeCd))
                .entrySet().stream()
                .map(entry -> {
                    String typeCd = entry.getKey();
                    List<Transaction> typeTransactions = entry.getValue();
                    long count = typeTransactions.size();
                    BigDecimal total = typeTransactions.stream()
                            .map(Transaction::getTranAmt)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal average = count > 0 ?
                            total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP) :
                            BigDecimal.ZERO;
                    
                    return TransactionReportDto.TransactionTypeSummary.builder()
                            .tranTypeCd(typeCd)
                            .count(count)
                            .totalAmount(total)
                            .averageAmount(average)
                            .build();
                })
                .sorted(Comparator.comparing(TransactionReportDto.TransactionTypeSummary::getTranTypeCd))
                .collect(Collectors.toList());
        
        // Generate summaries by category
        List<TransactionReportDto.TransactionCategorySummary> categorySummaries = transactions.stream()
                .filter(t -> t.getTranCatCd() != null)
                .collect(Collectors.groupingBy(Transaction::getTranCatCd))
                .entrySet().stream()
                .map(entry -> {
                    String catCd = entry.getKey();
                    List<Transaction> catTransactions = entry.getValue();
                    long count = catTransactions.size();
                    BigDecimal total = catTransactions.stream()
                            .map(Transaction::getTranAmt)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal average = count > 0 ?
                            total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP) :
                            BigDecimal.ZERO;
                    
                    return TransactionReportDto.TransactionCategorySummary.builder()
                            .tranCatCd(catCd)
                            .count(count)
                            .totalAmount(total)
                            .averageAmount(average)
                            .build();
                })
                .sorted(Comparator.comparing(TransactionReportDto.TransactionCategorySummary::getTranCatCd))
                .collect(Collectors.toList());
        
        // Convert transactions to DTOs
        List<TransactionDto> transactionDtos = transactions.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        
        // Build report
        TransactionReportDto report = TransactionReportDto.builder()
                .reportDate(LocalDateTime.now())
                .startDate(filterDto.getStartDate())
                .endDate(filterDto.getEndDate())
                .cardNum(filterDto.getCardNum())
                .totalTransactions(totalTransactions)
                .totalAmount(totalAmount)
                .totalDebitAmount(totalDebitAmount)
                .totalCreditAmount(totalCreditAmount)
                .debitCount(debitCount)
                .creditCount(creditCount)
                .averageAmount(averageAmount)
                .minAmount(minAmount.orElse(BigDecimal.ZERO))
                .maxAmount(maxAmount.orElse(BigDecimal.ZERO))
                .transactions(transactionDtos)
                .typeSummaries(typeSummaries)
                .categorySummaries(categorySummaries)
                .build();
        
        log.info("Report generated with {} transactions", totalTransactions);
        
        return report;
    }
    
    /**
     * Convert Transaction entity to DTO
     * 
     * @param transaction Transaction entity
     * @return Transaction DTO
     */
    private TransactionDto convertToDto(Transaction transaction) {
        return TransactionDto.builder()
                .tranId(transaction.getTranId())
                .tranTypeCd(transaction.getTranTypeCd())
                .tranCatCd(transaction.getTranCatCd())
                .tranSource(transaction.getTranSource())
                .tranDesc(transaction.getTranDesc())
                .tranAmt(transaction.getTranAmt())
                .tranCardNum(transaction.getTranCardNum())
                .tranMerchantId(transaction.getTranMerchantId())
                .tranMerchantName(transaction.getTranMerchantName())
                .tranMerchantCity(transaction.getTranMerchantCity())
                .tranMerchantZip(transaction.getTranMerchantZip())
                .tranDate(transaction.getTranDate())
                .tranOrigTs(transaction.getTranOrigTs())
                .tranProcTs(transaction.getTranProcTs())
                .merchantLocation(transaction.getMerchantLocation())
                .absoluteAmount(transaction.getAbsoluteAmount())
                .isDebit(transaction.isDebit())
                .isCredit(transaction.isCredit())
                .build();
    }
    
    /**
     * Generate unique transaction ID
     * Format: TXN + timestamp + random suffix
     * 
     * @return Generated transaction ID
     * 
     * Requirement: 9.5 - Legacy transaction ID format compatibility
     */
    private String generateTransactionId() {
        // Generate ID in format: TXNYYMMDDHHMMnn where nn is random 2-digit number
        LocalDateTime now = LocalDateTime.now();
        String timestamp = String.format("%02d%02d%02d%02d%02d",
                now.getYear() % 100,
                now.getMonthValue(),
                now.getDayOfMonth(),
                now.getHour(),
                now.getMinute());
        
        Random random = new Random();
        String randomSuffix = String.format("%02d", random.nextInt(100));
        
        return "TXN" + timestamp + randomSuffix;
    }
}
