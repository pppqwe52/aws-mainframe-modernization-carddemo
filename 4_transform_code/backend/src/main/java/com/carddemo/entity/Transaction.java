package com.carddemo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction Entity
 * 
 * Corresponds to COBOL TRANSACTION VSAM file and CVTRA01Y.cpy Copybook
 * Stores credit card transaction information including amount, merchant details, and timestamps
 * 
 * Requirements: 2.1, 9.1
 */
@Entity
@Table(name = "transaction", indexes = {
    @Index(name = "idx_trans_acct_date", columnList = "tran_card_num,tran_date"),
    @Index(name = "idx_trans_type", columnList = "tran_type_cd"),
    @Index(name = "idx_trans_category", columnList = "tran_cat_cd"),
    @Index(name = "idx_trans_date", columnList = "tran_date"),
    @Index(name = "idx_trans_merchant", columnList = "tran_merchant_id"),
    @Index(name = "idx_trans_source", columnList = "tran_source")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {
    
    /**
     * Transaction ID (Primary Key)
     * Corresponds to COBOL: TRAN-ID PIC X(16)
     * Requirement: 9.5 - Legacy transaction ID format preserved
     */
    @Id
    @Column(name = "tran_id", length = 16, nullable = false)
    private String tranId;
    
    /**
     * Transaction Type Code
     * Corresponds to COBOL: TRAN-TYPE-CD PIC X(2)
     */
    @Column(name = "tran_type_cd", length = 2, nullable = false)
    private String tranTypeCd;
    
    /**
     * Transaction Category Code
     * Corresponds to COBOL: TRAN-CAT-CD PIC X(4)
     */
    @Column(name = "tran_cat_cd", length = 4)
    private String tranCatCd;
    
    /**
     * Transaction Source
     * Corresponds to COBOL: TRAN-SOURCE PIC X(10)
     */
    @Column(name = "tran_source", length = 10)
    private String tranSource;
    
    /**
     * Transaction Description
     * Corresponds to COBOL: TRAN-DESC PIC X(100)
     */
    @Column(name = "tran_desc", length = 100)
    private String tranDesc;
    
    /**
     * Transaction Amount
     * Corresponds to COBOL: TRAN-AMT PIC S9(8)V99 COMP-3
     * COMP-3 is packed decimal format in COBOL
     * Requirement: 9.2 - COMP-3 conversion to PostgreSQL NUMERIC
     */
    @Column(name = "tran_amt", precision = 10, scale = 2, nullable = false)
    private BigDecimal tranAmt;
    
    /**
     * Card Number
     * Corresponds to COBOL: TRAN-CARD-NUM PIC X(16)
     */
    @Column(name = "tran_card_num", length = 16, nullable = false, insertable = false, updatable = false)
    private String tranCardNum;
    
    /**
     * Merchant ID
     * Corresponds to COBOL: TRAN-MERCHANT-ID PIC X(9)
     */
    @Column(name = "tran_merchant_id", length = 9)
    private String tranMerchantId;
    
    /**
     * Merchant Name
     * Corresponds to COBOL: TRAN-MERCHANT-NAME PIC X(50)
     */
    @Column(name = "tran_merchant_name", length = 50)
    private String tranMerchantName;
    
    /**
     * Merchant City
     * Corresponds to COBOL: TRAN-MERCHANT-CITY PIC X(50)
     */
    @Column(name = "tran_merchant_city", length = 50)
    private String tranMerchantCity;
    
    /**
     * Merchant ZIP Code
     * Corresponds to COBOL: TRAN-MERCHANT-ZIP PIC X(10)
     */
    @Column(name = "tran_merchant_zip", length = 10)
    private String tranMerchantZip;
    
    /**
     * Transaction Date
     * Corresponds to COBOL: TRAN-DATE
     */
    @Column(name = "tran_date", nullable = false)
    private LocalDateTime tranDate;
    
    /**
     * Transaction Original Timestamp
     * Corresponds to COBOL: TRAN-ORIG-TS
     */
    @Column(name = "tran_orig_ts")
    private LocalDateTime tranOrigTs;
    
    /**
     * Transaction Processing Timestamp
     * Corresponds to COBOL: TRAN-PROC-TS
     */
    @Column(name = "tran_proc_ts")
    private LocalDateTime tranProcTs;
    
    /**
     * Many-to-One relationship with Card
     * A transaction belongs to one card
     * Note: We don't use @ManyToOne here to avoid loading card for every transaction query
     * The relationship is maintained through the foreign key constraint in the database
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tran_card_num", nullable = false)
    private Card card;
    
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
     * Check if transaction is a debit (charge)
     * 
     * @return true if amount is positive
     */
    public boolean isDebit() {
        return tranAmt != null && tranAmt.compareTo(BigDecimal.ZERO) > 0;
    }
    
    /**
     * Check if transaction is a credit (payment/refund)
     * 
     * @return true if amount is negative
     */
    public boolean isCredit() {
        return tranAmt != null && tranAmt.compareTo(BigDecimal.ZERO) < 0;
    }
    
    /**
     * Get absolute amount value
     * 
     * @return Absolute value of transaction amount
     */
    public BigDecimal getAbsoluteAmount() {
        return tranAmt != null ? tranAmt.abs() : BigDecimal.ZERO;
    }
    
    /**
     * Get formatted merchant location
     * 
     * @return Merchant city and ZIP in format "City, ZIP"
     */
    public String getMerchantLocation() {
        StringBuilder location = new StringBuilder();
        if (tranMerchantCity != null && !tranMerchantCity.trim().isEmpty()) {
            location.append(tranMerchantCity);
        }
        if (tranMerchantZip != null && !tranMerchantZip.trim().isEmpty()) {
            if (location.length() > 0) {
                location.append(", ");
            }
            location.append(tranMerchantZip);
        }
        return location.toString();
    }
}
