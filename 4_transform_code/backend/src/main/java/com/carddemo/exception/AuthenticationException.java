package com.carddemo.exception;

/**
 * AuthenticationException
 * 
 * 認證失敗例外，當使用者登入驗證失敗時拋出
 * 對應 COBOL 程式中的認證錯誤情況
 * 
 * 使用情境：
 * - 使用者ID不存在
 * - 密碼錯誤
 * - 使用者狀態異常
 * 
 * Requirements: 1.4, 1.5, 2.7
 */
public class AuthenticationException extends RuntimeException {
    
    /**
     * 建立認證例外
     * 
     * @param message 錯誤訊息
     */
    public AuthenticationException(String message) {
        super(message);
    }
    
    /**
     * 建立認證例外（包含原因）
     * 
     * @param message 錯誤訊息
     * @param cause 原始例外
     */
    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
