package com.carddemo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Account Entity
 * 
 * Corresponds to COBOL ACCOUNT VSAM file and CVACT01Y.cpy Copybook
 * Stores credit card account information including balances and limits
 * 
 * Requirements: 2.1, 9.1
 */
@Entity
@Table(name = "account", indexes = {
    @Index(name = "idx_account_customer", columnList = "cust_id"),
    @Index(name = "idx_account_status", columnList = "acct_active_status"),
    @Index(name = "idx_account_group", columnList = "acct_group_id"),
    @Index(name = "idx_account_open_date", columnList = "acct_open_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {
    
    /**
     * Account ID (Primary Key)
     * Corresponds to COBOL: ACCT-ID PIC X(11)
     */
    @Id
    @Column(name = "acct_id", length = 11, nullable = false)
    private String acctId;
    
    /**
     * Account Active Status
     * Corresponds to COBOL: ACCT-ACTIVE-STATUS PIC X(1)
     * Y = Active, N = Inactive
     */
    @Column(name = "acct_active_status", length = 1, nullable = false)
    private String acctActiveStatus;
    
    /**
     * Current Balance
     * Corresponds to COBOL: ACCT-CURR-BAL PIC S9(8)V99 COMP-3
     * COMP-3 is packed decimal format in COBOL
     * Requirement: 9.2 - COMP-3 conversion to PostgreSQL NUMERIC
     */
    @Column(name = "acct_curr_bal", precision = 10, scale = 2, nullable = false)
    private BigDecimal acctCurrBal;
    
    /**
     * Credit Limit
     * Corresponds to COBOL: ACCT-CREDIT-LIMIT PIC S9(8)V99 COMP-3
     * COMP-3 is packed decimal format in COBOL
     * Requirement: 9.2 - COMP-3 conversion to PostgreSQL NUMERIC
     */
    @Column(name = "acct_credit_limit", precision = 10, scale = 2, nullable = false)
    private BigDecimal acctCreditLimit;
    
    /**
     * Cash Credit Limit
     * Corresponds to COBOL: ACCT-CASH-CREDIT-LIMIT PIC S9(8)V99 COMP-3
     * COMP-3 is packed decimal format in COBOL
     * Requirement: 9.2 - COMP-3 conversion to PostgreSQL NUMERIC
     */
    @Column(name = "acct_cash_credit_limit", precision = 10, scale = 2, nullable = false)
    private BigDecimal acctCashCreditLimit;
    
    /**
     * Account Open Date
     * Corresponds to COBOL: ACCT-OPEN-DATE
     */
    @Column(name = "acct_open_date", nullable = false)
    private LocalDate acctOpenDate;
    
    /**
     * Account Expiration Date
     * Corresponds to COBOL: ACCT-EXPIRATION-DATE
     */
    @Column(name = "acct_expiration_date")
    private LocalDate acctExpirationDate;
    
    /**
     * Account Reissue Date
     * Corresponds to COBOL: ACCT-REISSUE-DATE
     */
    @Column(name = "acct_reissue_date")
    private LocalDate acctReissueDate;
    
    /**
     * Current Cycle Credit
     * Corresponds to COBOL: ACCT-CURR-CYC-CREDIT PIC S9(8)V99 COMP-3
     * COMP-3 is packed decimal format in COBOL
     * Requirement: 9.2 - COMP-3 conversion to PostgreSQL NUMERIC
     */
    @Column(name = "acct_curr_cyc_credit", precision = 10, scale = 2, nullable = false)
    private BigDecimal acctCurrCycCredit;
    
    /**
     * Current Cycle Debit
     * Corresponds to COBOL: ACCT-CURR-CYC-DEBIT PIC S9(8)V99 COMP-3
     * COMP-3 is packed decimal format in COBOL
     * Requirement: 9.2 - COMP-3 conversion to PostgreSQL NUMERIC
     */
    @Column(name = "acct_curr_cyc_debit", precision = 10, scale = 2, nullable = false)
    private BigDecimal acctCurrCycDebit;
    
    /**
     * Account Group ID
     * Corresponds to COBOL: ACCT-GROUP-ID PIC X(10)
     */
    @Column(name = "acct_group_id", length = 10)
    private String acctGroupId;
    
    /**
     * Many-to-One relationship with Customer
     * An account belongs to one customer
     * Requirement: 2.1
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cust_id", nullable = false)
    private Customer customer;
    
    /**
     * One-to-Many relationship with Card
     * An account can have multiple cards
     * Requirement: 2.1
     */
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Card> cards = new ArrayList<>();
    
    /**
     * Creation timestamp
     * Automatically set when record is created
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Update timestamp
     * Automatically updated when record is modified
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * Check if account is active
     * 
     * @return true if account status is 'Y'
     */
    public boolean isActive() {
        return "Y".equals(acctActiveStatus);
    }
    
    /**
     * Get available credit
     * 
     * @return Credit limit minus current balance
     */
    public BigDecimal getAvailableCredit() {
        return acctCreditLimit.subtract(acctCurrBal);
    }
    
    /**
     * Get available cash credit
     * 
     * @return Cash credit limit minus current balance
     */
    public BigDecimal getAvailableCashCredit() {
        return acctCashCreditLimit.subtract(acctCurrBal);
    }
    
    /**
     * Check if account is expired
     * 
     * @return true if expiration date is in the past
     */
    public boolean isExpired() {
        return acctExpirationDate != null && acctExpirationDate.isBefore(LocalDate.now());
    }
}
