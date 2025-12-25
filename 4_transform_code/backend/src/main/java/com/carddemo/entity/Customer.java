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
import java.util.ArrayList;
import java.util.List;

/**
 * Customer Entity
 * 
 * Corresponds to COBOL CUSTOMER VSAM file and CVCUS01Y.cpy Copybook
 * Stores customer information including personal details and contact information
 * 
 * Requirements: 2.1, 9.1
 */
@Entity
@Table(name = "customer", indexes = {
    @Index(name = "idx_customer_last_name", columnList = "cust_last_name"),
    @Index(name = "idx_customer_ssn", columnList = "cust_ssn"),
    @Index(name = "idx_customer_state", columnList = "cust_addr_state_cd")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {
    
    /**
     * Customer ID (Primary Key)
     * Corresponds to COBOL: CUST-ID PIC X(9)
     */
    @Id
    @Column(name = "cust_id", length = 9, nullable = false)
    private String custId;
    
    /**
     * Customer First Name
     * Corresponds to COBOL: CUST-FIRST-NAME PIC X(25)
     */
    @Column(name = "cust_first_name", length = 25, nullable = false)
    private String custFirstName;
    
    /**
     * Customer Middle Name
     * Corresponds to COBOL: CUST-MIDDLE-NAME PIC X(25)
     */
    @Column(name = "cust_middle_name", length = 25)
    private String custMiddleName;
    
    /**
     * Customer Last Name
     * Corresponds to COBOL: CUST-LAST-NAME PIC X(25)
     */
    @Column(name = "cust_last_name", length = 25, nullable = false)
    private String custLastName;
    
    /**
     * Address Line 1
     * Corresponds to COBOL: CUST-ADDR-LINE-1 PIC X(50)
     */
    @Column(name = "cust_addr_line_1", length = 50)
    private String custAddrLine1;
    
    /**
     * Address Line 2
     * Corresponds to COBOL: CUST-ADDR-LINE-2 PIC X(50)
     */
    @Column(name = "cust_addr_line_2", length = 50)
    private String custAddrLine2;
    
    /**
     * Address Line 3
     * Corresponds to COBOL: CUST-ADDR-LINE-3 PIC X(50)
     */
    @Column(name = "cust_addr_line_3", length = 50)
    private String custAddrLine3;
    
    /**
     * State Code
     * Corresponds to COBOL: CUST-ADDR-STATE-CD PIC X(2)
     */
    @Column(name = "cust_addr_state_cd", length = 2)
    private String custAddrStateCd;
    
    /**
     * Country Code
     * Corresponds to COBOL: CUST-ADDR-COUNTRY-CD PIC X(3)
     */
    @Column(name = "cust_addr_country_cd", length = 3)
    private String custAddrCountryCd;
    
    /**
     * ZIP Code
     * Corresponds to COBOL: CUST-ADDR-ZIP PIC X(10)
     */
    @Column(name = "cust_addr_zip", length = 10)
    private String custAddrZip;
    
    /**
     * Phone Number 1
     * Corresponds to COBOL: CUST-PHONE-NUM-1 PIC X(15)
     */
    @Column(name = "cust_phone_num_1", length = 15)
    private String custPhoneNum1;
    
    /**
     * Phone Number 2
     * Corresponds to COBOL: CUST-PHONE-NUM-2 PIC X(15)
     */
    @Column(name = "cust_phone_num_2", length = 15)
    private String custPhoneNum2;
    
    /**
     * Social Security Number
     * Corresponds to COBOL: CUST-SSN PIC X(9)
     */
    @Column(name = "cust_ssn", length = 9)
    private String custSsn;
    
    /**
     * Government Issued ID
     * Corresponds to COBOL: CUST-GOVT-ISSUED-ID PIC X(20)
     */
    @Column(name = "cust_govt_issued_id", length = 20)
    private String custGovtIssuedId;
    
    /**
     * Date of Birth
     * Corresponds to COBOL: CUST-DOB-YYYY-MM-DD
     */
    @Column(name = "cust_dob_yyyy_mm_dd")
    private LocalDate custDobYyyyMmDd;
    
    /**
     * FICO Credit Score
     * Corresponds to COBOL: CUST-FICO-CREDIT-SCORE PIC 9(3)
     * Valid range: 300-850
     */
    @Column(name = "cust_fico_credit_score")
    private Integer custFicoCreditScore;
    
    /**
     * One-to-Many relationship with Account
     * A customer can have multiple accounts
     * Requirement: 2.1
     */
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Account> accounts = new ArrayList<>();
    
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
     * Get customer full name
     * 
     * @return Full name in format: FirstName MiddleName LastName
     */
    public String getFullName() {
        StringBuilder fullName = new StringBuilder(custFirstName);
        if (custMiddleName != null && !custMiddleName.trim().isEmpty()) {
            fullName.append(" ").append(custMiddleName);
        }
        fullName.append(" ").append(custLastName);
        return fullName.toString();
    }
    
    /**
     * Get formatted address
     * 
     * @return Complete address with line breaks
     */
    public String getFormattedAddress() {
        StringBuilder address = new StringBuilder();
        if (custAddrLine1 != null && !custAddrLine1.trim().isEmpty()) {
            address.append(custAddrLine1).append("\n");
        }
        if (custAddrLine2 != null && !custAddrLine2.trim().isEmpty()) {
            address.append(custAddrLine2).append("\n");
        }
        if (custAddrLine3 != null && !custAddrLine3.trim().isEmpty()) {
            address.append(custAddrLine3).append("\n");
        }
        if (custAddrStateCd != null || custAddrZip != null) {
            if (custAddrStateCd != null) {
                address.append(custAddrStateCd);
            }
            if (custAddrZip != null) {
                address.append(" ").append(custAddrZip);
            }
        }
        return address.toString().trim();
    }
}
