package com.carddemo.service;

import com.carddemo.config.CacheConfig;
import com.carddemo.dto.SigninRequestDto;
import com.carddemo.dto.SigninResponseDto;
import com.carddemo.dto.UserDto;
import com.carddemo.entity.UserSecurity;
import com.carddemo.exception.AuthenticationException;
import com.carddemo.repository.UserSecurityRepository;
import com.carddemo.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AuthService
 * 
 * Authentication service that handles user login and logout logic
 * Corresponds to COBOL COSGN00C program business logic
 * 
 * Main features:
 * 1. User login validation with BCrypt password verification (corresponds to PROCESS-ENTER-KEY paragraph)
 * 2. JWT Token generation (replaces COMMAREA)
 * 3. User logout handling
 * 4. Get current user information
 * 
 * Requirements: 1.1, 1.2
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    
    private final UserSecurityRepository userSecurityRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * User signin with BCrypt verification and legacy password migration
     * 
     * Corresponds to COBOL COSGN00C program's PROCESS-ENTER-KEY paragraph
     * 
     * Processing flow:
     * 1. Validate required fields (corresponds to COBOL blank check)
     * 2. Read user data (corresponds to READ-USER-SEC-FILE)
     * 3. Verify password (BCrypt or legacy format)
     * 4. Re-hash legacy password if needed (Requirement 9.4)
     * 5. Validate user type (corresponds to SEC-USR-TYPE check)
     * 6. Generate JWT Token (replaces COMMAREA)
     * 7. Return login result
     * 
     * @param request Login request (contains user ID and password)
     * @return Login response (contains Token and user information)
     * @throws AuthenticationException when authentication fails
     * 
     * Requirements: 1.1, 1.2, 9.4
     */
    public SigninResponseDto signin(SigninRequestDto request) {
        log.info("User signin request: userId={}", request.getUserId());
        
        // 1. Validate required fields (corresponds to COBOL blank check)
        // Requirement 1.1: User ID and password cannot be empty
        validateSigninRequest(request);
        
        // 2. Read user data (corresponds to READ-USER-SEC-FILE)
        // Corresponds to COBOL: EXEC CICS READ FILE('USRSEC') INTO(SEC-USER-DATA)
        // Requirement 1.1: Check if user exists
        UserSecurity user = userSecurityRepository
            .findBySecUsrId(request.getUserId())
            .orElseThrow(() -> {
                log.warn("Login failed: User ID not found - userId={}", request.getUserId());
                return new AuthenticationException("Invalid user ID or password");
            });
        
        // 3. Verify password (BCrypt or legacy format)
        // Requirement 9.4: Support legacy password format during migration
        boolean passwordValid = false;
        boolean isLegacyPassword = false;
        
        log.debug("Password verification - userId={}, storedPwdPrefix={}, inputPwdLength={}", 
            user.getSecUsrId(), 
            user.getSecUsrPwd().substring(0, Math.min(10, user.getSecUsrPwd().length())),
            request.getPassword().length());
        
        // Check if password is in BCrypt format (starts with $2a$, $2b$, or $2y$)
        if (user.getSecUsrPwd().startsWith("$2a$") || 
            user.getSecUsrPwd().startsWith("$2b$") || 
            user.getSecUsrPwd().startsWith("$2y$")) {
            // Modern BCrypt password
            log.debug("Using BCrypt password verification for userId={}", user.getSecUsrId());
            passwordValid = passwordEncoder.matches(request.getPassword(), user.getSecUsrPwd());
            log.debug("BCrypt verification result: {} for userId={}", passwordValid, user.getSecUsrId());
        } else {
            // Legacy plaintext password (8 characters from COBOL)
            // Requirement 9.4: Detect legacy password format
            isLegacyPassword = true;
            passwordValid = request.getPassword().equals(user.getSecUsrPwd());
            
            if (passwordValid) {
                log.info("Legacy password detected for userId={}, will re-hash", user.getSecUsrId());
            }
        }
        
        if (!passwordValid) {
            log.warn("Login failed: Invalid password - userId={}, passwordValid={}", 
                request.getUserId(), passwordValid);
            throw new AuthenticationException("Invalid user ID or password");
        }
        
        // 4. Re-hash legacy password on first successful login
        // Requirement 9.4: Re-hash password using BCrypt
        if (isLegacyPassword) {
            String newHashedPassword = passwordEncoder.encode(request.getPassword());
            user.setSecUsrPwd(newHashedPassword);
            userSecurityRepository.save(user);
            log.info("Legacy password re-hashed successfully for userId={}", user.getSecUsrId());
        }
        
        // 5. Validate user type (corresponds to SEC-USR-TYPE check)
        // Ensure user type is valid (A or U)
        if (user.getSecUsrType() != UserSecurity.UserType.A && 
            user.getSecUsrType() != UserSecurity.UserType.U) {
            log.error("User status abnormal: userId={}, userType={}", 
                user.getSecUsrId(), user.getSecUsrType());
            throw new AuthenticationException("User status abnormal");
        }
        
        // 6. Generate JWT Token (replaces COMMAREA)
        // Corresponds to COBOL: MOVE USER-ID TO CDEMO-USER-ID
        //                      MOVE USER-TYPE TO CDEMO-USER-TYPE
        // Requirement 1.2: Generate JWT Token with 15-minute expiration
        String token = jwtTokenProvider.generateAccessToken(
            user.getSecUsrId(), 
            user.getSecUsrType().name()
        );
        
        log.info("User signin successful: userId={}, userType={}", 
            user.getSecUsrId(), user.getSecUsrType());
        
        // 7. Return login result
        return SigninResponseDto.builder()
            .token(token)
            .userId(user.getSecUsrId())
            .userName(user.getSecUsrFname())
            .userType(user.getSecUsrType().name())
            .build();
    }
    
    /**
     * Validate signin request
     * 
     * Corresponds to blank check logic in COBOL programs:
     * - IF USERIDI = SPACES THEN display error message
     * - IF PASSWDI = SPACES THEN display error message
     * 
     * @param request Login request
     * @throws AuthenticationException when validation fails
     * 
     * Requirements: 1.1
     */
    private void validateSigninRequest(SigninRequestDto request) {
        // Requirement 1.1: User ID cannot be empty
        if (request.getUserId() == null || request.getUserId().trim().isEmpty()) {
            log.warn("Login validation failed: User ID is empty");
            throw new AuthenticationException("Please enter user ID");
        }
        
        // Requirement 1.1: Password cannot be empty
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            log.warn("Login validation failed: Password is empty");
            throw new AuthenticationException("Please enter password");
        }
    }
    
    /**
     * Validate user credentials with BCrypt
     * 
     * Verifies that the provided password matches the stored BCrypt hash
     * 
     * @param userId User ID
     * @param password Plain text password
     * @return true if credentials are valid, false otherwise
     * 
     * Requirements: 1.1
     */
    public boolean validateCredentials(String userId, String password) {
        log.debug("Validating credentials for userId={}", userId);
        
        UserSecurity user = userSecurityRepository
            .findBySecUsrId(userId)
            .orElse(null);
        
        if (user == null) {
            log.debug("User not found: userId={}", userId);
            return false;
        }
        
        // Use BCrypt to verify password
        boolean matches = passwordEncoder.matches(password, user.getSecUsrPwd());
        
        if (matches) {
            log.debug("Password verification successful for userId={}", userId);
        } else {
            log.debug("Password verification failed for userId={}", userId);
        }
        
        return matches;
    }
    
    /**
     * User signout
     * 
     * Corresponds to COBOL program logout logic
     * Clears user authentication state
     * 
     * Note: JWT Token is stateless, actual token invalidation is handled by frontend
     * If token blacklist mechanism is needed, it can be added in this method
     * 
     * @param userId User ID
     * 
     * Requirements: 1.2
     */
    public void signout(String userId) {
        log.info("User signout: userId={}", userId);
        
        // Future: Can implement token blacklist mechanism here
        // For example: Add token to Redis blacklist until token expires
        
        // Currently JWT Token is stateless, logout is mainly handled by frontend:
        // 1. Clear token from httpOnly cookie
        // 2. Clear user state from frontend store
        // 3. Redirect to login page
    }
    
    /**
     * Get current user information
     * 
     * Retrieves user details for the authenticated user
     * Cached in Redis with 10-minute TTL
     * 
     * @param userId User ID from JWT token
     * @return User information
     * @throws AuthenticationException if user not found
     * 
     * Requirements: 1.2, 2.2
     */
    @Cacheable(value = CacheConfig.USER_CACHE, key = "#userId", unless = "#result == null")
    public UserDto getCurrentUser(String userId) {
        log.debug("Getting current user: userId={}", userId);
        
        UserSecurity user = userSecurityRepository
            .findBySecUsrId(userId)
            .orElseThrow(() -> {
                log.warn("User not found: userId={}", userId);
                return new AuthenticationException("User not found");
            });
        
        return UserDto.builder()
            .userId(user.getSecUsrId())
            .firstName(user.getSecUsrFname())
            .lastName(user.getSecUsrLname())
            .userType(user.getSecUsrType().name())
            .build();
    }
}
