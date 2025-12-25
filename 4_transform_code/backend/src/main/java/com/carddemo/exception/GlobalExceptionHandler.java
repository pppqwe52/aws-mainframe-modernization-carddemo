package com.carddemo.exception;

import com.carddemo.dto.ApiResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * GlobalExceptionHandler
 * 
 * 全域例外處理器，統一處理應用程式中的各種例外
 * 確保所有 API 回應都符合 ApiResponse 格式
 * 
 * 處理的例外類型：
 * - AuthenticationException: 認證失敗（401）
 * - AccessDeniedException: 授權失敗（403）
 * - ResourceNotFoundException: 資源未找到（404）
 * - MethodArgumentNotValidException: 參數驗證失敗（400）
 * - ConstraintViolationException: 約束驗證失敗（400）
 * - IllegalArgumentException: 非法參數（400）
 * - Exception: 通用例外（500）
 * 
 * Requirements: 2.7, 4.5, 5.3
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    /**
     * 處理認證例外
     * 對應 COBOL 程式中的使用者驗證失敗情況
     * 
     * @param ex 認證例外
     * @return 401 未授權回應
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthenticationException(
            AuthenticationException ex) {
        logger.warn("認證失敗: {}", ex.getMessage());
        
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(ex.getMessage()));
    }
    
    /**
     * 處理授權例外
     * 對應使用者權限不足的情況
     * 
     * @param ex 授權例外
     * @return 403 禁止存取回應
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(
            AccessDeniedException ex) {
        logger.warn("授權失敗: {}", ex.getMessage());
        
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("您沒有權限執行此操作"));
    }
    
    /**
     * 處理資源未找到例外
     * 對應資源不存在的情況
     * 
     * @param ex 資源未找到例外
     * @return 404 未找到回應
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFoundException(
            ResourceNotFoundException ex) {
        logger.warn("資源未找到: {}", ex.getMessage());
        
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }
    
    /**
     * 處理參數驗證例外
     * 對應 Bean Validation 註解驗證失敗的情況
     * 
     * @param ex 參數驗證例外
     * @return 400 錯誤請求回應，包含所有驗證錯誤
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationException(
            MethodArgumentNotValidException ex) {
        logger.warn("參數驗證失敗: {}", ex.getMessage());
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("驗證失敗", errors));
    }
    
    /**
     * 處理約束驗證例外
     * 對應方法參數級別的驗證失敗
     * 
     * @param ex 約束驗證例外
     * @return 400 錯誤請求回應
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleConstraintViolationException(
            ConstraintViolationException ex) {
        logger.warn("約束驗證失敗: {}", ex.getMessage());
        
        Map<String, String> errors = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        ConstraintViolation::getMessage
                ));
        
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("驗證失敗", errors));
    }
    
    /**
     * 處理非法參數例外
     * 對應業務邏輯驗證失敗的情況
     * 
     * @param ex 非法參數例外
     * @return 400 錯誤請求回應
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(
            IllegalArgumentException ex) {
        logger.warn("非法參數: {}", ex.getMessage());
        
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage()));
    }
    
    /**
     * 處理通用例外
     * 捕獲所有未被特定處理器處理的例外
     * 
     * @param ex 通用例外
     * @return 500 伺服器錯誤回應
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        logger.error("未預期的錯誤", ex);
        
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("系統錯誤，請稍後再試"));
    }
}

