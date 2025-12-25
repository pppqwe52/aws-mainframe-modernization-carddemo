package com.carddemo.repository;

import com.carddemo.entity.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Account entity
 * Provides CRUD operations and custom queries for account management
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, String> {
    
    /**
     * Find all accounts for a specific customer
     * 
     * @param customerId Customer ID
     * @return List of accounts
     */
    List<Account> findByCustomer_CustId(String customerId);
    
    /**
     * Find accounts by status
     * 
     * @param status Account status (Y/N)
     * @return List of accounts
     */
    List<Account> findByAcctActiveStatus(String status);
    
    /**
     * Find accounts by customer and status
     * 
     * @param customerId Customer ID
     * @param status Account status
     * @return List of accounts
     */
    List<Account> findByCustomer_CustIdAndAcctActiveStatus(String customerId, String status);
    
    /**
     * Find all accounts with pagination
     * 
     * @param pageable Pagination parameters
     * @return Page of accounts
     */
    Page<Account> findAll(Pageable pageable);
}
