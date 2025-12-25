package com.carddemo.repository;

import com.carddemo.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Card entity
 * Provides CRUD operations and custom queries for card management
 * 
 * Requirements: 2.1
 */
@Repository
public interface CardRepository extends JpaRepository<Card, String> {
    
    /**
     * Find all cards for a specific account
     * 
     * @param accountId Account ID
     * @return List of cards
     */
    List<Card> findByCardAcctId(String accountId);
    
    /**
     * Find cards by status
     * 
     * @param status Card status (Y/N)
     * @return List of cards
     */
    List<Card> findByCardActiveStatus(String status);
    
    /**
     * Find cards by account and status
     * 
     * @param accountId Account ID
     * @param status Card status
     * @return List of cards
     */
    List<Card> findByCardAcctIdAndCardActiveStatus(String accountId, String status);
    
    /**
     * Find active cards for a specific account
     * 
     * @param accountId Account ID
     * @return List of active cards
     */
    default List<Card> findActiveCardsByAccountId(String accountId) {
        return findByCardAcctIdAndCardActiveStatus(accountId, "Y");
    }
}
