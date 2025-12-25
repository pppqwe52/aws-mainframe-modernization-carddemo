package com.carddemo.repository;

import com.carddemo.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Transaction Repository
 * 
 * Provides data access methods for Transaction entity with custom queries
 * for filtering by date, account, and type
 * 
 * Requirements: 3.1
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
    
    /**
     * Find transactions by card number with pagination
     * 
     * @param cardNum Card number
     * @param pageable Pagination parameters
     * @return Page of transactions
     */
    Page<Transaction> findByTranCardNum(String cardNum, Pageable pageable);
    
    /**
     * Find transactions by card number and date range
     * Uses index: idx_trans_acct_date
     * 
     * @param cardNum Card number
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @param pageable Pagination parameters
     * @return Page of transactions
     */
    Page<Transaction> findByTranCardNumAndTranDateBetween(
            String cardNum, 
            LocalDateTime startDate, 
            LocalDateTime endDate,
            Pageable pageable);
    
    /**
     * Find transactions by transaction type
     * Uses index: idx_trans_type
     * 
     * @param tranTypeCd Transaction type code
     * @param pageable Pagination parameters
     * @return Page of transactions
     */
    Page<Transaction> findByTranTypeCd(String tranTypeCd, Pageable pageable);
    
    /**
     * Find transactions by transaction category
     * Uses index: idx_trans_category
     * 
     * @param tranCatCd Transaction category code
     * @param pageable Pagination parameters
     * @return Page of transactions
     */
    Page<Transaction> findByTranCatCd(String tranCatCd, Pageable pageable);
    
    /**
     * Find transactions by date range
     * Uses index: idx_trans_date
     * 
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @param pageable Pagination parameters
     * @return Page of transactions
     */
    Page<Transaction> findByTranDateBetween(
            LocalDateTime startDate, 
            LocalDateTime endDate,
            Pageable pageable);
    
    /**
     * Find transactions by merchant ID
     * Uses index: idx_trans_merchant
     * 
     * @param merchantId Merchant ID
     * @param pageable Pagination parameters
     * @return Page of transactions
     */
    Page<Transaction> findByTranMerchantId(String merchantId, Pageable pageable);
    
    /**
     * Find transactions by source
     * Uses index: idx_trans_source
     * 
     * @param source Transaction source
     * @param pageable Pagination parameters
     * @return Page of transactions
     */
    Page<Transaction> findByTranSource(String source, Pageable pageable);
    
    /**
     * Find transactions with multiple filters
     * Custom query to support complex filtering scenarios
     * 
     * @param cardNum Card number (optional)
     * @param startDate Start date (optional)
     * @param endDate End date (optional)
     * @param tranTypeCd Transaction type code (optional)
     * @param tranCatCd Transaction category code (optional)
     * @param minAmount Minimum amount (optional)
     * @param maxAmount Maximum amount (optional)
     * @param pageable Pagination parameters
     * @return Page of transactions matching filters
     */
    @Query("SELECT t FROM Transaction t WHERE " +
           "(:cardNum IS NULL OR t.tranCardNum = :cardNum) AND " +
           "(:startDate IS NULL OR t.tranDate >= :startDate) AND " +
           "(:endDate IS NULL OR t.tranDate <= :endDate) AND " +
           "(:tranTypeCd IS NULL OR t.tranTypeCd = :tranTypeCd) AND " +
           "(:tranCatCd IS NULL OR t.tranCatCd = :tranCatCd) AND " +
           "(:minAmount IS NULL OR t.tranAmt >= :minAmount) AND " +
           "(:maxAmount IS NULL OR t.tranAmt <= :maxAmount)")
    Page<Transaction> findByFilters(
            @Param("cardNum") String cardNum,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("tranTypeCd") String tranTypeCd,
            @Param("tranCatCd") String tranCatCd,
            @Param("minAmount") BigDecimal minAmount,
            @Param("maxAmount") BigDecimal maxAmount,
            Pageable pageable);
    
    /**
     * Calculate sum of transaction amounts by card number
     * Used for account balance calculations and reporting
     * 
     * @param cardNum Card number
     * @return Sum of all transaction amounts for the card
     */
    @Query("SELECT COALESCE(SUM(t.tranAmt), 0) FROM Transaction t WHERE t.tranCardNum = :cardNum")
    BigDecimal sumAmountByCardNum(@Param("cardNum") String cardNum);
    
    /**
     * Calculate sum of transaction amounts by card number and date range
     * 
     * @param cardNum Card number
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return Sum of transaction amounts in the date range
     */
    @Query("SELECT COALESCE(SUM(t.tranAmt), 0) FROM Transaction t " +
           "WHERE t.tranCardNum = :cardNum " +
           "AND t.tranDate >= :startDate " +
           "AND t.tranDate <= :endDate")
    BigDecimal sumAmountByCardNumAndDateRange(
            @Param("cardNum") String cardNum,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    /**
     * Calculate sum of transaction amounts by card number and transaction type
     * 
     * @param cardNum Card number
     * @param tranTypeCd Transaction type code
     * @return Sum of transaction amounts for the type
     */
    @Query("SELECT COALESCE(SUM(t.tranAmt), 0) FROM Transaction t " +
           "WHERE t.tranCardNum = :cardNum " +
           "AND t.tranTypeCd = :tranTypeCd")
    BigDecimal sumAmountByCardNumAndType(
            @Param("cardNum") String cardNum,
            @Param("tranTypeCd") String tranTypeCd);
    
    /**
     * Count transactions by card number
     * 
     * @param cardNum Card number
     * @return Count of transactions
     */
    long countByTranCardNum(String cardNum);
    
    /**
     * Count transactions by card number and date range
     * 
     * @param cardNum Card number
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return Count of transactions in the date range
     */
    long countByTranCardNumAndTranDateBetween(
            String cardNum,
            LocalDateTime startDate,
            LocalDateTime endDate);
    
    /**
     * Find recent transactions by card number
     * 
     * @param cardNum Card number
     * @param pageable Pagination parameters (should include sort by tranDate desc)
     * @return Page of recent transactions
     */
    @Query("SELECT t FROM Transaction t WHERE t.tranCardNum = :cardNum ORDER BY t.tranDate DESC")
    Page<Transaction> findRecentByCardNum(@Param("cardNum") String cardNum, Pageable pageable);
    
    /**
     * Find transactions by multiple card numbers
     * Useful for account-level queries where an account has multiple cards
     * 
     * @param cardNums List of card numbers
     * @param pageable Pagination parameters
     * @return Page of transactions
     */
    @Query("SELECT t FROM Transaction t WHERE t.tranCardNum IN :cardNums")
    Page<Transaction> findByCardNums(@Param("cardNums") List<String> cardNums, Pageable pageable);
    
    /**
     * Find transactions by multiple card numbers and date range
     * 
     * @param cardNums List of card numbers
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @param pageable Pagination parameters
     * @return Page of transactions
     */
    @Query("SELECT t FROM Transaction t WHERE t.tranCardNum IN :cardNums " +
           "AND t.tranDate >= :startDate AND t.tranDate <= :endDate")
    Page<Transaction> findByCardNumsAndDateRange(
            @Param("cardNums") List<String> cardNums,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
}
