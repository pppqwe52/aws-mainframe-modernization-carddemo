package com.carddemo.repository;

import com.carddemo.entity.Transaction;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Transaction Specification for dynamic queries
 * 
 * Provides type-safe dynamic query building for Transaction entity
 */
public class TransactionSpecification {
    
    /**
     * Build specification with multiple optional filters
     * 
     * @param cardNum Card number (optional)
     * @param startDate Start date (optional)
     * @param endDate End date (optional)
     * @param tranTypeCd Transaction type code (optional)
     * @param tranCatCd Transaction category code (optional)
     * @param minAmount Minimum amount (optional)
     * @param maxAmount Maximum amount (optional)
     * @return Specification for filtering transactions
     */
    public static Specification<Transaction> withFilters(
            String cardNum,
            LocalDateTime startDate,
            LocalDateTime endDate,
            String tranTypeCd,
            String tranCatCd,
            BigDecimal minAmount,
            BigDecimal maxAmount) {
        
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // Card number filter
            if (cardNum != null && !cardNum.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("tranCardNum"), cardNum));
            }
            
            // Start date filter
            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("tranDate"), startDate));
            }
            
            // End date filter
            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("tranDate"), endDate));
            }
            
            // Transaction type filter
            if (tranTypeCd != null && !tranTypeCd.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("tranTypeCd"), tranTypeCd));
            }
            
            // Transaction category filter
            if (tranCatCd != null && !tranCatCd.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("tranCatCd"), tranCatCd));
            }
            
            // Minimum amount filter
            if (minAmount != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("tranAmt"), minAmount));
            }
            
            // Maximum amount filter
            if (maxAmount != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("tranAmt"), maxAmount));
            }
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
