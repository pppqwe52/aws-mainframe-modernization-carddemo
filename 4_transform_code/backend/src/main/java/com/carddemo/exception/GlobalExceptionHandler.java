package com.carddemo.exception;

import com.carddemo.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * GlobalExceptionHandler
 * 
 * 全域例外處理器，統一處理應用程式中的各種例外
 * 確保所有 API 回應都符合 ApiResponse 格式
 * 
 * 處理的例外類型：
 * - AuthenticationException: 認證失敗（401）
 * - MethodArgumentNotValidException: 參數驗證失敗（400）
 * - Exception: 通用例外（500）
 * 
 * Requirements: 2.7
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
