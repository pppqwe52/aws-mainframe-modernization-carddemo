package com.carddemo.controller;

import com.carddemo.dto.AccountDto;
import com.carddemo.dto.ApiResponse;
import com.carddemo.dto.CardDto;
import com.carddemo.exception.ResourceNotFoundException;
import com.carddemo.service.AccountService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AccountController
 * 
 * REST API controller for account management operations
 * Replaces COBOL programs: COACTVWC (Account View), COACTUPC (Account Update)
 * 
 * Requirements:
 * - 2.1: Account retrieval with associated data
 * - 2.4: Pagination support
 * - 5.1: RESTful API design
 * - 5.2: Consistent response format
 */
@RestController
@RequestMapping("/v1/accounts")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Account Management", description = "APIs for managing credit card accounts")
@SecurityRequirement(name = "JWT Authentication")
public class AccountController {

    private final AccountService accountService;

    /**
     * Get paginated list of accounts
     * 
     * Replaces COBOL: COACTVWC account list display
     * 
     * @param page Page number (0-indexed)
     * @param size Page size
     * @return Paginated list of accounts
     */
    @GetMapping
    @Operation(
        summary = "Get all accounts",
        description = "Retrieve a paginated list of all accounts with optional filtering"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved accounts",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        )
    })
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAccounts(
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size) {
        
        log.info("GET /api/v1/accounts - page: {}, size: {}", page, size);
        
        Page<AccountDto> accountPage = accountService.getAccounts(page, size);
        
        Map<String, Object> response = new HashMap<>();
        response.put("accounts", accountPage.getContent());
        response.put("currentPage", accountPage.getNumber());
        response.put("totalItems", accountPage.getTotalElements());
        response.put("totalPages", accountPage.getTotalPages());
        
        return ResponseEntity.ok(ApiResponse.success(response, "帳戶列表查詢成功"));
    }

    /**
     * Get account by ID
     * 
     * Replaces COBOL: COACTVWC account detail display
     * 
     * @param id Account ID
     * @return Account details
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Get account by ID",
        description = "Retrieve detailed information for a specific account including associated cards"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved account",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Account not found"
        )
    })
    public ResponseEntity<ApiResponse<AccountDto>> getAccountById(
            @Parameter(description = "Account ID", example = "00000000001")
            @PathVariable String id) {
        
        log.info("GET /api/v1/accounts/{}", id);
        
        AccountDto account = accountService.getAccountById(id);
        
        if (account == null) {
            throw new ResourceNotFoundException("帳戶不存在: " + id);
        }
        
        return ResponseEntity.ok(ApiResponse.success(account, "帳戶查詢成功"));
    }

    /**
     * Create new account
     * 
     * Replaces COBOL: Account creation logic
     * 
     * @param accountDto Account data
     * @return Created account
     */
    @PostMapping
    @Operation(
        summary = "Create new account",
        description = "Create a new credit card account"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Account created successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid input data"
        )
    })
    public ResponseEntity<ApiResponse<AccountDto>> createAccount(
            @Valid @RequestBody AccountDto accountDto) {
        
        log.info("POST /api/v1/accounts - Creating account: {}", accountDto.getAcctId());
        
        AccountDto createdAccount = accountService.createAccount(accountDto);
        
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(createdAccount, "帳戶建立成功"));
    }

    /**
     * Update existing account
     * 
     * Replaces COBOL: COACTUPC account update
     * 
     * @param id Account ID
     * @param accountDto Updated account data
     * @return Updated account
     */
    @PutMapping("/{id}")
    @Operation(
        summary = "Update account",
        description = "Update an existing account's information"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Account updated successfully",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Account not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid input data"
        )
    })
    public ResponseEntity<ApiResponse<AccountDto>> updateAccount(
            @Parameter(description = "Account ID", example = "00000000001")
            @PathVariable String id,
            @Valid @RequestBody AccountDto accountDto) {
        
        log.info("PUT /api/v1/accounts/{} - Updating account", id);
        
        AccountDto updatedAccount = accountService.updateAccount(id, accountDto);
        
        if (updatedAccount == null) {
            throw new ResourceNotFoundException("帳戶不存在: " + id);
        }
        
        return ResponseEntity.ok(ApiResponse.success(updatedAccount, "帳戶更新成功"));
    }

    /**
     * Delete account (soft delete)
     * 
     * Replaces COBOL: Account deletion logic
     * 
     * @param id Account ID
     * @return Success message
     */
    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete account",
        description = "Soft delete an account by setting its status to inactive"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Account deleted successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Account not found"
        )
    })
    public ResponseEntity<ApiResponse<Void>> deleteAccount(
            @Parameter(description = "Account ID", example = "00000000001")
            @PathVariable String id) {
        
        log.info("DELETE /api/v1/accounts/{} - Deleting account", id);
        
        boolean deleted = accountService.deleteAccount(id);
        
        if (!deleted) {
            throw new ResourceNotFoundException("帳戶不存在: " + id);
        }
        
        return ResponseEntity.ok(ApiResponse.success(null, "帳戶刪除成功"));
    }

    /**
     * Get cards for a specific account
     * 
     * Replaces COBOL: Card list display for account
     * 
     * @param id Account ID
     * @return List of cards
     */
    @GetMapping("/{id}/cards")
    @Operation(
        summary = "Get account cards",
        description = "Retrieve all cards associated with a specific account"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved cards",
            content = @Content(schema = @Schema(implementation = ApiResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Account not found"
        )
    })
    public ResponseEntity<ApiResponse<List<CardDto>>> getAccountCards(
            @Parameter(description = "Account ID", example = "00000000001")
            @PathVariable String id) {
        
        log.info("GET /api/v1/accounts/{}/cards", id);
        
        // First verify account exists
        AccountDto account = accountService.getAccountById(id);
        if (account == null) {
            throw new ResourceNotFoundException("帳戶不存在: " + id);
        }
        
        List<CardDto> cards = accountService.getCardsByAccountId(id);
        
        return ResponseEntity.ok(ApiResponse.success(cards, "卡片列表查詢成功"));
    }
}
