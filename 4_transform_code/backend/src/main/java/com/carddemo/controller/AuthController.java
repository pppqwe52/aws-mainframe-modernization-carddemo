package com.carddemo.controller;

import com.carddemo.dto.ApiResponse;
import com.carddemo.dto.SigninRequestDto;
import com.carddemo.dto.SigninResponseDto;
import com.carddemo.dto.UserDto;
import com.carddemo.exception.AuthenticationException;
import com.carddemo.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * AuthController
 * 
 * Authentication controller providing REST API endpoints for user login and logout
 * Corresponds to COBOL CC00 transaction (COSGN00C program)
 * 
 * API endpoints:
 * - POST /api/v1/auth/signin: User login
 * - POST /api/v1/auth/signout: User logout
 * - GET /api/v1/auth/me: Get current user information
 * 
 * Note: context-path is /api, so actual paths are /api/v1/auth/*
 * 
 * Requirements: 1.2, 4.4
 */
@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "User authentication related APIs")
public class AuthController {
    
    private final AuthService authService;
    
    @Value("${jwt.cookie.name:accessToken}")
    private String cookieName;
    
    @Value("${jwt.cookie.max-age:900}")
    private int cookieMaxAge;
    
    @Value("${jwt.cookie.secure:false}")
    private boolean cookieSecure;
    
    /**
     * User signin
     * 
     * Corresponds to COBOL CC00 transaction and COSGN00C program
     * 
     * Processing flow:
     * 1. Receive login request (user ID and password)
     * 2. Validate request parameters (triggered by @Valid annotation for Bean Validation)
     * 3. Call AuthService for authentication
     * 4. Set JWT Token in httpOnly cookie
     * 5. Return login result with token and user information
     * 
     * @param request Login request (contains user ID and password)
     * @param response HTTP response for setting cookie
     * @return Login response (contains Token and user information)
     * 
     * HTTP status codes:
     * - 200 OK: Login successful
     * - 400 Bad Request: Parameter validation failed
     * - 401 Unauthorized: Authentication failed (user not found or wrong password)
     * - 500 Internal Server Error: System error
     * 
     * Requirements: 1.2, 4.4
     */
    @PostMapping("/signin")
    @Operation(
        summary = "User signin", 
        description = "Corresponds to COSGN00C program, validates user identity and generates JWT Token"
    )
    public ResponseEntity<ApiResponse<SigninResponseDto>> signin(
            @Valid @RequestBody SigninRequestDto request,
            HttpServletResponse response) {
        try {
            log.info("Received signin request: userId={}", request.getUserId());
            
            // Call authentication service for login validation
            SigninResponseDto signinResponse = authService.signin(request);
            
            // Set JWT Token in httpOnly cookie
            // Requirement 4.4: Set httpOnly and secure flags on cookies
            Cookie cookie = new Cookie(cookieName, signinResponse.getToken());
            cookie.setHttpOnly(true);  // Prevent JavaScript access
            cookie.setSecure(cookieSecure);  // HTTPS only in production
            cookie.setPath("/");  // Available for all paths
            cookie.setMaxAge(cookieMaxAge);  // 15 minutes (900 seconds)
            response.addCookie(cookie);
            
            log.info("Signin successful: userId={}, userType={}", 
                signinResponse.getUserId(), signinResponse.getUserType());
            
            // Return successful API response
            return ResponseEntity.ok(
                ApiResponse.success(signinResponse, "Login successful")
            );
            
        } catch (AuthenticationException e) {
            // Authentication failure is handled by GlobalExceptionHandler
            // Re-throw exception here to let global handler catch it
            throw e;
        }
    }
    
    /**
     * User signout
     * 
     * Corresponds to COBOL program logout logic
     * 
     * Processing flow:
     * 1. Get user ID from Authentication object
     * 2. Call AuthService for logout processing
     * 3. Clear authentication cookie
     * 4. Return logout success message
     * 
     * Note:
     * - This endpoint requires authentication (via JWT Token)
     * - Actual token clearing is handled by frontend
     * - Backend can implement token blacklist mechanism (future extension)
     * 
     * @param authentication Spring Security authentication object (auto-injected)
     * @param response HTTP response for clearing cookie
     * @return Logout success message
     * 
     * HTTP status codes:
     * - 200 OK: Logout successful
     * - 401 Unauthorized: Not authenticated or invalid token
     * 
     * Requirements: 1.2
     */
    @PostMapping("/signout")
    @Operation(
        summary = "User signout", 
        description = "Clear user authentication state"
    )
    public ResponseEntity<ApiResponse<Void>> signout(
            Authentication authentication,
            HttpServletResponse response) {
        // Get user ID from Authentication object
        // If authentication is null, it means not authenticated (handled by Spring Security)
        String userId = authentication != null ? authentication.getName() : "unknown";
        
        log.info("Received signout request: userId={}", userId);
        
        // Call authentication service for logout processing
        authService.signout(userId);
        
        // Clear authentication cookie
        Cookie cookie = new Cookie(cookieName, null);
        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setMaxAge(0);  // Delete cookie immediately
        response.addCookie(cookie);
        
        log.info("Signout successful: userId={}", userId);
        
        // Return successful API response
        return ResponseEntity.ok(
            ApiResponse.success("Logout successful")
        );
    }
    
    /**
     * Get current user information
     * 
     * Retrieves information for the currently authenticated user
     * 
     * Processing flow:
     * 1. Get user ID from Authentication object (extracted from JWT token)
     * 2. Call AuthService to get user details
     * 3. Return user information
     * 
     * @param authentication Spring Security authentication object (auto-injected)
     * @return Current user information
     * 
     * HTTP status codes:
     * - 200 OK: Successfully retrieved user information
     * - 401 Unauthorized: Not authenticated or invalid token
     * - 404 Not Found: User not found
     * 
     * Requirements: 1.2
     */
    @GetMapping("/me")
    @Operation(
        summary = "Get current user", 
        description = "Get information for the currently authenticated user"
    )
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(Authentication authentication) {
        // Get user ID from Authentication object
        String userId = authentication.getName();
        
        log.info("Received get current user request: userId={}", userId);
        
        // Call authentication service to get user details
        UserDto user = authService.getCurrentUser(userId);
        
        log.info("Get current user successful: userId={}", userId);
        
        // Return successful API response
        return ResponseEntity.ok(
            ApiResponse.success(user, "Successfully retrieved user information")
        );
    }
}
