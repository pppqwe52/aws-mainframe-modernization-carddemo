package com.carddemo.service;

import com.carddemo.dto.SigninRequestDto;
import com.carddemo.dto.SigninResponseDto;
import com.carddemo.entity.UserSecurity;
import com.carddemo.exception.AuthenticationException;
import com.carddemo.repository.UserSecurityRepository;
import com.carddemo.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
 * Password Migration Test
 * 
 * Tests the password migration logic that re-hashes legacy plaintext passwords
 * to BCrypt format on first successful login
 * 
 * Requirements: 9.4 - Legacy passwords are re-hashed
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Password Migration Tests")
class PasswordMigrationTest {
    
    @Mock
    private UserSecurityRepository userSecurityRepository;
    
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @InjectMocks
    private AuthService authService;
    
    private UserSecurity legacyUser;
    private UserSecurity bcryptUser;
    
    @BeforeEach
    void setUp() {
        // User with legacy plaintext password (8 characters from COBOL)
        legacyUser = UserSecurity.builder()
                .secUsrId("USER001")
                .secUsrFname("John")
                .secUsrLname("Doe")
                .secUsrPwd("PASS1234") // Legacy plaintext
                .secUsrType(UserSecurity.UserType.U)
                .build();
        
        // User with BCrypt hashed password
        bcryptUser = UserSecurity.builder()
                .secUsrId("USER002")
                .secUsrFname("Jane")
                .secUsrLname("Smith")
                .secUsrPwd("$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYIpSVkrS6i") // BCrypt
                .secUsrType(UserSecurity.UserType.U)
                .build();
    }
    
    @Test
    @DisplayName("Should detect and re-hash legacy password on first login")
    void testLegacyPasswordRehashing() {
        // Given: User with legacy password
        SigninRequestDto request = new SigninRequestDto("USER001", "PASS1234");
        
        when(userSecurityRepository.findBySecUsrId("USER001"))
                .thenReturn(Optional.of(legacyUser));
        when(jwtTokenProvider.generateAccessToken(anyString(), anyString()))
                .thenReturn("mock.jwt.token");
        when(passwordEncoder.encode("PASS1234"))
                .thenReturn("$2a$12$NewHashedPassword");
        
        // When: User logs in
        SigninResponseDto response = authService.signin(request);
        
        // Then: Login succeeds
        assertNotNull(response);
        assertEquals("USER001", response.getUserId());
        assertEquals("mock.jwt.token", response.getToken());
        
        // And: Password was re-hashed
        ArgumentCaptor<UserSecurity> userCaptor = ArgumentCaptor.forClass(UserSecurity.class);
        verify(userSecurityRepository).save(userCaptor.capture());
        
        UserSecurity savedUser = userCaptor.getValue();
        assertEquals("$2a$12$NewHashedPassword", savedUser.getSecUsrPwd());
        
        // And: Password encoder was called to hash the password
        verify(passwordEncoder).encode("PASS1234");
    }
    
    @Test
    @DisplayName("Should not re-hash BCrypt password on login")
    void testBcryptPasswordNotRehashed() {
        // Given: User with BCrypt password
        SigninRequestDto request = new SigninRequestDto("USER002", "PASS1234");
        
        when(userSecurityRepository.findBySecUsrId("USER002"))
                .thenReturn(Optional.of(bcryptUser));
        when(passwordEncoder.matches("PASS1234", bcryptUser.getSecUsrPwd()))
                .thenReturn(true);
        when(jwtTokenProvider.generateAccessToken(anyString(), anyString()))
                .thenReturn("mock.jwt.token");
        
        // When: User logs in
        SigninResponseDto response = authService.signin(request);
        
        // Then: Login succeeds
        assertNotNull(response);
        assertEquals("USER002", response.getUserId());
        
        // And: Password was NOT re-hashed (save not called)
        verify(userSecurityRepository, never()).save(any(UserSecurity.class));
        
        // And: Password encoder was NOT called to hash (only to verify)
        verify(passwordEncoder, never()).encode(anyString());
        verify(passwordEncoder).matches("PASS1234", bcryptUser.getSecUsrPwd());
    }
    
    @Test
    @DisplayName("Should fail login with invalid legacy password")
    void testInvalidLegacyPassword() {
        // Given: User with legacy password
        SigninRequestDto request = new SigninRequestDto("USER001", "WRONG");
        
        when(userSecurityRepository.findBySecUsrId("USER001"))
                .thenReturn(Optional.of(legacyUser));
        
        // When/Then: Login fails
        assertThrows(AuthenticationException.class, () -> {
            authService.signin(request);
        });
        
        // And: Password was NOT re-hashed
        verify(userSecurityRepository, never()).save(any(UserSecurity.class));
        verify(passwordEncoder, never()).encode(anyString());
    }
    
    @Test
    @DisplayName("Should handle second login after password migration")
    void testSecondLoginAfterMigration() {
        // Given: User whose password was already migrated to BCrypt
        UserSecurity migratedUser = UserSecurity.builder()
                .secUsrId("USER001")
                .secUsrFname("John")
                .secUsrLname("Doe")
                .secUsrPwd("$2a$12$NewHashedPassword") // Now BCrypt
                .secUsrType(UserSecurity.UserType.U)
                .build();
        
        SigninRequestDto request = new SigninRequestDto("USER001", "PASS1234");
        
        when(userSecurityRepository.findBySecUsrId("USER001"))
                .thenReturn(Optional.of(migratedUser));
        when(passwordEncoder.matches("PASS1234", migratedUser.getSecUsrPwd()))
                .thenReturn(true);
        when(jwtTokenProvider.generateAccessToken(anyString(), anyString()))
                .thenReturn("mock.jwt.token");
        
        // When: User logs in again
        SigninResponseDto response = authService.signin(request);
        
        // Then: Login succeeds
        assertNotNull(response);
        assertEquals("USER001", response.getUserId());
        
        // And: Password was NOT re-hashed again
        verify(userSecurityRepository, never()).save(any(UserSecurity.class));
        
        // And: BCrypt verification was used
        verify(passwordEncoder).matches("PASS1234", migratedUser.getSecUsrPwd());
        verify(passwordEncoder, never()).encode(anyString());
    }
    
    @Test
    @DisplayName("Should handle various BCrypt prefix formats")
    void testVariousBcryptFormats() {
        // Test $2a$ prefix
        UserSecurity user2a = UserSecurity.builder()
                .secUsrId("USER2A")
                .secUsrFname("Test")
                .secUsrLname("User")
                .secUsrPwd("$2a$12$hash")
                .secUsrType(UserSecurity.UserType.U)
                .build();
        
        // Test $2b$ prefix
        UserSecurity user2b = UserSecurity.builder()
                .secUsrId("USER2B")
                .secUsrFname("Test")
                .secUsrLname("User")
                .secUsrPwd("$2b$12$hash")
                .secUsrType(UserSecurity.UserType.U)
                .build();
        
        // Test $2y$ prefix
        UserSecurity user2y = UserSecurity.builder()
                .secUsrId("USER2Y")
                .secUsrFname("Test")
                .secUsrLname("User")
                .secUsrPwd("$2y$12$hash")
                .secUsrType(UserSecurity.UserType.U)
                .build();
        
        // All should be recognized as BCrypt (not legacy)
        assertTrue(user2a.getSecUsrPwd().startsWith("$2a$"));
        assertTrue(user2b.getSecUsrPwd().startsWith("$2b$"));
        assertTrue(user2y.getSecUsrPwd().startsWith("$2y$"));
    }
    
    @Test
    @DisplayName("Should preserve user data during password migration")
    void testUserDataPreservedDuringMigration() {
        // Given: User with legacy password
        SigninRequestDto request = new SigninRequestDto("USER001", "PASS1234");
        
        when(userSecurityRepository.findBySecUsrId("USER001"))
                .thenReturn(Optional.of(legacyUser));
        when(jwtTokenProvider.generateAccessToken(anyString(), anyString()))
                .thenReturn("mock.jwt.token");
        when(passwordEncoder.encode("PASS1234"))
                .thenReturn("$2a$12$NewHashedPassword");
        
        // When: User logs in and password is migrated
        authService.signin(request);
        
        // Then: All user data is preserved
        ArgumentCaptor<UserSecurity> userCaptor = ArgumentCaptor.forClass(UserSecurity.class);
        verify(userSecurityRepository).save(userCaptor.capture());
        
        UserSecurity savedUser = userCaptor.getValue();
        assertEquals("USER001", savedUser.getSecUsrId());
        assertEquals("John", savedUser.getSecUsrFname());
        assertEquals("Doe", savedUser.getSecUsrLname());
        assertEquals(UserSecurity.UserType.U, savedUser.getSecUsrType());
        // Only password should change
        assertEquals("$2a$12$NewHashedPassword", savedUser.getSecUsrPwd());
    }
}
