package com.carddemo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Create Transaction Request Data Transfer Object
 * 
 * Used for creating new transactions
 * 
 * Requirements: 3.3, 4.5
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request to create a new transaction")
public class CreateTransactionRequestDto {
    
    @NotBlank(message = "Transaction type code is required")
    @Size(max = 2, message = "Transaction type code must be at most 2 characters")
    @Schema(description = "Transaction type code", example = "01", required = true)
    private String tranTypeCd;
    
    @Size(max = 4, message = "Transaction category code must be at most 4 characters")
    @Schema(description = "Transaction category code", example = "5411")
    private String tranCatCd;
    
    @Size(max = 10, message = "Transaction source must be at most 10 characters")
    @Schema(description = "Transaction source", example = "POS")
    private String tranSource;
    
    @Size(max = 100, message = "Transaction description must be at most 100 characters")
    @Schema(description = "Transaction description", example = "Purchase at Store")
    private String tranDesc;
    
    @NotNull(message = "Transaction amount is required")
    @DecimalMin(value = "-999999.99", message = "Transaction amount must be at least -999999.99")
    @DecimalMax(value = "999999.99", message = "Transaction amount must be at most 999999.99")
    @Digits(integer = 8, fraction = 2, message = "Transaction amount must have at most 8 integer digits and 2 decimal places")
    @Schema(description = "Transaction amount (positive for debit, negative for credit)", example = "125.50", required = true)
    private BigDecimal tranAmt;
    
    @NotBlank(message = "Card number is required")
    @Size(min = 16, max = 16, message = "Card number must be exactly 16 characters")
    @Pattern(regexp = "^[0-9]{16}$", message = "Card number must be 16 digits")
    @Schema(description = "Card number", example = "4000123456789010", required = true)
    private String tranCardNum;
    
    @Size(max = 9, message = "Merchant ID must be at most 9 characters")
    @Schema(description = "Merchant ID", example = "MER123456")
    private String tranMerchantId;
    
    @Size(max = 50, message = "Merchant name must be at most 50 characters")
    @Schema(description = "Merchant name", example = "ABC Store")
    private String tranMerchantName;
    
    @Size(max = 50, message = "Merchant city must be at most 50 characters")
    @Schema(description = "Merchant city", example = "New York")
    private String tranMerchantCity;
    
    @Size(max = 10, message = "Merchant ZIP code must be at most 10 characters")
    @Schema(description = "Merchant ZIP code", example = "10001")
    private String tranMerchantZip;
    
    @Schema(description = "Transaction date (defaults to current time if not provided)", example = "2024-12-25T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime tranDate;
    
    @Schema(description = "Transaction original timestamp", example = "2024-12-25T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime tranOrigTs;
}
