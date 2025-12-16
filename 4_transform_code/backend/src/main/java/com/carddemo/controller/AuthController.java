package com.carddemo.controller;

import com.carddemo.dto.ApiResponse;
import com.carddemo.dto.SigninRequestDto;
import com.carddemo.dto.SigninResponseDto;
import com.carddemo.exception.AuthenticationException;
import com.carddemo.service.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * AuthController
 * 
 * 認證控制器，提供使用者登入和登出的 REST API 端點
 * 對應 COBOL CC00 交易（COSGN00C 程式）
 * 
 * API 端點：
 * - POST /api/auth/signin: 使用者登入
 * - POST /api/auth/signout: 使用者登出
 * 
 * Requirements: 1.1, 1.6, 2.8
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "認證", description = "使用者認證相關 API")
public class AuthController {
    
    private final AuthenticationService authenticationService;
    
    /**
     * 使用者登入
     * 
     * 對應 COBOL CC00 交易和 COSGN00C 程式
     * 
     * 處理流程：
     * 1. 接收登入請求（使用者ID和密碼）
     * 2. 驗證請求參數（透過 @Valid 註解觸發 Bean Validation）
     * 3. 呼叫 AuthenticationService 進行認證
     * 4. 回傳包含 JWT Token 的登入結果
     * 
     * @param request 登入請求（包含使用者ID和密碼）
     * @return 登入回應（包含 Token 和使用者資訊）
     * 
     * HTTP 狀態碼：
     * - 200 OK: 登入成功
     * - 400 Bad Request: 參數驗證失敗
     * - 401 Unauthorized: 認證失敗（使用者不存在或密碼錯誤）
     * - 500 Internal Server Error: 系統錯誤
     * 
     * Requirements: 1.1, 1.6
     */
    @PostMapping("/signin")
    @Operation(
        summary = "使用者登入", 
        description = "對應 COSGN00C 程式，驗證使用者身分並產生 JWT Token"
    )
    public ResponseEntity<ApiResponse<SigninResponseDto>> signin(
            @Valid @RequestBody SigninRequestDto request) {
        try {
            log.info("收到登入請求: userId={}", request.getUserId());
            
            // 呼叫認證服務進行登入驗證
            SigninResponseDto response = authenticationService.signin(request);
            
            log.info("登入成功: userId={}, userType={}", 
                response.getUserId(), response.getUserType());
            
            // 回傳成功的 API 回應
            return ResponseEntity.ok(
                ApiResponse.success(response, "登入成功")
            );
            
        } catch (AuthenticationException e) {
            // 認證失敗由 GlobalExceptionHandler 統一處理
            // 這裡重新拋出例外，讓全域處理器捕獲
            throw e;
        }
    }
    
    /**
     * 使用者登出
     * 
     * 對應 COBOL 程式的登出邏輯
     * 
     * 處理流程：
     * 1. 從 Authentication 物件取得使用者ID
     * 2. 呼叫 AuthenticationService 進行登出處理
     * 3. 回傳登出成功訊息
     * 
     * 注意：
     * - 此端點需要認證（透過 JWT Token）
     * - 實際的 Token 清除由前端處理
     * - 後端可在此實作 Token 黑名單機制（未來擴展）
     * 
     * @param authentication Spring Security 認證物件（自動注入）
     * @return 登出成功訊息
     * 
     * HTTP 狀態碼：
     * - 200 OK: 登出成功
     * - 401 Unauthorized: 未認證或 Token 無效
     * 
     * Requirement: 2.8
     */
    @PostMapping("/signout")
    @Operation(
        summary = "使用者登出", 
        description = "清除使用者認證狀態"
    )
    public ResponseEntity<ApiResponse<Void>> signout(Authentication authentication) {
        // 從 Authentication 物件取得使用者ID
        // 如果 authentication 為 null，表示未認證（由 Spring Security 處理）
        String userId = authentication != null ? authentication.getName() : "unknown";
        
        log.info("收到登出請求: userId={}", userId);
        
        // 呼叫認證服務進行登出處理
        authenticationService.signout(userId);
        
        log.info("登出成功: userId={}", userId);
        
        // 回傳成功的 API 回應
        return ResponseEntity.ok(
            ApiResponse.success("登出成功")
        );
    }
}
