package com.carddemo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SigninResponseDto
 * 
 * 登入回應 DTO，對應 COBOL COSGN00C 程式的輸出結果
 * 包含 JWT Token、使用者資訊和使用者類型
 * 
 * 取代 COBOL COMMAREA (COCOM01Y.cpy) 的功能，
 * 使用 JWT Token 在前後端之間傳遞使用者認證資訊
 * 
 * Requirements: 1.1, 1.6, 2.3
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SigninResponseDto {
    
    /**
     * JWT Token
     * 
     * 取代 COBOL COMMAREA 的功能，用於在前後端之間傳遞認證資訊
     * Token 包含使用者ID、使用者類型和過期時間
     * 有效期限：24 小時
     * 
     * Requirements: 1.6, 2.3, 2.4
     */
    private String token;
    
    /**
     * 使用者ID
     * 
     * 對應 COBOL: CDEMO-USER-ID (COMMAREA 中的使用者ID)
     * 用於前端顯示和識別使用者
     */
    private String userId;
    
    /**
     * 使用者名稱
     * 
     * 對應 COBOL: SEC-USR-FNAME (使用者名字)
     * 用於前端顯示歡迎訊息
     */
    private String userName;
    
    /**
     * 使用者類型
     * 
     * 對應 COBOL: CDEMO-USER-TYPE (COMMAREA 中的使用者類型)
     * 可能的值：
     * - "A" = Admin (管理員)
     * - "U" = User (一般使用者)
     * 
     * 用於前端判斷使用者權限和顯示對應的選單選項
     * 
     * Requirements: 1.7, 1.8
     */
    private String userType;
}
