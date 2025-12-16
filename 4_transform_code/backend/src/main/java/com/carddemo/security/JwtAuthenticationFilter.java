package com.carddemo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * JWT Authentication Filter
 * 
 * Spring Security 過濾器，負責從 HTTP 請求中提取和驗證 JWT Token
 * 對應 COBOL 程式中檢查 COMMAREA 的邏輯
 * 
 * 處理流程：
 * 1. 從 HTTP Authorization Header 提取 JWT Token
 * 2. 驗證 Token 的有效性
 * 3. 從 Token 中提取使用者資訊
 * 4. 設定 Spring Security 的 SecurityContext
 * 
 * Requirements: 7.1
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 過濾器主要邏輯
     * 
     * 對應 COBOL 程式中的 COMMAREA 檢查邏輯
     * 
     * @param request HTTP 請求
     * @param response HTTP 回應
     * @param filterChain 過濾器鏈
     * @throws ServletException Servlet 例外
     * @throws IOException IO 例外
     * 
     * Requirement: 7.1
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        
        try {
            // 1. 從 HTTP Header 提取 JWT Token
            String jwt = extractJwtFromRequest(request);
            
            // 2. 驗證 Token 並設定認證資訊
            if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {
                // 從 Token 提取使用者資訊
                String userId = jwtTokenProvider.getUserIdFromToken(jwt);
                String userType = jwtTokenProvider.getUserTypeFromToken(jwt);
                
                log.debug("JWT Token 驗證成功: userId={}, userType={}", userId, userType);
                
                // 建立 Spring Security 認證物件
                // 對應 COBOL 程式中設定使用者上下文
                UsernamePasswordAuthenticationToken authentication = 
                    createAuthentication(userId, userType, request);
                
                // 設定到 SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authentication);
                
                log.debug("SecurityContext 已設定: userId={}", userId);
            } else {
                log.debug("請求中沒有有效的 JWT Token");
            }
            
        } catch (Exception ex) {
            // 記錄錯誤但不中斷過濾器鏈
            // 讓 Spring Security 的其他機制處理未認證的請求
            log.error("無法設定使用者認證: {}", ex.getMessage());
        }
        
        // 3. 繼續過濾器鏈
        filterChain.doFilter(request, response);
    }

    /**
     * 從 HTTP 請求中提取 JWT Token
     * 
     * 從 Authorization Header 中提取 Bearer Token
     * 格式: "Authorization: Bearer <token>"
     * 
     * @param request HTTP 請求
     * @return JWT Token 字串，如果不存在則回傳 null
     * 
     * Requirement: 7.1
     */
    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        
        // 檢查 Authorization Header 是否存在且格式正確
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            // 移除 "Bearer " 前綴，取得實際的 Token
            String token = bearerToken.substring(7);
            log.debug("從請求中提取 JWT Token: {}...", token.substring(0, Math.min(20, token.length())));
            return token;
        }
        
        log.debug("請求中沒有 Authorization Header 或格式不正確");
        return null;
    }

    /**
     * 建立 Spring Security 認證物件
     * 
     * 根據使用者類型設定對應的權限
     * - "A" (Admin) -> ROLE_ADMIN
     * - "U" (User) -> ROLE_USER
     * 
     * 對應 COBOL 程式中根據 SEC-USR-TYPE 設定權限的邏輯
     * 
     * @param userId 使用者ID
     * @param userType 使用者類型 ("A" or "U")
     * @param request HTTP 請求
     * @return Spring Security 認證物件
     */
    private UsernamePasswordAuthenticationToken createAuthentication(
            String userId, 
            String userType, 
            HttpServletRequest request) {
        
        // 根據使用者類型設定權限
        // 對應 COBOL 程式中的 SEC-USR-TYPE 檢查
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
            new SimpleGrantedAuthority("ROLE_" + ("A".equals(userType) ? "ADMIN" : "USER"))
        );
        
        log.debug("建立認證物件: userId={}, authorities={}", userId, authorities);
        
        // 建立認證物件
        // principal: 使用者ID
        // credentials: null (已經透過 JWT 驗證)
        // authorities: 使用者權限
        UsernamePasswordAuthenticationToken authentication = 
            new UsernamePasswordAuthenticationToken(userId, null, authorities);
        
        // 設定請求詳細資訊（IP 位址等）
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        
        return authentication;
    }

    /**
     * 判斷是否應該跳過此過濾器
     * 
     * 對於公開端點（如登入），可以跳過 JWT 驗證
     * 但目前實作中，我們讓所有請求都經過此過濾器
     * 由 SecurityConfig 決定哪些端點需要認證
     * 
     * @param request HTTP 請求
     * @return false 表示不跳過
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // 目前不跳過任何請求
        // 所有請求都會經過此過濾器
        // 但只有包含有效 JWT Token 的請求才會設定認證資訊
        return false;
    }
}
