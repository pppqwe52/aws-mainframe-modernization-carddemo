package com.carddemo.dto;

import com.carddemo.validation.ValidAmountRange;
import com.carddemo.validation.ValidDateRange;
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
 * Transaction Filter Data Transfer Object
 * 
 * Used for filtering transaction queries
 * 
 * Requirements: 3.1, 4.5
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ValidDateRange(message = "Start date must be before or equal to end date")
@ValidAmountRange(message = "Minimum amount must be less than or equal to maximum amount")
@Schema(description = "Transaction filter criteria")
public class TransactionFilterDto {
    
    @Size(min = 16, max = 16, message = "Card number must be exactly 16 characters")
    @Pattern(regexp = "^[0-9]{16}$", message = "Card number must be 16 digits")
    @Schema(description = "Card number to filter by", example = "4000123456789010")
    private String cardNum;
    
    @Schema(description = "Start date for date range filter", example = "2024-01-01T00:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime startDate;
    
    @Schema(description = "End date for date range filter", example = "2024-12-31T23:59:59")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime endDate;
    
    @Size(max = 2, message = "Transaction type code must be at most 2 characters")
    @Schema(description = "Transaction type code to filter by", example = "01")
    private String tranTypeCd;
    
    @Size(max = 4, message = "Transaction category code must be at most 4 characters")
    @Schema(description = "Transaction category code to filter by", example = "5411")
    private String tranCatCd;
    
    @DecimalMin(value = "-999999.99", message = "Minimum amount must be at least -999999.99")
    @DecimalMax(value = "999999.99", message = "Minimum amount must be at most 999999.99")
    @Schema(description = "Minimum transaction amount", example = "0.00")
    private BigDecimal minAmount;
    
    @DecimalMin(value = "-999999.99", message = "Maximum amount must be at least -999999.99")
    @DecimalMax(value = "999999.99", message = "Maximum amount must be at most 999999.99")
    @Schema(description = "Maximum transaction amount", example = "1000.00")
    private BigDecimal maxAmount;
    
    @Size(max = 9, message = "Merchant ID must be at most 9 characters")
    @Schema(description = "Merchant ID to filter by", example = "MER123456")
    private String merchantId;
    
    @Size(max = 10, message = "Transaction source must be at most 10 characters")
    @Schema(description = "Transaction source to filter by", example = "POS")
    private String source;
    
    @Min(value = 0, message = "Page number must be at least 0")
    @Schema(description = "Page number (0-based)", example = "0")
    private Integer page;
    
    @Min(value = 1, message = "Page size must be at least 1")
    @Max(value = 100, message = "Page size must be at most 100")
    @Schema(description = "Page size", example = "20")
    private Integer pageSize;
    
    @Pattern(regexp = "^(tranId|tranDate|tranAmt|tranTypeCd|tranCardNum)?$", 
             message = "Sort field must be one of: tranId, tranDate, tranAmt, tranTypeCd, tranCardNum")
    @Schema(description = "Sort field", example = "tranDate")
    private String sortBy;
    
    @Pattern(regexp = "^(ASC|DESC)?$", message = "Sort direction must be ASC or DESC")
    @Schema(description = "Sort direction (ASC or DESC)", example = "DESC")
    private String sortDirection;
}
