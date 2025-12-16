package com.carddemo.service;

import com.carddemo.dto.SigninRequestDto;
import com.carddemo.dto.SigninResponseDto;
import com.carddemo.entity.UserSecurity;
import com.carddemo.exception.AuthenticationException;
import com.carddemo.repository.UserSecurityRepository;
import com.carddemo.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AuthenticationService
 * 
 * 認證服務，處理使用者登入和登出邏輯
 * 對應 COBOL COSGN00C 程式的業務邏輯
 * 
 * 主要功能：
 * 1. 使用者登入驗證（對應 PROCESS-ENTER-KEY 段落）
 * 2. JWT Token 產生（取代 COMMAREA）
 * 3. 使用者登出處理
 * 
 * Requirements: 1.2, 1.3, 1.4, 1.5, 1.6, 2.8
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {
    
    private final UserSecurityRepository userSecurityRepository;
    private final JwtTokenProvider jwtTokenProvider;
    
    /**
     * 使用者登入
     * 
     * 對應 COBOL COSGN00C 程式的 PROCESS-ENTER-KEY 段落
     * 
     * 處理流程：
     * 1. 驗證必填欄位（對應 COBOL 空白檢查）
     * 2. 讀取使用者資料（對應 READ-USER-SEC-FILE）
     * 3. 驗證使用者類型（對應 SEC-USR-TYPE 檢查）
     * 4. 產生 JWT Token（取代 COMMAREA）
     * 5. 回傳登入結果
     * 
     * @param request 登入請求（包含使用者ID和密碼）
     * @return 登入回應（包含 Token 和使用者資訊）
     * @throws AuthenticationException 當認證失敗時
     * 
     * Requirements: 1.2, 1.3, 1.4, 1.5, 1.6
     */
    public SigninResponseDto signin(SigninRequestDto request) {
        log.info("使用者登入請求: userId={}", request.getUserId());
        
        // 1. 驗證必填欄位 (對應 COBOL 空白檢查)
        // Requirement 1.2: 使用者ID不可為空
        // Requirement 1.3: 密碼不可為空
        validateSigninRequest(request);
        
        // 2. 讀取使用者資料 (對應 READ-USER-SEC-FILE)
        // 對應 COBOL: EXEC CICS READ FILE('USRSEC') INTO(SEC-USER-DATA)
        // Requirement 1.4: 檢查使用者是否存在
        // Requirement 1.5: 驗證密碼是否正確
        UserSecurity user = userSecurityRepository
            .findBySecUsrIdAndSecUsrPwd(request.getUserId(), request.getPassword())
            .orElseThrow(() -> {
                log.warn("登入失敗: 使用者ID或密碼錯誤 - userId={}", request.getUserId());
                return new AuthenticationException("使用者ID或密碼錯誤");
            });
        
        // 3. 驗證使用者類型 (對應 SEC-USR-TYPE 檢查)
        // 確保使用者類型為有效值 (A 或 U)
        if (user.getSecUsrType() != UserSecurity.UserType.A && 
            user.getSecUsrType() != UserSecurity.UserType.U) {
            log.error("使用者狀態異常: userId={}, userType={}", 
                user.getSecUsrId(), user.getSecUsrType());
            throw new AuthenticationException("使用者狀態異常");
        }
        
        // 4. 產生 JWT Token (取代 COMMAREA)
        // 對應 COBOL: MOVE USER-ID TO CDEMO-USER-ID
        //           MOVE USER-TYPE TO CDEMO-USER-TYPE
        // Requirement 1.6: 產生包含使用者資訊的 JWT Token
        String token = jwtTokenProvider.generateToken(
            user.getSecUsrId(), 
            user.getSecUsrType().name()
        );
        
        log.info("使用者登入成功: userId={}, userType={}", 
            user.getSecUsrId(), user.getSecUsrType());
        
        // 5. 回傳登入結果
        return SigninResponseDto.builder()
            .token(token)
            .userId(user.getSecUsrId())
            .userName(user.getSecUsrFname())
            .userType(user.getSecUsrType().name())
            .build();
    }
    
    /**
     * 驗證登入請求
     * 
     * 對應 COBOL 程式中的空白檢查邏輯：
     * - IF USERIDI = SPACES THEN 顯示錯誤訊息
     * - IF PASSWDI = SPACES THEN 顯示錯誤訊息
     * 
     * @param request 登入請求
     * @throws AuthenticationException 當驗證失敗時
     * 
     * Requirements: 1.2, 1.3
     */
    private void validateSigninRequest(SigninRequestDto request) {
        // Requirement 1.2: 使用者ID不可為空
        if (request.getUserId() == null || request.getUserId().trim().isEmpty()) {
            log.warn("登入驗證失敗: 使用者ID為空");
            throw new AuthenticationException("請輸入使用者ID");
        }
        
        // Requirement 1.3: 密碼不可為空
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            log.warn("登入驗證失敗: 密碼為空");
            throw new AuthenticationException("請輸入密碼");
        }
    }
    
    /**
     * 使用者登出
     * 
     * 對應 COBOL 程式的登出邏輯
     * 清除使用者的認證狀態
     * 
     * 注意：JWT Token 是無狀態的，實際的 Token 失效由前端處理
     * 如需實作 Token 黑名單機制，可在此方法中加入相關邏輯
     * 
     * @param userId 使用者ID
     * 
     * Requirement: 2.8
     */
    public void signout(String userId) {
        log.info("使用者登出: userId={}", userId);
        
        // 未來可在此實作 Token 黑名單機制
        // 例如：將 Token 加入 Redis 黑名單，直到 Token 過期
        
        // 目前 JWT Token 是無狀態的，登出主要由前端處理：
        // 1. 清除 localStorage 中的 Token
        // 2. 清除 Zustand store 中的使用者狀態
        // 3. 導向登入頁面
    }
}
