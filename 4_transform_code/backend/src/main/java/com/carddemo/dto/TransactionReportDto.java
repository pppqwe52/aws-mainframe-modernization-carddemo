package com.carddemo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Transaction Report Data Transfer Object
 * 
 * Used for generating transaction reports with summary statistics
 * 
 * Requirements: 3.2
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Transaction report with summary statistics")
public class TransactionReportDto {
    
    @Schema(description = "Report generation timestamp")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime reportDate;
    
    @Schema(description = "Start date of report period")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime startDate;
    
    @Schema(description = "End date of report period")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime endDate;
    
    @Schema(description = "Card number (if filtered by card)")
    private String cardNum;
    
    @Schema(description = "Total number of transactions")
    private Long totalTransactions;
    
    @Schema(description = "Total transaction amount")
    private BigDecimal totalAmount;
    
    @Schema(description = "Total debit amount")
    private BigDecimal totalDebitAmount;
    
    @Schema(description = "Total credit amount")
    private BigDecimal totalCreditAmount;
    
    @Schema(description = "Number of debit transactions")
    private Long debitCount;
    
    @Schema(description = "Number of credit transactions")
    private Long creditCount;
    
    @Schema(description = "Average transaction amount")
    private BigDecimal averageAmount;
    
    @Schema(description = "Minimum transaction amount")
    private BigDecimal minAmount;
    
    @Schema(description = "Maximum transaction amount")
    private BigDecimal maxAmount;
    
    @Schema(description = "List of transactions in the report")
    private List<TransactionDto> transactions;
    
    @Schema(description = "Summary by transaction type")
    private List<TransactionTypeSummary> typeSummaries;
    
    @Schema(description = "Summary by transaction category")
    private List<TransactionCategorySummary> categorySummaries;
    
    /**
     * Transaction Type Summary
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Summary statistics by transaction type")
    public static class TransactionTypeSummary {
        @Schema(description = "Transaction type code")
        private String tranTypeCd;
        
        @Schema(description = "Number of transactions")
        private Long count;
        
        @Schema(description = "Total amount")
        private BigDecimal totalAmount;
        
        @Schema(description = "Average amount")
        private BigDecimal averageAmount;
    }
    
    /**
     * Transaction Category Summary
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Summary statistics by transaction category")
    public static class TransactionCategorySummary {
        @Schema(description = "Transaction category code")
        private String tranCatCd;
        
        @Schema(description = "Number of transactions")
        private Long count;
        
        @Schema(description = "Total amount")
        private BigDecimal totalAmount;
        
        @Schema(description = "Average amount")
        private BigDecimal averageAmount;
    }
}
