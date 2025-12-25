package com.carddemo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction Data Transfer Object
 * 
 * Used for transferring transaction data between layers
 * 
 * Requirements: 3.1, 5.1
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Transaction information")
public class TransactionDto {
    
    @Schema(description = "Transaction ID", example = "TXN0000000000001")
    private String tranId;
    
    @Schema(description = "Transaction type code", example = "01")
    private String tranTypeCd;
    
    @Schema(description = "Transaction category code", example = "5411")
    private String tranCatCd;
    
    @Schema(description = "Transaction source", example = "POS")
    private String tranSource;
    
    @Schema(description = "Transaction description", example = "Purchase at Store")
    private String tranDesc;
    
    @Schema(description = "Transaction amount", example = "125.50")
    private BigDecimal tranAmt;
    
    @Schema(description = "Card number", example = "4000123456789010")
    private String tranCardNum;
    
    @Schema(description = "Merchant ID", example = "MER123456")
    private String tranMerchantId;
    
    @Schema(description = "Merchant name", example = "ABC Store")
    private String tranMerchantName;
    
    @Schema(description = "Merchant city", example = "New York")
    private String tranMerchantCity;
    
    @Schema(description = "Merchant ZIP code", example = "10001")
    private String tranMerchantZip;
    
    @Schema(description = "Transaction date", example = "2024-12-25T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime tranDate;
    
    @Schema(description = "Transaction original timestamp", example = "2024-12-25T10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime tranOrigTs;
    
    @Schema(description = "Transaction processing timestamp", example = "2024-12-25T10:30:05")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime tranProcTs;
    
    @Schema(description = "Merchant location (city, ZIP)", example = "New York, 10001")
    private String merchantLocation;
    
    @Schema(description = "Absolute amount value", example = "125.50")
    private BigDecimal absoluteAmount;
    
    @Schema(description = "Is debit transaction", example = "true")
    private Boolean isDebit;
    
    @Schema(description = "Is credit transaction", example = "false")
    private Boolean isCredit;
}
