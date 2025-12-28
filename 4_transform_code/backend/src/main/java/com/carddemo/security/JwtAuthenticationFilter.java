package com.carddemo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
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
 * Spring Security filter that extracts and validates JWT tokens from httpOnly cookies
 * Corresponds to COBOL COMMAREA validation logic
 * 
 * Processing flow:
 * 1. Extract JWT Token from httpOnly cookie
 * 2. Validate token validity
 * 3. Extract user information from token
 * 4. Set up Spring Security SecurityContext
 * 
 * Requirements: 1.3
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    
    private static final String JWT_COOKIE_NAME = "accessToken";

    /**
     * Main filter logic
     * 
     * Corresponds to COMMAREA validation logic in COBOL programs
     * 
     * @param request HTTP request
     * @param response HTTP response
     * @param filterChain Filter chain
     * @throws ServletException Servlet exception
     * @throws IOException IO exception
     * 
     * Requirement: 1.3
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        
        try {
            // 1. Extract JWT Token from httpOnly cookie or Authorization header
            String jwt = extractJwtFromRequest(request);
            
            // 2. Validate token and set authentication information
            if (StringUtils.hasText(jwt)) {
                if (jwtTokenProvider.validateToken(jwt)) {
                    // Extract user information from token
                    String userId = jwtTokenProvider.getUserIdFromToken(jwt);
                    String userType = jwtTokenProvider.getUserTypeFromToken(jwt);
                    
                    log.debug("JWT Token validation successful: userId={}, userType={}", userId, userType);
                    
                    // Create Spring Security authentication object
                    // Corresponds to setting user context in COBOL programs
                    UsernamePasswordAuthenticationToken authentication = 
                        createAuthentication(userId, userType, request);
                    
                    // Set to SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    
                    log.debug("SecurityContext set: userId={}", userId);
                } else {
                    // Token exists but is invalid
                    log.warn("Invalid or expired JWT token in request");
                    // Clear any existing authentication
                    SecurityContextHolder.clearContext();
                }
            } else {
                log.debug("No JWT Token found in request");
            }
            
        } catch (Exception ex) {
            // Log error and clear authentication context
            // Let Spring Security's other mechanisms handle unauthenticated requests
            log.error("Cannot set user authentication: {}", ex.getMessage());
            SecurityContextHolder.clearContext();
        }
        
        // 3. Continue filter chain
        // Let Spring Security handle unauthorized access through its exception handling
        filterChain.doFilter(request, response);
    }

    /**
     * Extract JWT Token from request
     * 
     * Tries to extract token from:
     * 1. Authorization header (Bearer token)
     * 2. httpOnly cookie (accessToken)
     * 
     * @param request HTTP request
     * @return JWT Token string, or null if not found
     * 
     * Requirement: 1.3
     */
    private String extractJwtFromRequest(HttpServletRequest request) {
        // First, try to get token from Authorization header
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            String token = bearerToken.substring(7);
            log.debug("Extracted JWT Token from Authorization header: {}...", 
                     token.substring(0, Math.min(20, token.length())));
            return token;
        }
        
        // If not found in header, try cookie
        return extractJwtFromCookie(request);
    }

    /**
     * Extract JWT Token from httpOnly cookie
     * 
     * Extracts token from cookie named "accessToken"
     * 
     * @param request HTTP request
     * @return JWT Token string, or null if not found
     * 
     * Requirement: 1.3
     */
    private String extractJwtFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (JWT_COOKIE_NAME.equals(cookie.getName())) {
                    String token = cookie.getValue();
                    log.debug("Extracted JWT Token from cookie: {}...", 
                             token.substring(0, Math.min(20, token.length())));
                    return token;
                }
            }
        }
        
        log.debug("No JWT cookie found in request");
        return null;
    }

    /**
     * Create Spring Security authentication object
     * 
     * Sets appropriate authorities based on user type
     * - "A" (Admin) -> ROLE_ADMIN
     * - "U" (User) -> ROLE_USER
     * 
     * Corresponds to setting permissions based on SEC-USR-TYPE in COBOL programs
     * 
     * @param userId User ID
     * @param userType User type ("A" or "U")
     * @param request HTTP request
     * @return Spring Security authentication object
     */
    private UsernamePasswordAuthenticationToken createAuthentication(
            String userId, 
            String userType, 
            HttpServletRequest request) {
        
        // Set authorities based on user type
        // Corresponds to SEC-USR-TYPE check in COBOL programs
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
            new SimpleGrantedAuthority("ROLE_" + ("A".equals(userType) ? "ADMIN" : "USER"))
        );
        
        log.debug("Creating authentication object: userId={}, authorities={}", userId, authorities);
        
        // Create authentication object
        // principal: User ID
        // credentials: null (already validated via JWT)
        // authorities: User permissions
        UsernamePasswordAuthenticationToken authentication = 
            new UsernamePasswordAuthenticationToken(userId, null, authorities);
        
        // Set request details (IP address, etc.)
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        
        return authentication;
    }

    /**
     * Determine whether to skip this filter
     * 
     * For public endpoints (like login), JWT validation can be skipped
     * But in current implementation, we let all requests go through this filter
     * SecurityConfig determines which endpoints require authentication
     * 
     * @param request HTTP request
     * @return false means don't skip
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Currently don't skip any requests
        // All requests go through this filter
        // But only requests with valid JWT tokens will have authentication set
        return false;
    }
}
