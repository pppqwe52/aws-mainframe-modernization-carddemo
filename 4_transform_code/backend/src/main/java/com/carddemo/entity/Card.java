package com.carddemo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Card Entity
 * 
 * Corresponds to COBOL CARD VSAM file and CVCRD01Y.cpy Copybook
 * Stores credit card information including card number, CVV, and expiry date
 * 
 * Requirements: 2.1, 9.1
 */
@Entity
@Table(name = "card", indexes = {
    @Index(name = "idx_card_account", columnList = "card_acct_id"),
    @Index(name = "idx_card_status", columnList = "card_active_status"),
    @Index(name = "idx_card_expiry", columnList = "card_expiry_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Card {
    
    /**
     * Card Number (Primary Key)
     * Corresponds to COBOL: CARD-NUM PIC X(16)
     */
    @Id
    @Column(name = "card_num", length = 16, nullable = false)
    private String cardNum;
    
    /**
     * Account ID
     * Corresponds to COBOL: CARD-ACCT-ID PIC X(11)
     */
    @Column(name = "card_acct_id", length = 11, nullable = false, insertable = false, updatable = false)
    private String cardAcctId;
    
    /**
     * Card CVV Code
     * Corresponds to COBOL: CARD-CVV-CD PIC X(3)
     */
    @Column(name = "card_cvv_cd", length = 3)
    private String cardCvvCd;
    
    /**
     * Card Embossed Name
     * Corresponds to COBOL: CARD-EMBOSSED-NAME PIC X(50)
     */
    @Column(name = "card_embossed_name", length = 50)
    private String cardEmbossedName;
    
    /**
     * Card Expiry Date
     * Corresponds to COBOL: CARD-EXPIRY-DATE
     */
    @Column(name = "card_expiry_date")
    private LocalDate cardExpiryDate;
    
    /**
     * Card Active Status
     * Corresponds to COBOL: CARD-ACTIVE-STATUS PIC X(1)
     * Y = Active, N = Inactive
     */
    @Column(name = "card_active_status", length = 1, nullable = false)
    private String cardActiveStatus;
    
    /**
     * Many-to-One relationship with Account
     * A card belongs to one account
     * Requirement: 2.1
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_acct_id", nullable = false)
    private Account account;
    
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
     * Check if card is active
     * 
     * @return true if card status is 'Y'
     */
    public boolean isActive() {
        return "Y".equals(cardActiveStatus);
    }
    
    /**
     * Check if card is expired
     * 
     * @return true if expiry date is in the past
     */
    public boolean isExpired() {
        return cardExpiryDate != null && cardExpiryDate.isBefore(LocalDate.now());
    }
    
    /**
     * Get masked card number for display
     * Shows only last 4 digits
     * 
     * @return Masked card number (e.g., "**** **** **** 1234")
     */
    public String getMaskedCardNumber() {
        if (cardNum == null || cardNum.length() < 4) {
            return "****";
        }
        String lastFour = cardNum.substring(cardNum.length() - 4);
        return "**** **** **** " + lastFour;
    }
    
    /**
     * Get formatted card number with spaces
     * 
     * @return Formatted card number (e.g., "1234 5678 9012 3456")
     */
    public String getFormattedCardNumber() {
        if (cardNum == null || cardNum.length() != 16) {
            return cardNum;
        }
        return cardNum.substring(0, 4) + " " + 
               cardNum.substring(4, 8) + " " + 
               cardNum.substring(8, 12) + " " + 
               cardNum.substring(12, 16);
    }
}
