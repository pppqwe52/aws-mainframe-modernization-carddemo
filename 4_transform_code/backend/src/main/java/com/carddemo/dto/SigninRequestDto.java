package com.carddemo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SigninRequestDto
 * 
 * 登入請求 DTO，對應 COBOL COSGN00C 程式的輸入參數
 * 包含使用者ID和密碼欄位，並加入 Bean Validation 驗證規則
 * 
 * Requirements: 1.1, 1.9, 1.10, 2.1
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SigninRequestDto {
    
    /**
     * 使用者ID
     * 
     * 對應 COBOL: USERIDI (使用者ID輸入欄位)
     * 驗證規則：
     * - 不可為空白 (對應 COBOL: IF USERIDI = SPACES)
     * - 最大長度 8 字元 (對應 COBOL: PIC X(8))
     * 
     * Requirements: 1.2, 1.9
     */
    @NotBlank(message = "請輸入使用者ID")
    @Size(max = 8, message = "使用者ID不可超過8字元")
    private String userId;
    
    /**
     * 密碼
     * 
     * 對應 COBOL: PASSWDI (密碼輸入欄位)
     * 驗證規則：
     * - 不可為空白 (對應 COBOL: IF PASSWDI = SPACES)
     * - 最大長度 8 字元 (對應 COBOL: PIC X(8))
     * 
     * Requirements: 1.3, 1.10
     */
    @NotBlank(message = "請輸入密碼")
    @Size(max = 8, message = "密碼不可超過8字元")
    private String password;
}
