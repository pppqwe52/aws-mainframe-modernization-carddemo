package com.carddemo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Data Transfer Object for Account
 * 
 * Requirements: 2.1, 2.3, 4.5
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Account information")
public class AccountDto implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @NotBlank(message = "Account ID is required", groups = CreateValidation.class)
    @Size(max = 11, message = "Account ID must be at most 11 characters")
    @Pattern(regexp = "^[0-9]{11}$", message = "Account ID must be 11 digits")
    @Schema(description = "Account ID", example = "00000000001", required = true)
    private String acctId;
    
    @NotNull(message = "Account active status is required")
    @Pattern(regexp = "^[YN]$", message = "Account active status must be Y or N")
    @Schema(description = "Account active status (Y/N)", example = "Y", required = true)
    private String acctActiveStatus;
    
    @NotNull(message = "Current balance is required")
    @DecimalMin(value = "-999999.99", message = "Current balance must be at least -999999.99")
    @DecimalMax(value = "999999.99", message = "Current balance must be at most 999999.99")
    @Digits(integer = 8, fraction = 2, message = "Current balance must have at most 8 integer digits and 2 decimal places")
    @Schema(description = "Current balance", example = "1500.00", required = true)
    private BigDecimal acctCurrBal;
    
    @NotNull(message = "Credit limit is required")
    @DecimalMin(value = "0.00", message = "Credit limit must be at least 0.00")
    @DecimalMax(value = "999999.99", message = "Credit limit must be at most 999999.99")
    @Digits(integer = 8, fraction = 2, message = "Credit limit must have at most 8 integer digits and 2 decimal places")
    @Schema(description = "Credit limit", example = "5000.00", required = true)
    private BigDecimal acctCreditLimit;
    
    @NotNull(message = "Cash credit limit is required")
    @DecimalMin(value = "0.00", message = "Cash credit limit must be at least 0.00")
    @DecimalMax(value = "999999.99", message = "Cash credit limit must be at most 999999.99")
    @Digits(integer = 8, fraction = 2, message = "Cash credit limit must have at most 8 integer digits and 2 decimal places")
    @Schema(description = "Cash credit limit", example = "1000.00", required = true)
    private BigDecimal acctCashCreditLimit;
    
    @NotNull(message = "Account open date is required")
    @PastOrPresent(message = "Account open date must be in the past or present")
    @Schema(description = "Account open date", example = "2024-01-01", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate acctOpenDate;
    
    @NotNull(message = "Account expiration date is required")
    @Future(message = "Account expiration date must be in the future")
    @Schema(description = "Account expiration date", example = "2027-01-01", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate acctExpirationDate;
    
    @Schema(description = "Account reissue date", example = "2026-01-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonSerialize(using = LocalDateSerializer.class)
    @JsonDeserialize(using = LocalDateDeserializer.class)
    private LocalDate acctReissueDate;
    
    @NotNull(message = "Current cycle credit is required")
    @DecimalMin(value = "0.00", message = "Current cycle credit must be at least 0.00")
    @DecimalMax(value = "999999.99", message = "Current cycle credit must be at most 999999.99")
    @Digits(integer = 8, fraction = 2, message = "Current cycle credit must have at most 8 integer digits and 2 decimal places")
    @Schema(description = "Current cycle credit", example = "0.00", required = true)
    private BigDecimal acctCurrCycCredit;
    
    @NotNull(message = "Current cycle debit is required")
    @DecimalMin(value = "0.00", message = "Current cycle debit must be at least 0.00")
    @DecimalMax(value = "999999.99", message = "Current cycle debit must be at most 999999.99")
    @Digits(integer = 8, fraction = 2, message = "Current cycle debit must have at most 8 integer digits and 2 decimal places")
    @Schema(description = "Current cycle debit", example = "0.00", required = true)
    private BigDecimal acctCurrCycDebit;
    
    @NotBlank(message = "Account group ID is required")
    @Size(max = 10, message = "Account group ID must be at most 10 characters")
    @Schema(description = "Account group ID", example = "GRP001", required = true)
    private String acctGroupId;
    
    @Schema(description = "Customer information")
    private CustomerDto customer;
    
    @Schema(description = "Associated cards")
    private List<CardDto> cards;
    
    /**
     * Validation group for create operations
     */
    public interface CreateValidation {}
}
