package com.carddemo.service;

import com.carddemo.dto.SigninRequestDto;
import com.carddemo.dto.SigninResponseDto;
import com.carddemo.dto.UserDto;
import com.carddemo.entity.UserSecurity;
import com.carddemo.exception.AuthenticationException;
import com.carddemo.repository.UserSecurityRepository;
import com.carddemo.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthService
 * 
 * Tests authentication service methods with mocked dependencies
 * 
 * Requirements: 1.1, 1.2
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {
    
    @Mock
    private UserSecurityRepository userSecurityRepository;
    
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @InjectMocks
    private AuthService authService;
    
    private UserSecurity testUser;
    private SigninRequestDto signinRequest;
    
    @BeforeEach
    void setUp() {
        // Create test user
        testUser = UserSecurity.builder()
            .secUsrId("USER0001")
            .secUsrPwd("$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYKKXw7KCVG") // BCrypt hash of "PASSWORD"
            .secUsrFname("Test")
            .secUsrLname("User")
            .secUsrType(UserSecurity.UserType.U)
            .build();
        
        // Create signin request
        signinRequest = SigninRequestDto.builder()
            .userId("USER0001")
            .password("PASSWORD")
            .build();
    }
    
    @Test
    @DisplayName("Should successfully authenticate user with valid credentials")
    void signin_WithValidCredentials_ReturnsToken() {
        // Given
        when(userSecurityRepository.findBySecUsrId("USER0001"))
            .thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("PASSWORD", testUser.getSecUsrPwd()))
            .thenReturn(true);
        when(jwtTokenProvider.generateAccessToken("USER0001", "U"))
            .thenReturn("jwt.token.here");
        
        // When
        SigninResponseDto response = authService.signin(signinRequest);
        
        // Then
        assertNotNull(response);
        assertEquals("USER0001", response.getUserId());
        assertEquals("Test", response.getUserName());
        assertEquals("U", response.getUserType());
        assertEquals("jwt.token.here", response.getToken());
        
        verify(userSecurityRepository).findBySecUsrId("USER0001");
        verify(passwordEncoder).matches("PASSWORD", testUser.getSecUsrPwd());
        verify(jwtTokenProvider).generateAccessToken("USER0001", "U");
    }
    
    @Test
    @DisplayName("Should throw exception when user not found")
    void signin_WithNonExistentUser_ThrowsException() {
        // Given
        when(userSecurityRepository.findBySecUsrId("INVALID"))
            .thenReturn(Optional.empty());
        
        SigninRequestDto invalidRequest = SigninRequestDto.builder()
            .userId("INVALID")
            .password("PASSWORD")
            .build();
        
        // When & Then
        AuthenticationException exception = assertThrows(
            AuthenticationException.class,
            () -> authService.signin(invalidRequest)
        );
        
        assertEquals("Invalid user ID or password", exception.getMessage());
        verify(userSecurityRepository).findBySecUsrId("INVALID");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtTokenProvider, never()).generateAccessToken(anyString(), anyString());
    }
    
    @Test
    @DisplayName("Should throw exception when password is incorrect")
    void signin_WithInvalidPassword_ThrowsException() {
        // Given
        when(userSecurityRepository.findBySecUsrId("USER0001"))
            .thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("WRONG", testUser.getSecUsrPwd()))
            .thenReturn(false);
        
        SigninRequestDto invalidRequest = SigninRequestDto.builder()
            .userId("USER0001")
            .password("WRONG")
            .build();
        
        // When & Then
        AuthenticationException exception = assertThrows(
            AuthenticationException.class,
            () -> authService.signin(invalidRequest)
        );
        
        assertEquals("Invalid user ID or password", exception.getMessage());
        verify(userSecurityRepository).findBySecUsrId("USER0001");
        verify(passwordEncoder).matches("WRONG", testUser.getSecUsrPwd());
        verify(jwtTokenProvider, never()).generateAccessToken(anyString(), anyString());
    }
    
    @Test
    @DisplayName("Should throw exception when user ID is empty")
    void signin_WithEmptyUserId_ThrowsException() {
        // Given
        SigninRequestDto invalidRequest = SigninRequestDto.builder()
            .userId("")
            .password("PASSWORD")
            .build();
        
        // When & Then
        AuthenticationException exception = assertThrows(
            AuthenticationException.class,
            () -> authService.signin(invalidRequest)
        );
        
        assertEquals("Please enter user ID", exception.getMessage());
        verify(userSecurityRepository, never()).findBySecUsrId(anyString());
    }
    
    @Test
    @DisplayName("Should throw exception when password is empty")
    void signin_WithEmptyPassword_ThrowsException() {
        // Given
        SigninRequestDto invalidRequest = SigninRequestDto.builder()
            .userId("USER0001")
            .password("")
            .build();
        
        // When & Then
        AuthenticationException exception = assertThrows(
            AuthenticationException.class,
            () -> authService.signin(invalidRequest)
        );
        
        assertEquals("Please enter password", exception.getMessage());
        verify(userSecurityRepository, never()).findBySecUsrId(anyString());
    }
    
    @Test
    @DisplayName("Should validate credentials correctly")
    void validateCredentials_WithValidCredentials_ReturnsTrue() {
        // Given
        when(userSecurityRepository.findBySecUsrId("USER0001"))
            .thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("PASSWORD", testUser.getSecUsrPwd()))
            .thenReturn(true);
        
        // When
        boolean result = authService.validateCredentials("USER0001", "PASSWORD");
        
        // Then
        assertTrue(result);
        verify(userSecurityRepository).findBySecUsrId("USER0001");
        verify(passwordEncoder).matches("PASSWORD", testUser.getSecUsrPwd());
    }
    
    @Test
    @DisplayName("Should return false for invalid credentials")
    void validateCredentials_WithInvalidCredentials_ReturnsFalse() {
        // Given
        when(userSecurityRepository.findBySecUsrId("USER0001"))
            .thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("WRONG", testUser.getSecUsrPwd()))
            .thenReturn(false);
        
        // When
        boolean result = authService.validateCredentials("USER0001", "WRONG");
        
        // Then
        assertFalse(result);
        verify(userSecurityRepository).findBySecUsrId("USER0001");
        verify(passwordEncoder).matches("WRONG", testUser.getSecUsrPwd());
    }
    
    @Test
    @DisplayName("Should return false when user not found")
    void validateCredentials_WithNonExistentUser_ReturnsFalse() {
        // Given
        when(userSecurityRepository.findBySecUsrId("INVALID"))
            .thenReturn(Optional.empty());
        
        // When
        boolean result = authService.validateCredentials("INVALID", "PASSWORD");
        
        // Then
        assertFalse(result);
        verify(userSecurityRepository).findBySecUsrId("INVALID");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }
    
    @Test
    @DisplayName("Should get current user successfully")
    void getCurrentUser_WithValidUserId_ReturnsUserDto() {
        // Given
        when(userSecurityRepository.findBySecUsrId("USER0001"))
            .thenReturn(Optional.of(testUser));
        
        // When
        UserDto result = authService.getCurrentUser("USER0001");
        
        // Then
        assertNotNull(result);
        assertEquals("USER0001", result.getUserId());
        assertEquals("Test", result.getFirstName());
        assertEquals("User", result.getLastName());
        assertEquals("U", result.getUserType());
        verify(userSecurityRepository).findBySecUsrId("USER0001");
    }
    
    @Test
    @DisplayName("Should throw exception when getting non-existent user")
    void getCurrentUser_WithInvalidUserId_ThrowsException() {
        // Given
        when(userSecurityRepository.findBySecUsrId("INVALID"))
            .thenReturn(Optional.empty());
        
        // When & Then
        AuthenticationException exception = assertThrows(
            AuthenticationException.class,
            () -> authService.getCurrentUser("INVALID")
        );
        
        assertEquals("User not found", exception.getMessage());
        verify(userSecurityRepository).findBySecUsrId("INVALID");
    }
    
    @Test
    @DisplayName("Should handle signout successfully")
    void signout_WithValidUserId_CompletesSuccessfully() {
        // When
        assertDoesNotThrow(() -> authService.signout("USER0001"));
        
        // Then - signout currently just logs, no repository calls
        verifyNoInteractions(userSecurityRepository);
    }
}
