package com.carddemo.controller;

import com.carddemo.dto.*;
import com.carddemo.exception.ResourceNotFoundException;
import com.carddemo.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * TransactionController
 * 
 * REST API controller for transaction management operations
 * Replaces COBOL programs: COTRN00C, COTRN01C, COTRN02C (Transaction processing)
 * 
 * Requirements:
 * - 3.1: Transaction filtering by date, account, and type
 * - 3.2: Transaction sorting and reporting
 * - 3.3: Atomic transaction creation with balance update
 * - 5.1: RESTful API design
 * - 5.2: Consistent response format
 */
@RestController
@RequestMapping("/v1/transactions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Transaction Management", description = "APIs for managing credit card transactions")
@SecurityRequirement(name = "JWT Authentication")
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * Get transactions with filters and pagination
     * 
     * Replaces COBOL: COTRN00C transaction list display
     * 
     * @param cardNum Card number filter (optional)
     * @param startDate Start date filter (optional)
     * @param endDate End date filter (optional)
     * @param tranTypeCd Transaction type filter (optional)
     * @param tranCatCd Transaction category filter (optional)
     * @param minAmount Minimum amount filter (optional)
     * @param maxAmount Maximum amount filter (optional)
     * @param page Page number (0-indexed)
     * @param size Page size
     * @param sortBy Sort field
     * @param sortDirection Sort direction (ASC or DESC)
     * @return Paginated list of transactions
     * 
     * Requirement: 3.1 - Transaction filtering
     */
    @GetMapping
    @Operation(
        summary = "Get transactions",
        description = "Retrieve a paginated list of transactions with optional filtering by card, date range, type, category, and amount"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved transactions",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTransactions(
            @Parameter(description = "Card number", example = "4000123456789010")
            @RequestParam(required = false) String cardNum,
            
            @Parameter(description = "Start date (ISO format)", example = "2024-01-01T00:00:00")
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "End date (ISO format)", example = "2024-12-31T23:59:59")
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            
            @Parameter(description = "Transaction type code", example = "01")
            @RequestParam(required = false) String tranTypeCd,
            
            @Parameter(description = "Transaction category code", example = "5411")
            @RequestParam(required = false) String tranCatCd,
            
            @Parameter(description = "Minimum amount", example = "0.00")
            @RequestParam(required = false) BigDecimal minAmount,
            
            @Parameter(description = "Maximum amount", example = "1000.00")
            @RequestParam(required = false) BigDecimal maxAmount,
            
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Page size", example = "20")
            @RequestParam(defaultValue = "20") int size,
            
            @Parameter(description = "Sort field", example = "tranDate")
            @RequestParam(defaultValue = "tranDate") String sortBy,
            
            @Parameter(description = "Sort direction", example = "DESC")
            @RequestParam(defaultValue = "DESC") String sortDirection) {
        
        log.info("GET /api/v1/transactions - cardNum: {}, startDate: {}, endDate: {}, page: {}, size: {}", 
                cardNum, startDate, endDate, page, size);
        
        TransactionFilterDto filterDto = TransactionFilterDto.builder()
                .cardNum(cardNum)
                .startDate(startDate)
                .endDate(endDate)
                .tranTypeCd(tranTypeCd)
                .tranCatCd(tranCatCd)
                .minAmount(minAmount)
                .maxAmount(maxAmount)
                .page(page)
                .pageSize(size)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();
        
        Page<TransactionDto> transactionPage = transactionService.getTransactions(filterDto);
        
        Map<String, Object> response = new HashMap<>();
        response.put("transactions", transactionPage.getContent());
        response.put("currentPage", transactionPage.getNumber());
        response.put("totalItems", transactionPage.getTotalElements());
        response.put("totalPages", transactionPage.getTotalPages());
        
        return ResponseEntity.ok(ApiResponse.success(response, "交易列表查詢成功"));
    }

    /**
     * Get transaction by ID
     * 
     * Replaces COBOL: COTRN01C transaction detail display
     * 
     * @param id Transaction ID
     * @return Transaction details
     * 
     * Requirement: 3.1
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Get transaction by ID",
        description = "Retrieve detailed information for a specific transaction"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved transaction",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Transaction not found"
        )
    })
    public ResponseEntity<ApiResponse<TransactionDto>> getTransactionById(
            @Parameter(description = "Transaction ID", example = "TXN0000000000001")
            @PathVariable String id) {
        
        log.info("GET /api/v1/transactions/{}", id);
        
        TransactionDto transaction = transactionService.getTransactionById(id);
        
        if (transaction == null) {
            throw new ResourceNotFoundException("交易不存在: " + id);
        }
        
        return ResponseEntity.ok(ApiResponse.success(transaction, "交易查詢成功"));
    }

    /**
     * Create new transaction
     * 
     * Replaces COBOL: COTRN02C transaction creation
     * 
     * This endpoint creates a new transaction and atomically updates the account balance.
     * Either both operations succeed or both fail (transactional integrity).
     * 
     * @param requestDto Transaction creation request
     * @return Created transaction
     * 
     * Requirement: 3.3 - Atomic transaction creation with balance update
     */
    @PostMapping
    @Operation(
        summary = "Create new transaction",
        description = "Create a new transaction and update account balance atomically. " +
                     "Positive amounts are debits (charges), negative amounts are credits (payments/refunds)."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Transaction created successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid input data"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Card or account not found"
        )
    })
    public ResponseEntity<ApiResponse<TransactionDto>> createTransaction(
            @Valid @RequestBody CreateTransactionRequestDto requestDto) {
        
        log.info("POST /api/v1/transactions - Creating transaction for card: {}, amount: {}", 
                requestDto.getTranCardNum(), requestDto.getTranAmt());
        
        TransactionDto createdTransaction = transactionService.createTransaction(requestDto);
        
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(createdTransaction, "交易建立成功"));
    }

    /**
     * Generate transaction report
     * 
     * Replaces COBOL: CORPT00C transaction reporting
     * 
     * @param cardNum Card number filter (optional)
     * @param startDate Start date filter (optional)
     * @param endDate End date filter (optional)
     * @param tranTypeCd Transaction type filter (optional)
     * @param tranCatCd Transaction category filter (optional)
     * @param minAmount Minimum amount filter (optional)
     * @param maxAmount Maximum amount filter (optional)
     * @return Transaction report with summary statistics
     * 
     * Requirement: 3.2 - Transaction reporting
     */
    @GetMapping("/report")
    @Operation(
        summary = "Generate transaction report",
        description = "Generate a comprehensive transaction report with summary statistics, " +
                     "including totals by type and category"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Report generated successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<TransactionReportDto>> generateReport(
            @Parameter(description = "Card number", example = "4000123456789010")
            @RequestParam(required = false) String cardNum,
            
            @Parameter(description = "Start date (ISO format)", example = "2024-01-01T00:00:00")
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            
            @Parameter(description = "End date (ISO format)", example = "2024-12-31T23:59:59")
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            
            @Parameter(description = "Transaction type code", example = "01")
            @RequestParam(required = false) String tranTypeCd,
            
            @Parameter(description = "Transaction category code", example = "5411")
            @RequestParam(required = false) String tranCatCd,
            
            @Parameter(description = "Minimum amount", example = "0.00")
            @RequestParam(required = false) BigDecimal minAmount,
            
            @Parameter(description = "Maximum amount", example = "1000.00")
            @RequestParam(required = false) BigDecimal maxAmount) {
        
        log.info("GET /api/v1/transactions/report - cardNum: {}, startDate: {}, endDate: {}", 
                cardNum, startDate, endDate);
        
        TransactionFilterDto filterDto = TransactionFilterDto.builder()
                .cardNum(cardNum)
                .startDate(startDate)
                .endDate(endDate)
                .tranTypeCd(tranTypeCd)
                .tranCatCd(tranCatCd)
                .minAmount(minAmount)
                .maxAmount(maxAmount)
                .build();
        
        TransactionReportDto report = transactionService.generateReport(filterDto);
        
        return ResponseEntity.ok(ApiResponse.success(report, "交易報表產生成功"));
    }
}
