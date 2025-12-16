package com.carddemo.controller;

import com.carddemo.dto.ApiResponse;
import com.carddemo.dto.MenuOptionDto;
import com.carddemo.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * MenuController
 * 
 * 選單控制器，提供主選單選項的 REST API 端點
 * 對應 COBOL CM00 交易（COMEN01C 程式）
 * 
 * API 端點：
 * - GET /api/menu/options: 取得選單選項清單
 * 
 * Requirements: 4.2
 */
@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "選單", description = "主選單相關 API")
public class MenuController {
    
    private final MenuService menuService;
    
    /**
     * 取得選單選項清單
     * 
     * 對應 COBOL CM00 交易和 COMEN01C 程式
     * 
     * 處理流程：
     * 1. 從 Authentication 物件取得使用者類型
     * 2. 呼叫 MenuService 取得過濾後的選單選項
     * 3. 回傳選單選項清單
     * 
     * 權限控制：
     * - 需要認證（透過 JWT Token）
     * - 一般使用者 (USER) 和管理員 (ADMIN) 都可以存取
     * - 但回傳的選單選項會根據使用者類型過濾
     * 
     * 選單過濾邏輯：
     * - 管理員 (A): 顯示所有選單選項
     * - 一般使用者 (U): 只顯示標記為 "U" 的選項
     * 
     * @param authentication Spring Security 認證物件（自動注入）
     * @return 選單選項清單
     * 
     * HTTP 狀態碼：
     * - 200 OK: 成功取得選單選項
     * - 401 Unauthorized: 未認證或 Token 無效
     * 
     * Requirements: 4.2, 4.3, 4.4
     */
    @GetMapping("/options")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(
        summary = "取得選單選項", 
        description = "對應 COMEN01C 程式，根據使用者權限回傳可用的選單選項",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<ApiResponse<List<MenuOptionDto>>> getMenuOptions(
            Authentication authentication) {
        
        // 從 Authentication 物件取得使用者類型
        // 使用者類型儲存在 JWT Token 的 authorities 中
        String userType = extractUserType(authentication);
        
        log.info("收到選單選項請求: userId={}, userType={}", 
            authentication.getName(), userType);
        
        // 呼叫選單服務取得過濾後的選單選項
        List<MenuOptionDto> options = menuService.getMenuOptions(userType);
        
        log.info("選單選項回傳成功: userId={}, optionCount={}", 
            authentication.getName(), options.size());
        
        // 回傳成功的 API 回應
        return ResponseEntity.ok(
            ApiResponse.success(options, "取得選單成功")
        );
    }
    
    /**
     * 從 Authentication 物件提取使用者類型
     * 
     * 使用者類型儲存在 JWT Token 中，並透過 Spring Security 
     * 轉換為 GrantedAuthority
     * 
     * 權限格式：
     * - ROLE_ADMIN: 管理員 (對應使用者類型 "A")
     * - ROLE_USER: 一般使用者 (對應使用者類型 "U")
     * 
     * @param authentication Spring Security 認證物件
     * @return 使用者類型 ("A" 或 "U")
     */
    private String extractUserType(Authentication authentication) {
        // 檢查是否有 ADMIN 權限
        boolean isAdmin = authentication.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        
        // 回傳對應的使用者類型
        // ROLE_ADMIN -> "A" (Admin)
        // ROLE_USER -> "U" (User)
        return isAdmin ? "A" : "U";
    }
}
