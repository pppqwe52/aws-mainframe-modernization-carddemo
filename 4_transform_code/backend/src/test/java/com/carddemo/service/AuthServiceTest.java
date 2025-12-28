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

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AuthService Unit Tests
 * 
 * Tests authentication functionality corresponding to COBOL CC00 transaction (COSGN00C program)
 * Covers all functional requirements from 01-CC00-online-function-spec.md
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Tests - Login Authentication (CC00/COSGN00C)")
class AuthServiceTest {

    @Mock
    private UserSecurityRepository userSecurityRepository;
    
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @InjectMocks
    private AuthService authService;
    
    private UserSecurity adminUser;
    private UserSecurity regularUser;
    private UserSecurity legacyUser;
    private SigninRequestDto validRequest;

    @BeforeEach
    void setUp() {
        // Admin user with BCrypt password
        adminUser = UserSecurity.builder()
            .secUsrId("ADMIN001")
            .secUsrPwd("$2a$12$hashedPassword")
            .secUsrFname("Admin")
            .secUsrLname("User")
            .secUsrType(UserSecurity.UserType.A)
            .build();
            
        // Regular user with BCrypt password
        regularUser = UserSecurity.builder()
            .secUsrId("USER0001")
            .secUsrPwd("$2a$12$hashedPassword")
            .secUsrFname("Regular")
            .secUsrLname("User")
            .secUsrType(UserSecurity.UserType.U)
            .build();
            
        // Legacy user with plaintext password
        legacyUser = UserSecurity.builder()
            .secUsrId("LEGACY01")
            .secUsrPwd("PASSWORD")
            .secUsrFname("Legacy")
            .secUsrLname("User")
            .secUsrType(UserSecurity.UserType.U)
            .build();
            
        validRequest = SigninRequestDto.builder()
            .userId("USER0001")
            .password("password")
            .build();
    }

    // FR-005: 驗證使用者帳號必填
    @Test
    @DisplayName("FR-005: Should reject empty user ID")
    void shouldRejectEmptyUserId() {
        SigninRequestDto request = SigninRequestDto.builder()
            .userId("")
            .password("password")
            .build();
            
        assertThatThrownBy(() -> authService.signin(request))
            .isInstanceOf(AuthenticationException.class)
            .hasMessage("Please enter user ID");
    }
    
    @Test
    @DisplayName("FR-005: Should reject null user ID")
    void shouldRejectNullUserId() {
        SigninRequestDto request = SigninRequestDto.builder()
            .userId(null)
            .password("password")
            .build();
            
        assertThatThrownBy(() -> authService.signin(request))
            .isInstanceOf(AuthenticationException.class)
            .hasMessage("Please enter user ID");
    }

    // FR-006: 驗證密碼必填
    @Test
    @DisplayName("FR-006: Should reject empty password")
    void shouldRejectEmptyPassword() {
        SigninRequestDto request = SigninRequestDto.builder()
            .userId("USER0001")
            .password("")
            .build();
            
        assertThatThrownBy(() -> authService.signin(request))
            .isInstanceOf(AuthenticationException.class)
            .hasMessage("Please enter password");
    }
    
    @Test
    @DisplayName("FR-006: Should reject null password")
    void shouldRejectNullPassword() {
        SigninRequestDto request = SigninRequestDto.builder()
            .userId("USER0001")
            .password(null)
            .build();
            
        assertThatThrownBy(() -> authService.signin(request))
            .isInstanceOf(AuthenticationException.class)
            .hasMessage("Please enter password");
    }

    // FR-009, FR-014: 查詢使用者安全檔案 - 帳號不存在
    @Test
    @DisplayName("FR-014: Should reject non-existent user")
    void shouldRejectNonExistentUser() {
        when(userSecurityRepository.findBySecUsrId("NOTFOUND"))
            .thenReturn(Optional.empty());
            
        SigninRequestDto request = SigninRequestDto.builder()
            .userId("NOTFOUND")
            .password("password")
            .build();
            
        assertThatThrownBy(() -> authService.signin(request))
            .isInstanceOf(AuthenticationException.class)
            .hasMessage("Invalid user ID or password");
    }

    // FR-010, FR-015: 比對使用者密碼 - BCrypt密碼錯誤
    @Test
    @DisplayName("FR-015: Should reject wrong BCrypt password")
    void shouldRejectWrongBCryptPassword() {
        when(userSecurityRepository.findBySecUsrId("USER0001"))
            .thenReturn(Optional.of(regularUser));
        when(passwordEncoder.matches("wrongpassword", regularUser.getSecUsrPwd()))
            .thenReturn(false);
            
        SigninRequestDto request = SigninRequestDto.builder()
            .userId("USER0001")
            .password("wrongpassword")
            .build();
            
        assertThatThrownBy(() -> authService.signin(request))
            .isInstanceOf(AuthenticationException.class)
            .hasMessage("Invalid user ID or password");
    }

    // FR-010: 比對使用者密碼 - Legacy密碼錯誤
    @Test
    @DisplayName("FR-015: Should reject wrong legacy password")
    void shouldRejectWrongLegacyPassword() {
        when(userSecurityRepository.findBySecUsrId("LEGACY01"))
            .thenReturn(Optional.of(legacyUser));
            
        SigninRequestDto request = SigninRequestDto.builder()
            .userId("LEGACY01")
            .password("WRONGPWD")
            .build();
            
        assertThatThrownBy(() -> authService.signin(request))
            .isInstanceOf(AuthenticationException.class)
            .hasMessage("Invalid user ID or password");
    }

    // FR-011, FR-012: 管理員登入成功
    @Test
    @DisplayName("FR-012: Should successfully authenticate admin user")
    void shouldAuthenticateAdminUser() {
        when(userSecurityRepository.findBySecUsrId("ADMIN001"))
            .thenReturn(Optional.of(adminUser));
        when(passwordEncoder.matches("password", adminUser.getSecUsrPwd()))
            .thenReturn(true);
        when(jwtTokenProvider.generateAccessToken("ADMIN001", "A"))
            .thenReturn("jwt.token.here");
            
        SigninRequestDto request = SigninRequestDto.builder()
            .userId("ADMIN001")
            .password("password")
            .build();
            
        SigninResponseDto response = authService.signin(request);
        
        assertThat(response).isNotNull();
        assertThat(response.getUserId()).isEqualTo("ADMIN001");
        assertThat(response.getUserName()).isEqualTo("Admin");
        assertThat(response.getUserType()).isEqualTo("A");
        assertThat(response.getToken()).isEqualTo("jwt.token.here");
    }

    // FR-011, FR-013: 一般使用者登入成功
    @Test
    @DisplayName("FR-013: Should successfully authenticate regular user")
    void shouldAuthenticateRegularUser() {
        when(userSecurityRepository.findBySecUsrId("USER0001"))
            .thenReturn(Optional.of(regularUser));
        when(passwordEncoder.matches("password", regularUser.getSecUsrPwd()))
            .thenReturn(true);
        when(jwtTokenProvider.generateAccessToken("USER0001", "U"))
            .thenReturn("jwt.token.here");
            
        SigninResponseDto response = authService.signin(validRequest);
        
        assertThat(response).isNotNull();
        assertThat(response.getUserId()).isEqualTo("USER0001");
        assertThat(response.getUserName()).isEqualTo("Regular");
        assertThat(response.getUserType()).isEqualTo("U");
        assertThat(response.getToken()).isEqualTo("jwt.token.here");
    }

    // Legacy password migration test
    @Test
    @DisplayName("Should migrate legacy password to BCrypt on successful login")
    void shouldMigrateLegacyPassword() {
        when(userSecurityRepository.findBySecUsrId("LEGACY01"))
            .thenReturn(Optional.of(legacyUser));
        when(passwordEncoder.encode("PASSWORD"))
            .thenReturn("$2a$12$newHashedPassword");
        when(jwtTokenProvider.generateAccessToken("LEGACY01", "U"))
            .thenReturn("jwt.token.here");
            
        SigninRequestDto request = SigninRequestDto.builder()
            .userId("LEGACY01")
            .password("PASSWORD")
            .build();
            
        SigninResponseDto response = authService.signin(request);
        
        assertThat(response).isNotNull();
        verify(passwordEncoder).encode("PASSWORD");
        verify(userSecurityRepository).save(legacyUser);
        assertThat(legacyUser.getSecUsrPwd()).isEqualTo("$2a$12$newHashedPassword");
    }

    // Get current user tests
    @Test
    @DisplayName("Should get current user information")
    void shouldGetCurrentUser() {
        when(userSecurityRepository.findBySecUsrId("USER0001"))
            .thenReturn(Optional.of(regularUser));
            
        UserDto user = authService.getCurrentUser("USER0001");
        
        assertThat(user).isNotNull();
        assertThat(user.getUserId()).isEqualTo("USER0001");
        assertThat(user.getFirstName()).isEqualTo("Regular");
        assertThat(user.getLastName()).isEqualTo("User");
        assertThat(user.getUserType()).isEqualTo("U");
    }
    
    @Test
    @DisplayName("Should throw exception when getting non-existent current user")
    void shouldThrowExceptionForNonExistentCurrentUser() {
        when(userSecurityRepository.findBySecUsrId("NOTFOUND"))
            .thenReturn(Optional.empty());
            
        assertThatThrownBy(() -> authService.getCurrentUser("NOTFOUND"))
            .isInstanceOf(AuthenticationException.class)
            .hasMessage("User not found");
    }

    // Validate credentials tests
    @Test
    @DisplayName("Should validate correct credentials")
    void shouldValidateCorrectCredentials() {
        when(userSecurityRepository.findBySecUsrId("USER0001"))
            .thenReturn(Optional.of(regularUser));
        when(passwordEncoder.matches("password", regularUser.getSecUsrPwd()))
            .thenReturn(true);
            
        boolean result = authService.validateCredentials("USER0001", "password");
        
        assertThat(result).isTrue();
    }
    
    @Test
    @DisplayName("Should reject invalid credentials")
    void shouldRejectInvalidCredentials() {
        when(userSecurityRepository.findBySecUsrId("USER0001"))
            .thenReturn(Optional.of(regularUser));
        when(passwordEncoder.matches("wrongpassword", regularUser.getSecUsrPwd()))
            .thenReturn(false);
            
        boolean result = authService.validateCredentials("USER0001", "wrongpassword");
        
        assertThat(result).isFalse();
    }
    
    @Test
    @DisplayName("Should return false for non-existent user in credential validation")
    void shouldReturnFalseForNonExistentUserInValidation() {
        when(userSecurityRepository.findBySecUsrId("NOTFOUND"))
            .thenReturn(Optional.empty());
            
        boolean result = authService.validateCredentials("NOTFOUND", "password");
        
        assertThat(result).isFalse();
    }

    // Edge cases
    @Test
    @DisplayName("Should handle whitespace-only user ID")
    void shouldHandleWhitespaceOnlyUserId() {
        SigninRequestDto request = SigninRequestDto.builder()
            .userId("   ")
            .password("password")
            .build();
            
        assertThatThrownBy(() -> authService.signin(request))
            .isInstanceOf(AuthenticationException.class)
            .hasMessage("Please enter user ID");
    }
    
    @Test
    @DisplayName("Should handle whitespace-only password")
    void shouldHandleWhitespaceOnlyPassword() {
        SigninRequestDto request = SigninRequestDto.builder()
            .userId("USER0001")
            .password("   ")
            .build();
            
        assertThatThrownBy(() -> authService.signin(request))
            .isInstanceOf(AuthenticationException.class)
            .hasMessage("Please enter password");
    }
}
